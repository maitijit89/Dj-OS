package com.jmos.launcher

import android.content.Intent
import android.graphics.drawable.Drawable

data class AppInfo(
    var label: CharSequence = "",
    var packageName: String = "",
    var icon: Drawable? = null,
    var intent: Intent? = null,
    var isFavorite: Boolean = false,
    var launchCount: Int = 0
)
