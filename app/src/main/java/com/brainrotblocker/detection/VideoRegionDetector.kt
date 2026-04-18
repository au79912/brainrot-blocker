package com.brainrotblocker.detection

import android.view.accessibility.AccessibilityNodeInfo
import com.brainrotblocker.model.DetectedRegion

class VideoRegionDetector(private val strategies: List<DetectionStrategy>) {

    fun detect(root: AccessibilityNodeInfo, pkg: String): DetectedRegion? {
        val strategy = strategies.firstOrNull { it.targetPackage == pkg } ?: return null
        val bounds = strategy.detect(root) ?: return null
        return DetectedRegion(bounds, pkg)
    }
}
