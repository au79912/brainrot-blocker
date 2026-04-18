package com.brainrotblocker.detection

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo

interface DetectionStrategy {
    val targetPackage: String
    fun detect(root: AccessibilityNodeInfo): Rect?
}
