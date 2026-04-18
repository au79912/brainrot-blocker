package com.brainrotblocker.overlay

import android.content.Context
import android.graphics.PixelFormat
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import com.brainrotblocker.R

class OverlayManager(private val context: Context) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val handler = Handler(Looper.getMainLooper())

    private var overlayView: View? = null
    private var pendingBounds: Rect? = null

    private val updateRunnable = Runnable {
        pendingBounds?.let { applyBounds(it) }
        pendingBounds = null
    }

    fun showOrUpdate(bounds: Rect) {
        // Debounce position updates to max ~10/sec
        pendingBounds = bounds
        handler.removeCallbacks(updateRunnable)
        handler.postDelayed(updateRunnable, 100)
    }

    private fun applyBounds(bounds: Rect) {
        if (!Settings.canDrawOverlays(context)) return

        val params = buildLayoutParams(bounds)

        handler.post {
            if (overlayView == null) {
                val view = LayoutInflater.from(context).inflate(R.layout.overlay_blocker, null)
                overlayView = view
                try {
                    windowManager.addView(view, params)
                } catch (e: Exception) {
                    overlayView = null
                }
            } else {
                try {
                    windowManager.updateViewLayout(overlayView, params)
                } catch (e: IllegalArgumentException) {
                    // View was removed externally; recreate
                    overlayView = null
                    applyBounds(bounds)
                }
            }
        }
    }

    fun hide() {
        handler.removeCallbacks(updateRunnable)
        pendingBounds = null
        handler.post {
            overlayView?.let { view ->
                try {
                    windowManager.removeView(view)
                } catch (e: IllegalArgumentException) {
                    // Already removed
                }
                overlayView = null
            }
        }
    }

    fun isShowing(): Boolean = overlayView != null

    private fun buildLayoutParams(bounds: Rect): WindowManager.LayoutParams =
        WindowManager.LayoutParams(
            bounds.width(),
            bounds.height(),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = bounds.left
            y = bounds.top
        }
}
