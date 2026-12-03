package com.soumit.lavishly.ui.updater

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.soumit.lavishly.data.updater.AppReleaseInfo
import com.soumit.lavishly.data.updater.AppUpdateRepository
import com.soumit.lavishly.data.updater.GitHubReleaseRepository
import com.soumit.lavishly.data.updater.UpdateCheckResult
import com.soumit.lavishly.data.updater.UpdaterStatus
import com.soumit.lavishly.data.updater.VersionComparator
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.security.MessageDigest

data class AppUpdaterUiState(
    val currentVersion: String = "1.0",
    val repoDisplay: String = "${AppReleaseInfo.GITHUB_REPO_OWNER}/${AppReleaseInfo.GITHUB_REPO_NAME}",
    val repoUrl: String = AppReleaseInfo.GITHUB_REPO_URL,
    val status: UpdaterStatus = UpdaterStatus.Idle,
    val autoCheckOnLaunch: Boolean = true,
    val skippedVersion: String? = null,
    val lastCheckedLabel: String? = null,
    val isSheetOpen: Boolean = false,
    val isBannerDismissed: Boolean = false,
    val snackbarMessage: String? = null
) {
    val activeBannerRelease: AppReleaseInfo?
        get() {
            if (isBannerDismissed) return null
            return when (val s = status) {
                is UpdaterStatus.UpdateAvailable -> {
                    if (s.release.versionName == skippedVersion) null else s.release
                }
                is UpdaterStatus.ReadyToInstall -> s.release
                else -> null
            }
        }
}

