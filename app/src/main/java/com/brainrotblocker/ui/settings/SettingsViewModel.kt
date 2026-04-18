package com.brainrotblocker.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.brainrotblocker.prefs.AppPreferences
import kotlinx.coroutines.launch

class SettingsViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = AppPreferences(app)

    val masterEnabled = prefs.masterEnabled
    val instagramEnabled = prefs.instagramEnabled
    val youtubeEnabled = prefs.youtubeEnabled

    fun setMasterEnabled(enabled: Boolean) = viewModelScope.launch {
        prefs.setMasterEnabled(enabled)
    }

    fun setInstagramEnabled(enabled: Boolean) = viewModelScope.launch {
        prefs.setInstagramEnabled(enabled)
    }

    fun setYoutubeEnabled(enabled: Boolean) = viewModelScope.launch {
        prefs.setYoutubeEnabled(enabled)
    }
}
