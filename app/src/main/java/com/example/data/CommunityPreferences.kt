package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.solakliDataStore by preferencesDataStore(name = "solakli_preferences")

class CommunityPreferences(private val context: Context) {
    private val communityRoomUrlKey = stringPreferencesKey("community_room_url")
    private val communityRoomLabelKey = stringPreferencesKey("community_room_label")

    val communityRoomUrl: Flow<String> = context.solakliDataStore.data.map { prefs ->
        prefs[communityRoomUrlKey].orEmpty()
    }

    val communityRoomLabel: Flow<String> = context.solakliDataStore.data.map { prefs ->
        prefs[communityRoomLabelKey].orEmpty()
    }

    suspend fun saveCommunityRoom(url: String, label: String) {
        context.solakliDataStore.edit { prefs ->
            prefs[communityRoomUrlKey] = url.trim()
            prefs[communityRoomLabelKey] = label.trim()
        }
    }

    suspend fun clearCommunityRoom() {
        context.solakliDataStore.edit { prefs ->
            prefs.remove(communityRoomUrlKey)
            prefs.remove(communityRoomLabelKey)
        }
    }
}
