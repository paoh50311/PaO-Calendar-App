package com.example

import com.example.ads.AdMobConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdMobConfigTest {

    @Test
    fun `verify AdMob App ID matches configured PaO Calendar ID`() {
        assertEquals("ca-app-pub-1696889196958891~5598436172", AdMobConfig.APP_ID)
    }

    @Test
    fun `verify test flag selects Google official test banner ad unit ID`() {
        assertEquals(
            AdMobConfig.TEST_BANNER_AD_UNIT_ID,
            AdMobConfig.resolveBannerAdUnitId(useTest = true)
        )
        assertTrue(AdMobConfig.TEST_BANNER_AD_UNIT_ID.startsWith("ca-app-pub-3940256099942544/"))
    }

    @Test
    fun `verify production flag selects live PaO Calendar banner ad unit ID`() {
        assertEquals(
            "ca-app-pub-1696889196958891/5841978752",
            AdMobConfig.resolveBannerAdUnitId(useTest = false)
        )
    }

    @Test
    fun `verify debug build defaults to test ads`() {
        assertTrue(AdMobConfig.useTestAds)
        assertEquals(AdMobConfig.TEST_BANNER_AD_UNIT_ID, AdMobConfig.resolveBannerAdUnitId())
    }
}
