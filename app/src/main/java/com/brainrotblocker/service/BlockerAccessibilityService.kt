package com.brainrotblocker.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import com.brainrotblocker.audio.AudioMuteManager
import com.brainrotblocker.detection.InstagramReelsStrategy
import com.brainrotblocker.detection.VideoRegionDetector
import com.brainrotblocker.detection.YouTubeShortsStrategy
import com.brainrotblocker.model.DetectedRegion
import com.brainrotblocker.overlay.OverlayManager
import com.brainrotblocker.prefs.AppPreferences

class BlockerAccessibilityService : AccessibilityService() {

    private lateinit var overlayManager: OverlayManager
    private lateinit var audioMuteManager: AudioMuteManager
    private lateinit var detector: VideoRegionDetector
    private lateinit var prefs: AppPreferences

    private var lastRegion: DetectedRegion? = null
    private val handler = Handler(Looper.getMainLooper())

    private val hideRunnable = Runnable { hideOverlayAndUnmute() }

    override fun onServiceConnected() {
        overlayManager = OverlayManager(this)
        audioMuteManager = AudioMuteManager(this)
        detector = VideoRegionDetector(
            listOf(InstagramReelsStrategy(), YouTubeShortsStrategy())
        )
        prefs = AppPreferences(this)

        startService(Intent(this, BlockerForegroundService::class.java))
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val pkg = event.packageName?.toString() ?: return

        if (!prefs.isMasterEnabledSync()) {
            hideOverlayAndUnmute()
            return
        }

        if (!prefs.isPackageEnabledSync(pkg)) {
            hideOverlayAndUnmute()
            return
        }

        handler.removeCallbacks(hideRunnable)

        val root = rootInActiveWindow ?: run {
            handler.postDelayed(hideRunnable, HIDE_DEBOUNCE_MS)
            return
        }

        try {
            val region = detector.detect(root, pkg)
            if (region != null) {
                showOverlayAndMute(region)
            } else {
                // Brief delay before hiding to absorb scroll pagination flicker
                handler.postDelayed(hideRunnable, HIDE_DEBOUNCE_MS)
            }
        } finally {
            root.recycle()
        }
    }

    override fun onInterrupt() {
        hideOverlayAndUnmute()
    }

    override fun onDestroy() {
        hideOverlayAndUnmute()
        audioMuteManager.release()
        stopService(Intent(this, BlockerForegroundService::class.java))
        super.onDestroy()
    }

    private fun showOverlayAndMute(region: DetectedRegion) {
        overlayManager.showOrUpdate(region.bounds)
        audioMuteManager.mute()
        lastRegion = region
    }

    private fun hideOverlayAndUnmute() {
        overlayManager.hide()
        audioMuteManager.unmute()
        lastRegion = null
    }

    companion object {
        private const val HIDE_DEBOUNCE_MS = 300L
    }
}
