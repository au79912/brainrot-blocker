package com.brainrotblocker.util

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo

fun AccessibilityNodeInfo.findFirstByClassName(classNames: List<String>): AccessibilityNodeInfo? {
    if (className?.toString() in classNames) return AccessibilityNodeInfo.obtain(this)
    for (i in 0 until childCount) {
        val child = getChild(i) ?: continue
        val result = child.findFirstByClassName(classNames)
        child.recycle()
        if (result != null) return result
    }
    return null
}

fun AccessibilityNodeInfo.findAllByPredicate(
    predicate: (AccessibilityNodeInfo) -> Boolean
): List<AccessibilityNodeInfo> {
    val results = mutableListOf<AccessibilityNodeInfo>()
    if (predicate(this)) results.add(AccessibilityNodeInfo.obtain(this))
    for (i in 0 until childCount) {
        val child = getChild(i) ?: continue
        results.addAll(child.findAllByPredicate(predicate))
        child.recycle()
    }
    return results
}

fun AccessibilityNodeInfo.boundsInScreen(): Rect {
    val rect = Rect()
    getBoundsInScreen(rect)
    return rect
}

fun AccessibilityNodeInfo.recycleAll(others: List<AccessibilityNodeInfo>) {
    others.forEach { it.recycle() }
}
