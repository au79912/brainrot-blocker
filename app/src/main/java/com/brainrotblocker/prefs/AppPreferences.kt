package com.brainrotblocker.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "blocker_prefs")

class AppPreferences(private val context: Context) {

    private val MASTER_ENABLED = booleanPreferencesKey("master_enabled")
    private val INSTAGRAM_ENABLED = booleanPreferencesKey("instagram_enabled")
    private val YOUTUBE_ENABLED = booleanPreferencesKey("youtube_enabled")

    val masterEnabled: Flow<Boolean> = context.dataStore.data.map { it[MASTER_ENABLED] ?: true }
    val instagramEnabled: Flow<Boolean> = context.dataStore.data.map { it[INSTAGRAM_ENABLED] ?: true }
    val youtubeEnabled: Flow<Boolean> = context.dataStore.data.map { it[YOUTUBE_ENABLED] ?: true }

    suspend fun setMasterEnabled(enabled: Boolean) {
        context.dataStore.edit { it[MASTER_ENABLED] = enabled }
    }

    suspend fun setInstagramEnabled(enabled: Boolean) {
        context.dataStore.edit { it[INSTAGRAM_ENABLED] = enabled }
    }

    suspend fun setYoutubeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[YOUTUBE_ENABLED] = enabled }
    }

    // Synchronous reads for use in the AccessibilityService hot path.
    // Safe because the service runs on a background thread.
    fun isMasterEnabledSync(): Boolean = runBlocking {
        context.dataStore.data.first()[MASTER_ENABLED] ?: true
    }

    fun isPackageEnabledSync(pkg: String): Boolean = runBlocking {
        val key = when (pkg) {
            INSTAGRAM_PKG -> INSTAGRAM_ENABLED
            YOUTUBE_PKG -> YOUTUBE_ENABLED
            else -> return@runBlocking false
        }
        context.dataStore.data.first()[key] ?: true
    }

    companion object {
        const val INSTAGRAM_PKG = "com.instagram.android"
        const val YOUTUBE_PKG = "com.google.android.youtube"
    }
}
