package app.ocnews.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

// Opens an article link in the browser. Non-web URLs are ignored and a device
// with no browser does not crash the app.
fun openExternal(context: Context, url: String?): Boolean {
    if (!isWebUrl(url)) return false
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url!!.trim()))
        .addCategory(Intent.CATEGORY_BROWSABLE)
    return try {
        context.startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    } catch (e: SecurityException) {
        false
    }
}
