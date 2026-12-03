package com.soumit.lavishly.data.updater

import java.io.File

data class AppReleaseInfo(
    val tagName: String,
    val versionName: String,
    val releaseTitle: String,
    val changelog: String,
    val publishedAt: String,
    val apkDownloadUrl: String?,
    val apkFileName: String?,
    val apkSizeBytes: Long,
    val htmlUrl: String = GITHUB_RELEASES_PAGE,
    val expectedSha256: String? = null
) {
    fun formattedSize(): String {
        if (apkSizeBytes <= 0L) return "Unknown size"
        val mb = apkSizeBytes / (1024.0 * 1024.0)
        return String.format(java.util.Locale.US, "%.1f MB", mb)
    }

    companion object {
        const val GITHUB_REPO_OWNER = "IamSoumitDas"
        const val GITHUB_REPO_NAME = "Lavishly"
        const val GITHUB_REPO_URL = "https://github.com/IamSoumitDas/Lavishly"
        const val GITHUB_RELEASES_PAGE = "https://github.com/IamSoumitDas/Lavishly/releases"
        const val GITHUB_LATEST_API =
            "https://api.github.com/repos/IamSoumitDas/Lavishly/releases/latest"
    }
}

sealed interface UpdateCheckResult {
    data class UpdateAvailable(val release: AppReleaseInfo) : UpdateCheckResult
    data class UpToDate(val currentVersion: String, val checkedAtLabel: String) : UpdateCheckResult
    data class NoReleasePublished(val currentVersion: String, val message: String) : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

sealed interface UpdaterStatus {
    data object Idle : UpdaterStatus
    data object Checking : UpdaterStatus
    data class UpToDate(val currentVersion: String, val checkedAtLabel: String) : UpdaterStatus
    data class NoReleasePublished(val message: String) : UpdaterStatus
    data class UpdateAvailable(val release: AppReleaseInfo) : UpdaterStatus
    data class Downloading(
        val release: AppReleaseInfo,
        val progress: Float,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : UpdaterStatus
    data class ReadyToInstall(
        val release: AppReleaseInfo,
        val apkFile: File?,
        val needsInstallPermission: Boolean
    ) : UpdaterStatus
    data class Error(val message: String) : UpdaterStatus
}

object VersionComparator {
    fun normalize(raw: String): String = raw.trim().removePrefix("v").removePrefix("V")

    fun isRemoteNewer(remoteVersion: String, currentVersion: String): Boolean {
        val remoteParts = extractNumericParts(remoteVersion)
        val currentParts = extractNumericParts(currentVersion)
        val maxLen = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r > c) return true
            if (r < c) return false
        }
        return false
    }

    private fun extractNumericParts(version: String): List<Int> {
        val matches = Regex("\\d+").findAll(normalize(version))
        return matches.mapNotNull { it.value.toIntOrNull() }.toList()
    }
}