class AppUpdaterViewModel(
    application: Application,
    private val repository: AppUpdateRepository = GitHubReleaseRepository()
) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("lavishly_updater", Context.MODE_PRIVATE)

    private val installedVersion: String = runCatching {
        val pkgInfo = application.packageManager.getPackageInfo(application.packageName, 0)
        pkgInfo.versionName ?: "1.0"
    }.getOrDefault("1.0")

    private val _uiState = MutableStateFlow(
        AppUpdaterUiState(
            currentVersion = VersionComparator.normalize(installedVersion),
            autoCheckOnLaunch = prefs.getBoolean(KEY_AUTO_CHECK, true),
            skippedVersion = prefs.getString(KEY_SKIPPED_VERSION, null),
            lastCheckedLabel = prefs.getString(KEY_LAST_CHECKED, null)
        )
    )
    val uiState: StateFlow<AppUpdaterUiState> = _uiState.asStateFlow()

    private var hasPerformedLaunchCheck = false
    private var downloadJob: Job? = null

    fun checkOnLaunchIfEnabled() {
        if (hasPerformedLaunchCheck) return
        hasPerformedLaunchCheck = true
        if (!_uiState.value.autoCheckOnLaunch) return
        checkForUpdates(fromUser = false)
    }

    fun checkForUpdates(fromUser: Boolean = true) {
        if (_uiState.value.status is UpdaterStatus.Checking ||
            _uiState.value.status is UpdaterStatus.Downloading
        ) {
            if (fromUser) {
                _uiState.update { it.copy(isSheetOpen = true) }
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    status = UpdaterStatus.Checking,
                    isSheetOpen = if (fromUser) true else it.isSheetOpen
                )
            }

            when (val result = repository.fetchLatestRelease(installedVersion)) {
                is UpdateCheckResult.UpdateAvailable -> {
                    _uiState.update {
                        it.copy(
                            status = UpdaterStatus.UpdateAvailable(result.release),
                            isBannerDismissed = false,
                            lastCheckedLabel = "Update ${result.release.tagName} available"
                        )
                    }
                    prefs.edit { putString(KEY_LAST_CHECKED, "Update ${result.release.tagName} available") }
                }

                is UpdateCheckResult.UpToDate -> {
                    prefs.edit { putString(KEY_LAST_CHECKED, result.checkedAtLabel) }
                    _uiState.update {
                        it.copy(
                            status = UpdaterStatus.UpToDate(result.currentVersion, result.checkedAtLabel),
                            lastCheckedLabel = result.checkedAtLabel
                        )
                    }
                }

                is UpdateCheckResult.NoReleasePublished -> {
                    if (fromUser) {
                        _uiState.update {
                            it.copy(status = UpdaterStatus.NoReleasePublished(result.message))
                        }
                    } else {
                        _uiState.update { it.copy(status = UpdaterStatus.Idle) }
                    }
                }

                is UpdateCheckResult.Error -> {
                    if (fromUser) {
                        _uiState.update {
                            it.copy(status = UpdaterStatus.Error(result.message))
                        }
                    } else {
                        _uiState.update { it.copy(status = UpdaterStatus.Idle) }
                    }
                }
            }
        }
    }

    fun startDownload() {
        val release = when (val s = _uiState.value.status) {
            is UpdaterStatus.UpdateAvailable -> s.release
            is UpdaterStatus.ReadyToInstall -> s.release
            else -> return
        }

        downloadJob?.cancel()
        downloadJob = viewModelScope.launch {
            val apkUrl = release.apkDownloadUrl
            if (apkUrl.isNullOrBlank()) {
                openReleasesInBrowser(release.htmlUrl)
                return@launch
            }

            val ctx = getApplication<Application>()
            val safeName = (release.apkFileName ?: "Lavishly-${release.versionName}.apk")
                .replace(Regex("[^A-Za-z0-9._-]"), "_")
            val destFile = File(File(ctx.cacheDir, "updates"), safeName)

            _uiState.update {
                it.copy(
                    status = UpdaterStatus.Downloading(
                        release = release,
                        progress = 0f,
                        downloadedBytes = 0L,
                        totalBytes = release.apkSizeBytes
                    )
                )
            }

            val result = repository.downloadApk(
                url = apkUrl,
                destinationFile = destFile,
                expectedSha256 = release.expectedSha256
            ) { downloaded, total ->
                val effectiveTotal = if (total > 0L) total else release.apkSizeBytes
                val fraction = if (effectiveTotal > 0L) {
                    (downloaded.toFloat() / effectiveTotal.toFloat()).coerceIn(0f, 1f)
                } else {
                    0f
                }
                _uiState.update {
                    it.copy(
                        status = UpdaterStatus.Downloading(
                            release = release,
                            progress = fraction,
                            downloadedBytes = downloaded,
                            totalBytes = effectiveTotal
                        )
                    )
                }
            }

            result.fold(
                onSuccess = { downloadedFile ->
                    if (!verifyApkSigningCertificate(ctx, downloadedFile)) {
                        downloadedFile.delete()
                        _uiState.update {
                            it.copy(
                                status = UpdaterStatus.Error(
                                    "Update verification failed: APK signing certificate does not match this app."
                                )
                            )
                        }
                        return@fold
                    }

                    val needsPerm = !canRequestInstallPackages()
                    _uiState.update {
                        it.copy(
                            status = UpdaterStatus.ReadyToInstall(
                                release = release,
                                apkFile = downloadedFile,
                                needsInstallPermission = needsPerm
                            )
                        )
                    }
                    if (!needsPerm) {
                        launchApkInstaller(downloadedFile)
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            status = UpdaterStatus.Error(
                                error.localizedMessage ?: "APK download failed."
                            )
                        )
                    }
                }
            )
        }
    }

    fun cancelDownload() {
        downloadJob?.cancel()
        downloadJob = null
        val current = _uiState.value.status
        if (current is UpdaterStatus.Downloading) {
            _uiState.update {
                it.copy(
                    status = UpdaterStatus.UpdateAvailable(current.release),
                    snackbarMessage = "Download cancelled"
                )
            }
        }
    }

    fun installDownloadedApk() {
        val ready = _uiState.value.status as? UpdaterStatus.ReadyToInstall ?: return

        if (!canRequestInstallPackages()) {
            _uiState.update {
                it.copy(status = ready.copy(needsInstallPermission = true))
            }
            openInstallPermissionSettings()
            return
        }

        val apkFile = ready.apkFile ?: return
        val ctx = getApplication<Application>()
        if (!verifyApkSigningCertificate(ctx, apkFile)) {
            apkFile.delete()
            _uiState.update {
                it.copy(
                    status = UpdaterStatus.Error(
                        "Update verification failed: APK signing certificate does not match this app."
                    )
                )
            }
            return
        }
        launchApkInstaller(apkFile)
    }

    fun openInstallPermissionSettings() {
        val ctx = getApplication<Application>()
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${ctx.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { ctx.startActivity(intent) }
    }

    fun recheckInstallPermission() {
        val ready = _uiState.value.status as? UpdaterStatus.ReadyToInstall ?: return
        val needsPerm = !canRequestInstallPackages()
        if (ready.needsInstallPermission != needsPerm) {
            _uiState.update {
                it.copy(status = ready.copy(needsInstallPermission = needsPerm))
            }
        }
    }

    fun skipVersion(versionName: String) {
        prefs.edit { putString(KEY_SKIPPED_VERSION, versionName) }
        _uiState.update {
            it.copy(
                skippedVersion = versionName,
                isSheetOpen = false,
                isBannerDismissed = true,
                snackbarMessage = "Skipped v$versionName"
            )
        }
    }

    fun clearSkippedVersion() {
        prefs.edit { remove(KEY_SKIPPED_VERSION) }
        _uiState.update { it.copy(skippedVersion = null) }
    }

    fun setAutoCheckOnLaunch(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_AUTO_CHECK, enabled) }
        _uiState.update { it.copy(autoCheckOnLaunch = enabled) }
    }

    fun openUpdateSheet() {
        _uiState.update { it.copy(isSheetOpen = true) }
        if (_uiState.value.status is UpdaterStatus.Idle) {
            checkForUpdates(fromUser = true)
        }
    }

    fun dismissUpdateSheet() {
        _uiState.update { it.copy(isSheetOpen = false) }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(isBannerDismissed = true) }
    }

    fun openReleasesInBrowser(url: String = AppReleaseInfo.GITHUB_RELEASES_PAGE) {
        val ctx = getApplication<Application>()
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { ctx.startActivity(intent) }.onFailure {
            _uiState.update { it.copy(snackbarMessage = "Unable to open browser for $url") }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun canRequestInstallPackages(): Boolean {
        return getApplication<Application>().packageManager.canRequestPackageInstalls()
    }

    private fun verifyApkSigningCertificate(context: Context, apkFile: File): Boolean {
        if (!apkFile.exists() || !apkFile.isFile) return false
        return runCatching {
            val pm = context.packageManager
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                PackageManager.GET_SIGNING_CERTIFICATES
            } else {
                @Suppress("DEPRECATION")
                PackageManager.GET_SIGNATURES
            }
            val installedInfo = pm.getPackageInfo(context.packageName, flags)
            val archiveInfo = pm.getPackageArchiveInfo(apkFile.absolutePath, flags)
                ?: return false
            if (archiveInfo.packageName != context.packageName) {
                return false
            }
            val installedDigests = extractSigningDigests(installedInfo)
            val archiveDigests = extractSigningDigests(archiveInfo)
            installedDigests.isNotEmpty() &&
                archiveDigests.isNotEmpty() &&
                archiveDigests.any { it in installedDigests }
        }.getOrDefault(false)
    }

    private fun extractSigningDigests(pkgInfo: PackageInfo): Set<String> {
        val digest = MessageDigest.getInstance("SHA-256")
        val rawSignatures: Array<android.content.pm.Signature>? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val signingInfo = pkgInfo.signingInfo
                signingInfo?.apkContentsSigners ?: signingInfo?.signingCertificateHistory
            } else {
                @Suppress("DEPRECATION")
                pkgInfo.signatures
            }
        return rawSignatures
            ?.map { sig ->
                digest.reset()
                digest.digest(sig.toByteArray()).joinToString("") { "%02x".format(it) }
            }
            ?.toSet()
            .orEmpty()
    }

    private fun launchApkInstaller(apkFile: File) {
        val ctx = getApplication<Application>()
        runCatching {
            val contentUri = FileProvider.getUriForFile(
                ctx,
                "${ctx.packageName}.fileprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            ctx.startActivity(installIntent)
        }.onFailure { err ->
            _uiState.update {
                it.copy(snackbarMessage = "Installer error: ${err.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    companion object {
        private const val KEY_AUTO_CHECK = "auto_check_on_launch"
        private const val KEY_SKIPPED_VERSION = "skipped_version"
        private const val KEY_LAST_CHECKED = "last_checked_label"
    }
}
