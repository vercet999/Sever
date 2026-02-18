package com.thevercet.sever.domain.model

import android.graphics.drawable.Drawable

data class AppInfo(
    val name: String,
    val icon: Drawable?,
    val packageName: String,
    val category: String
)
