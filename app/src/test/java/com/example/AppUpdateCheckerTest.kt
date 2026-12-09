package com.example

import com.example.util.AppShareUtils
import com.example.util.AppUpdateChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateCheckerTest {

    @Test
    fun `verify developer contact email and Facebook link`() {
        assertEquals("htunofficial9@gmail.com", AppShareUtils.DEVELOPER_EMAIL)
        assertEquals(
            "https://www.facebook.com/share/1F6WQShpdN/",
            AppShareUtils.DEVELOPER_FACEBOOK_URL
        )
    }

    @Test
    fun `verify build number parsing from release tags`() {
        assertEquals(14, AppUpdateChecker.parseBuildNumberFromTag("apk-14"))
        assertEquals(42, AppUpdateChecker.parseBuildNumberFromTag("build_42"))
        assertEquals(7, AppUpdateChecker.parseBuildNumberFromTag("v7"))
        assertNull(AppUpdateChecker.parseBuildNumberFromTag("v2.1.0"))
        assertNull(AppUpdateChecker.parseBuildNumberFromTag(""))
    }

    @Test
    fun `verify remote release comparison against current build number`() {
        assertTrue(AppUpdateChecker.isRemoteNewer(currentBuild = 10, remoteTag = "apk-11"))
        assertFalse(AppUpdateChecker.isRemoteNewer(currentBuild = 10, remoteTag = "apk-10"))
        assertFalse(AppUpdateChecker.isRemoteNewer(currentBuild = 10, remoteTag = "apk-9"))
        assertTrue(AppUpdateChecker.isRemoteNewer(currentBuild = 10, remoteTag = "v3.0.0"))
    }
}
