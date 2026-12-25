package com.ljyh.mei.ui.navigation

import androidx.datastore.preferences.core.Preferences
import com.ljyh.mei.constants.DefaultTabKey
import com.ljyh.mei.constants.LastSelectedTabKey
import com.ljyh.mei.constants.RestoreLastTabKey
import com.ljyh.mei.constants.PodcastsEnabledKey
import com.ljyh.mei.constants.DownloadsEnabledKey
import com.ljyh.mei.constants.CloudMusicEnabledKey
import com.ljyh.mei.constants.ListeningHistoryEnabledKey
import com.ljyh.mei.constants.FindMusicTabEnabledKey
import com.ljyh.mei.constants.LibraryTabEnabledKey
import com.ljyh.mei.constants.PodcastsTabEnabledKey
import com.ljyh.mei.constants.DownloadsTabEnabledKey
import com.ljyh.mei.constants.CloudMusicTabEnabledKey
import com.ljyh.mei.constants.ListeningHistoryTabEnabledKey
import com.ljyh.mei.constants.NavigationTabOrderKey
import com.ljyh.mei.ui.screen.Index

internal fun availableNavigationTabs(prefs: Preferences?): List<Index> {
    val available = buildList {
        if (prefs?.get(FindMusicTabEnabledKey) != false) add(Index.FindMusic)
        if (prefs?.get(PodcastsEnabledKey) != false && prefs?.get(PodcastsTabEnabledKey) == true) add(Index.Podcasts)
        if (prefs?.get(LibraryTabEnabledKey) != false) add(Index.Library)
        if (prefs?.get(DownloadsEnabledKey) != false && prefs?.get(DownloadsTabEnabledKey) == true) add(Index.Downloads)
        if (prefs?.get(CloudMusicEnabledKey) != false && prefs?.get(CloudMusicTabEnabledKey) == true) add(Index.Cloud)
        if (prefs?.get(ListeningHistoryEnabledKey) != false && prefs?.get(ListeningHistoryTabEnabledKey) == true) add(Index.History)
    }
    val order = prefs?.get(NavigationTabOrderKey)?.split(',') ?: Index.DefaultOrder.map(Index::name)
    val ordered = order.mapNotNull { name -> available.firstOrNull { it.name == name } }
    return listOf(Index.Home) + (ordered + available).distinct() + Index.Settings
}

internal fun startupTab(prefs: Preferences): Index {
    val key = if (prefs[RestoreLastTabKey] == true) LastSelectedTabKey else DefaultTabKey
    return availableNavigationTabs(prefs).firstOrNull { it != Index.Settings && it.name == prefs[key] }
        ?: Index.Home
}
