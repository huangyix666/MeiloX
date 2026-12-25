package com.ljyh.mei.ui.navigation

import androidx.datastore.preferences.core.preferencesOf
import com.ljyh.mei.constants.DefaultTabKey
import com.ljyh.mei.constants.DownloadsEnabledKey
import com.ljyh.mei.constants.DownloadsTabEnabledKey
import com.ljyh.mei.constants.LastSelectedTabKey
import com.ljyh.mei.constants.LibraryTabEnabledKey
import com.ljyh.mei.constants.NavigationTabOrderKey
import com.ljyh.mei.constants.RestoreLastTabKey
import com.ljyh.mei.ui.screen.Index
import org.junit.Assert.assertEquals
import org.junit.Test

class StartupNavigationTest {
    @Test fun existingUsersKeepHomeUntilTheyOptIn() {
        assertEquals(Index.Home, startupTab(preferencesOf(LastSelectedTabKey to "Library")))
        assertEquals(Index.DefaultOrder, availableNavigationTabs(null))
    }

    @Test fun fixedLibraryAndRestoreModeUseDifferentPreferences() {
        val prefs = preferencesOf(DefaultTabKey to "Library", LastSelectedTabKey to "FindMusic")
        assertEquals(Index.Library, startupTab(prefs))
        assertEquals(Index.FindMusic, startupTab(prefs.toMutablePreferences().apply {
            this[RestoreLastTabKey] = true
        }))
    }

    @Test fun unavailableAndNonContentTabsFallBackToHome() {
        for (name in listOf("Settings", "Search", "Unknown", "Downloads")) {
            assertEquals(Index.Home, startupTab(preferencesOf(DefaultTabKey to name)))
        }
        assertEquals(Index.Home, startupTab(preferencesOf(
            RestoreLastTabKey to true, LastSelectedTabKey to "Library", LibraryTabEnabledKey to false,
        )))
        assertEquals(Index.Home, startupTab(preferencesOf(
            DefaultTabKey to "Downloads", DownloadsTabEnabledKey to true, DownloadsEnabledKey to false,
        )))
    }

    @Test fun navigationHonorsOrderAndAppendsNewlyEnabledTabs() {
        val prefs = preferencesOf(
            NavigationTabOrderKey to "Settings,Library,Home,Library,Search,FindMusic",
            DownloadsTabEnabledKey to true,
            DefaultTabKey to "Downloads",
        )
        assertEquals(listOf(Index.Home, Index.Library, Index.FindMusic, Index.Downloads, Index.Settings),
            availableNavigationTabs(prefs))
        assertEquals(Index.Downloads, startupTab(prefs))
    }
}
