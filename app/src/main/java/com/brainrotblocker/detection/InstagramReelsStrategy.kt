package com.brainrotblocker.detection

import android.graphics.Rect
import android.util.DisplayMetrics
import android.view.accessibility.AccessibilityNodeInfo
import com.brainrotblocker.util.boundsInScreen
import com.brainrotblocker.util.findAllByPredicate
import com.brainrotblocker.util.findFirstByClassName

class InstagramReelsStrategy : DetectionStrategy {

    override val targetPackage = "com.instagram.android"

    private val videoContainerIds = listOf(
        "com.instagram.android:id/clips_viewer_video_container",
        "com.instagram.android:id/reel_viewer_video_container",
        "com.instagram.android:id/video_player_container",
        "com.instagram.android:id/clips_video_container",
    )

    private val playerClassNames = listOf(
        "androidx.media3.ui.PlayerView",
        "com.google.android.exoplayer2.ui.StyledPlayerView",
        "com.google.android.exoplayer2.ui.PlayerView",
    )

    override fun detect(root: AccessibilityNodeInfo): Rect? {
        if (!isInReelsContext(root)) return null

        // Primary: known resource IDs
        for (id in videoContainerIds) {
            val nodes = root.findAccessibilityNodeInfosByViewId(id)
            if (nodes.isNotEmpty()) {
                val bounds = nodes[0].boundsInScreen()
                nodes.forEach { it.recycle() }
                if (bounds.height() > MIN_VIDEO_HEIGHT_PX) return bounds
            }
        }

        // Secondary: player view class name
        val playerNode = root.findFirstByClassName(playerClassNames)
        if (playerNode != null) {
            val bounds = playerNode.boundsInScreen()
            playerNode.recycle()
            if (bounds.height() > MIN_VIDEO_HEIGHT_PX) return bounds
        }

        // Tertiary: geometric heuristic
        return findVideoFrameHeuristic(root)
    }

    private fun isInReelsContext(root: AccessibilityNodeInfo): Boolean {
        // Check for Reels tab being selected
        val reelsNodes = root.findAccessibilityNodeInfosByText("Reels")
        val inReels = reelsNodes.any { it.isSelected || it.isChecked }
        reelsNodes.forEach { it.recycle() }
        if (inReels) return true

        // Check for clips-specific IDs in the tree (present when viewing Reels)
        val clipIds = listOf(
            "com.instagram.android:id/clips_tab",
            "com.instagram.android:id/clips_viewer_pager",
        )
        for (id in clipIds) {
            val nodes = root.findAccessibilityNodeInfosByViewId(id)
            val found = nodes.isNotEmpty()
            nodes.forEach { it.recycle() }
            if (found) return true
        }
        return false
    }

    private fun findVideoFrameHeuristic(root: AccessibilityNodeInfo): Rect? {
        val metrics = DisplayMetrics.DENSITY_DEFAULT
        val screenHeight = root.boundsInScreen().height().takeIf { it > 0 }
            ?: return null

        val frameClasses = listOf("android.widget.FrameLayout", "android.view.View")
        val candidates = root.findAllByPredicate { node ->
            val b = node.boundsInScreen()
            node.className?.toString() in frameClasses &&
                b.height() >= screenHeight * 0.5f &&
                b.height() < screenHeight * 0.97f
        }

        val result = candidates.maxByOrNull { it.boundsInScreen().height() }
            ?.boundsInScreen()
        candidates.forEach { it.recycle() }
        return result
    }

    companion object {
        private const val MIN_VIDEO_HEIGHT_PX = 200
    }
}
