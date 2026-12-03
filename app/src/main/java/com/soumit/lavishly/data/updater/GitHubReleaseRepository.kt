package com.soumit.lavishly.data.updater

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

interface AppUpdateRepository {
    suspend fun fetchLatestRelease(currentVersion: String): UpdateCheckResult
    suspend fun downloadApk(
        url: String,
        destinationFile: File,
        expectedSha256: String? = null,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File>
}

class GitHubReleaseRepository : AppUpdateRepository {

    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    override suspend fun fetchLatestRelease(currentVersion: String): UpdateCheckResult =
        withContext(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            try {
                val url = URL(AppReleaseInfo.GITHUB_LATEST_API)
                connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10_000
                    readTimeout = 10_000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "Lavishly-Android/${VersionComparator.normalize(currentVersion)}")
                }

                val code = connection.responseCode
                if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                    return@withContext UpdateCheckResult.NoReleasePublished(
                        currentVersion = currentVersion,
                        message = "No GitHub Release tag has been published yet at IamSoumitDas/Lavishly."
                    )
                }
                if (code !in 200..299) {
                    return@withContext UpdateCheckResult.Error(
                        "GitHub API returned HTTP $code while checking for updates."
                    )
                }

                val bodyText = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(bodyText)

                val tagName = json.optString("tag_name", "v1.0").ifBlank { "v1.0" }
                val versionName = VersionComparator.normalize(tagName)
                val releaseTitle = json.optString("name", tagName).ifBlank { "Lavishly $tagName" }
                val changelog = json.optString("body", "Bug fixes and Material 3 refinements.")
                    .ifBlank { "Bug fixes and Material 3 refinements." }
                val rawDate = json.optString("published_at", "")
                val publishedAt = formatIsoDate(rawDate)
                val htmlUrl = json.optString("html_url", AppReleaseInfo.GITHUB_RELEASES_PAGE)
                    .ifBlank { AppReleaseInfo.GITHUB_RELEASES_PAGE }

                var apkUrl: String? = null
                var apkName: String? = null
                var apkSize = 0L
                var assetDigest: String? = null

                val assets = json.optJSONArray("assets")
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.optJSONObject(i) ?: continue
                        val name = asset.optString("name", "")
                        if (name.endsWith(".apk", ignoreCase = true)) {
                            apkUrl = asset.optString("browser_download_url", "").ifBlank { null }
                            apkName = name
                            apkSize = asset.optLong("size", 0L)
                            assetDigest = extractSha256FromDigest(asset.optString("digest", ""))
                            break
                        }
                    }
                }

                val expectedSha256 = assetDigest ?: extractSha256FromChangelog(changelog)

                val release = AppReleaseInfo(
                    tagName = tagName,
                    versionName = versionName,
                    releaseTitle = releaseTitle,
                    changelog = changelog,
                    publishedAt = publishedAt,
                    apkDownloadUrl = apkUrl,
                    apkFileName = apkName,
                    apkSizeBytes = apkSize,
                    htmlUrl = htmlUrl,
                    expectedSha256 = expectedSha256
                )

                if (VersionComparator.isRemoteNewer(versionName, currentVersion)) {
                    UpdateCheckResult.UpdateAvailable(release)
                } else {
                    UpdateCheckResult.UpToDate(
                        currentVersion = VersionComparator.normalize(currentVersion),
                        checkedAtLabel = "Checked at ${timeFormat.format(Date())}"
                    )
                }
            } catch (e: Exception) {
                UpdateCheckResult.Error(
                    e.localizedMessage ?: "Unable to reach GitHub. Check your internet connection."
                )
            } finally {
                connection?.disconnect()
            }
        }

    override suspend fun downloadApk(
        url: String,
        destinationFile: File,
        expectedSha256: String?,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            destinationFile.parentFile?.mkdirs()
            if (destinationFile.exists()) {
                destinationFile.delete()
            }

            connection = openFollowingRedirects(url)
            val code = connection.responseCode
            if (code !in 200..299) {
                return@withContext Result.failure(
                    IllegalStateException("Download failed with HTTP $code")
                )
            }

            val totalBytes = connection.contentLengthLong
            val buffer = ByteArray(8 * 1024)
            var downloaded = 0L
            val sha256Digest = MessageDigest.getInstance("SHA-256")

            connection.inputStream.use { input ->
                FileOutputStream(destinationFile).use { output ->
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        sha256Digest.update(buffer, 0, read)
                        downloaded += read
                        onProgress(downloaded, totalBytes)
                    }
                    output.flush()
                }
            }

            val expectedClean = expectedSha256?.trim()?.lowercase(Locale.US)?.takeIf { it.length == 64 }
            if (expectedClean != null) {
                val actualHex = sha256Digest.digest().joinToString("") { "%02x".format(it) }
                if (actualHex != expectedClean) {
                    destinationFile.delete()
                    return@withContext Result.failure(
                        SecurityException("APK SHA-256 verification failed. Aborting update.")
                    )
                }
            }

            Result.success(destinationFile)
        } catch (e: Exception) {
            destinationFile.delete()
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }

    private fun openFollowingRedirects(startUrl: String): HttpURLConnection {
        var currentUrl = startUrl
        var redirects = 0
        while (redirects < 6) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 15_000
                readTimeout = 20_000
                setRequestProperty("User-Agent", "Lavishly-Android-Updater")
            }
            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_MOVED_PERM ||
                code == HttpURLConnection.HTTP_MOVED_TEMP ||
                code == 307 ||
                code == 308
            ) {
                val next = conn.getHeaderField("Location")
                conn.disconnect()
                if (next.isNullOrBlank()) return conn
                currentUrl = next
                redirects++
            } else {
                return conn
            }
        }
        throw IllegalStateException("Too many redirects while downloading APK")
    }

    private fun formatIsoDate(iso: String): String {
        if (iso.isBlank()) return "Recent"
        return iso.substringBefore("T")
    }

    companion object {
        internal fun extractSha256FromDigest(rawDigest: String): String? {
            val clean = rawDigest.trim().removePrefix("sha256:").lowercase(Locale.US)
            return clean.takeIf { it.matches(Regex("[0-9a-f]{64}")) }
        }

        internal fun extractSha256FromChangelog(changelog: String): String? {
            val regex = Regex("(?i)sha-?256[:\\s]+([0-9a-f]{64})")
            return regex.find(changelog)?.groupValues?.getOrNull(1)?.lowercase(Locale.US)
        }
    }
}
