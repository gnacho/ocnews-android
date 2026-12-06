package app.ocnews.util

import app.ocnews.BuildConfig

// Diagnostics for development builds only. Release builds used to print login
// URLs, server addresses and user ids to logcat through println.
inline fun debugLog(message: () -> String) {
    if (BuildConfig.DEBUG) println("OCNEWS ${message()}")
}
