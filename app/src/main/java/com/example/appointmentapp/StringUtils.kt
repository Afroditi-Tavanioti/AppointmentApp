package com.example.appointmentapp

import android.content.Context

fun Context.getLocalizedString(key: String): String {
    val resId = resources.getIdentifier(key, "string", packageName)
    return if (resId != 0) getString(resId) else key
}

