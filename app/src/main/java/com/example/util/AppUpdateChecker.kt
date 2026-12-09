package com.example.util

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

sealed interface UpdateCheckResult {
    data object Checking : UpdateCheckResult

    data class UpdateAvailable(
        val latestTag: String,
        val latestTitle: String,
        val latestBuildNumber: Int?,
        val publishedDate: String,
        val releaseNotes: String,
        val downloadUrl: String,
        val releasePageUrl: String
    ) : UpdateCheckResult

    data class UpToDate(
        val currentVersion: String,
        val currentBuild: Int,
        val latestTag: String,
        val releasePageUrl: String
    ) : UpdateCheckResult

    data class Error(
        val reason: String,
        val fallbackDownloadUrl: String,
        val releasePageUrl: String
    ) : UpdateCheckResult
}

/**
 * Checks the public GitHub Releases API for a newer Pa'O Calendar release.
 * Never downloads or executes code inside the app — updates are opened safely
 * in the user's external browser via [AppShareUtils.openUpdateDownload].
 */
object AppUpdateChecker {
    private const val CONNECT_TIMEOUT_MS = 8_000
    private const val READ_TIMEOUT_MS = 8_000
    private val APK_TAG_REGEX = Regex("""(?:apk[-_]?|build[-_]?)(\d+)""", RegexOption.IGNORE_CASE)
    private val TRAILING_DIGITS_REGEX = Regex("""(\d+)$""")

    fun parseBuildNumberFromTag(tag: String): Int? {
        val trimmed = tag.trim()
        if (trimmed.isEmpty()) return null
        APK_TAG_REGEX.find(trimmed)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { return it }
        // Only use trailing digits for single-segment tags (avoid confusing semver patch e.g. v2.1.0)
        if (!trimmed.contains('.')) {
            TRAILING_DIGITS_REGEX.find(trimmed)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { return it }
        }
        return null
    }

    fun isRemoteNewer(currentBuild: Int, remoteTag: String): Boolean {
        val remoteBuild = parseBuildNumberFromTag(remoteTag) ?: return true
        return remoteBuild > currentBuild
    }

    suspend fun checkForUpdate(
        apiUrl: String = BuildConfig.APP_RELEASE_API_URL,
        currentBuild: Int = BuildConfig.APP_BUILD_NUMBER,
        currentVersion: String = BuildConfig.VERSION_NAME
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val url = URL(apiUrl)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "PaO-Calendar-Android/$currentVersion")
            }

            val statusCode = connection.responseCode
            if (statusCode !in 200..299) {
                return@withContext UpdateCheckResult.Error(
                    reason = "HTTP $statusCode",
                    fallbackDownloadUrl = BuildConfig.APP_DOWNLOAD_URL,
                    releasePageUrl = BuildConfig.APP_RELEASE_PAGE_URL
                )
            }

            val bodyText = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(bodyText)

            val tagName = json.optString("tag_name").trim()
            val releaseTitle = json.optString("name").trim().ifEmpty { tagName }
            val htmlUrl = json.optString("html_url").trim().ifEmpty { BuildConfig.APP_RELEASE_PAGE_URL }
            val publishedAt = json.optString("published_at").trim().take(10)
            val rawNotes = json.optString("body").trim()

            var apkAssetUrl = BuildConfig.APP_DOWNLOAD_URL
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name")
                    val browserDownloadUrl = asset.optString("browser_download_url")
                    if (name.endsWith(".apk", ignoreCase = true) &&
                        browserDownloadUrl.startsWith("https://")
                    ) {
                        apkAssetUrl = browserDownloadUrl
                        break
                    }
                }
            }

            val safeReleasePageUrl = if (htmlUrl.startsWith("https://")) {
                htmlUrl
            } else {
                BuildConfig.APP_RELEASE_PAGE_URL
            }

            val remoteBuild = parseBuildNumberFromTag(tagName)
            if (tagName.isNotEmpty() && isRemoteNewer(currentBuild, tagName)) {
                UpdateCheckResult.UpdateAvailable(
                    latestTag = tagName,
                    latestTitle = releaseTitle,
                    latestBuildNumber = remoteBuild,
                    publishedDate = publishedAt,
                    releaseNotes = rawNotes,
                    downloadUrl = apkAssetUrl,
                    releasePageUrl = safeReleasePageUrl
                )
            } else {
                UpdateCheckResult.UpToDate(
                    currentVersion = currentVersion,
                    currentBuild = currentBuild,
                    latestTag = tagName.ifEmpty { "v$currentVersion" },
                    releasePageUrl = safeReleasePageUrl
                )
            }
        } catch (e: Exception) {
            UpdateCheckResult.Error(
                reason = e.message ?: "Network unavailable",
                fallbackDownloadUrl = BuildConfig.APP_DOWNLOAD_URL,
                releasePageUrl = BuildConfig.APP_RELEASE_PAGE_URL
            )
        } finally {
            connection?.disconnect()
        }
    }
}
