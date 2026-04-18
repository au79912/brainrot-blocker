package com.brainrotblocker.model

import android.graphics.Rect

data class DetectedRegion(
    val bounds: Rect,
    val sourcePackage: String
)
