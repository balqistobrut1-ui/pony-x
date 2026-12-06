package com.example

import com.example.model.PinCategories
import com.example.model.ReportReasons
import com.example.model.StarterPinCatalog
import com.example.model.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun defaultUserProfileHasSafeModeOnAnd18PlusOff() {
        val profile = UserProfile()
        assertTrue(profile.safeModeEnabled)
        assertFalse(profile.allowAdult18Plus)
        assertFalse(profile.ageVerified18Plus)
        assertTrue(profile.devModerationAlertsEnabled)
    }

    @Test
    fun starterCatalogIncludesSensitiveAnd18PlusEntries() {
        assertTrue(StarterPinCatalog.seeds.isNotEmpty())
        assertTrue(StarterPinCatalog.seeds.any { it.sensitive && !it.adult18Plus })
        assertTrue(StarterPinCatalog.seeds.any { it.adult18Plus })
        assertTrue(PinCategories.all.contains("18+ Dewasa"))
        assertTrue(ReportReasons.options.isNotEmpty())
    }
}
