package com.nuvio.app.features.settings

import com.nuvio.app.features.streams.StreamItem
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString

@Serializable
internal data class LumoraPlaybackPreferences(
    val pinnedProviders: Set<String> = emptySet(),
    val preferredServers: Map<String, String> = emptyMap(),
) {
    fun toggleProvider(key: String) = copy(pinnedProviders = if (key in pinnedProviders) pinnedProviders - key else pinnedProviders + key)
    fun toggleServer(provider: String, label: String) = copy(preferredServers = if (preferredServers[provider] == label) preferredServers - provider else preferredServers + (provider to label))
    companion object {
        fun read(): LumoraPlaybackPreferences = runCatching {
            Json.decodeFromString<LumoraPlaybackPreferences>(ThemeSettingsStorage.loadLumoraPlaybackPreferences().orEmpty())
        }.getOrDefault(LumoraPlaybackPreferences())
        fun write(value: LumoraPlaybackPreferences) = ThemeSettingsStorage.saveLumoraPlaybackPreferences(Json.encodeToString(value))
        fun rank(stream: StreamItem, prefs: LumoraPlaybackPreferences): Int =
            if (stream.name?.takeIf { it.isNotBlank() }?.let { prefs.preferredServers[stream.addonId] == it } == true) 0 else 1
    }
}
