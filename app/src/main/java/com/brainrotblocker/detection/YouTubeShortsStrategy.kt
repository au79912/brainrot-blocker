package com.brainrotblocker.detection

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import com.brainrotblocker.util.boundsInScreen
import com.brainrotblocker.util.findAllByPredicate
import com.brainrotblocker.util.findFirstByClassName

class YouTubeShortsStrategy : DetectionStrategy {

    override val targetPackage = "com.google.android.youtube"

    private val videoContainerIds = listOf(
        "com.google.android.youtube:id/shorts_video_cell",
        "com.google.android.youtube:id/reel_player_page",
        "com.google.android.youtube:id/shorts_container",
        "com.google.android.youtube:id/player_view",
    )

    private val playerClassNames = listOf(
        "androidx.media3.ui.PlayerView",
        "com.google.android.exoplayer2.ui.StyledPlayerView",
        "com.google.android.exoplayer2.ui.PlayerView",
    )

    override fun detect(root: AccessibilityNodeInfo): Rect? {
        if (!isInShortsContext(root)) return null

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

    private fun isInShortsContext(root: AccessibilityNodeInfo): Boolean {
        // Check Shorts pivot item selected in bottom nav
        val pivotNodes = root.findAccessibilityNodeInfosByViewId(
            "com.google.android.youtube:id/shorts_pivot_item"
        )
        val pivotSelected = pivotNodes.any { it.isSelected || it.isChecked }
        pivotNodes.forEach { it.recycle() }
        if (pivotSelected) return true

        // Check "Shorts" text node selected
        val shortsNodes = root.findAccessibilityNodeInfosByText("Shorts")
        val textSelected = shortsNodes.any { it.isSelected || it.isChecked }
        shortsNodes.forEach { it.recycle() }
        if (textSelected) return true

        // Check for Shorts-specific container in tree
        val shortsContainerIds = listOf(
            "com.google.android.youtube:id/shorts_video_cell",
            "com.google.android.youtube:id/reel_player_page",
        )
        for (id in shortsContainerIds) {
            val nodes = root.findAccessibilityNodeInfosByViewId(id)
            val found = nodes.isNotEmpty()
            nodes.forEach { it.recycle() }
            if (found) return true
        }
        return false
    }

    private fun findVideoFrameHeuristic(root: AccessibilityNodeInfo): Rect? {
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
