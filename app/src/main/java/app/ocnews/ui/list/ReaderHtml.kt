package app.ocnews.ui.list

import app.ocnews.util.stripCardLinkRuns

// Base size of the article text. The headline (1.35em), the byline and the code
// blocks are relative to it, so this is the single knob for the reader scale.
// The text size setting in Settings multiplies it through the font scale.
const val READER_BASE_FONT_PX = 14.4f

private const val LIGHT_BACKGROUND = "#FFFFFF"
private const val LIGHT_TEXT = "#1B1B1B"
private const val LIGHT_MUTED = "#5F6368"
private const val LIGHT_LINK = "#6B4FBB"
private const val DARK_BACKGROUND = "#000000"
private const val DARK_TEXT = "#E6E1E5"
private const val DARK_MUTED = "#A8A2AB"
private const val DARK_LINK = "#D0BCFF"

/**
 * Whether the header picture has to be drawn. Most feeds start the body with
 * the same picture, and drawing it twice is what the reader showed as a
 * duplicated image. A [heroUrl] that already appears in the body is skipped.
 */
fun shouldShowHero(heroUrl: String?, body: String): Boolean {
    val hero = heroUrl?.trim().orEmpty()
    if (hero.isEmpty()) return false
    if (body.contains(hero)) return false
    // The body may carry the same picture through the image proxy, encoded or
    // wrapped in another URL, so the original path is compared as well.
    val heroKey = imageKey(hero)
    if (heroKey.isEmpty()) return true
    return imageKeys(body).none { it == heroKey }
}

/** Identity of a picture: its path without the query, undecoded where possible. */
internal fun imageKey(url: String): String {
    val clean = url.substringBefore("?").substringAfter("://")
    return clean.trim().trimEnd('/')
}

/** Keys of every picture in an HTML body, including proxy-wrapped ones. */
internal fun imageKeys(html: String): Set<String> {
    val srcRe = Regex("""<img[^>]+src\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE)
    val out = mutableSetOf<String>()
    for (m in srcRe.findAll(html)) {
        var src = m.groupValues[1].replace("&amp;", "&")
        val proxied = Regex("""[?&]u=([^&]+)""").find(src)?.groupValues?.getOrNull(1)
        if (proxied != null && src.contains("/img?")) {
            src = runCatching { java.net.URLDecoder.decode(proxied, "UTF-8") }.getOrDefault(proxied)
        }
        val key = imageKey(src)
        if (key.isNotEmpty()) out.add(key)
    }
    return out
}

private fun String.escapeHtml(): String = buildString(length) {
    for (c in this@escapeHtml) {
        when (c) {
            '&' -> append("&amp;")
            '<' -> append("&lt;")
            '>' -> append("&gt;")
            '"' -> append("&quot;")
            '\'' -> append("&#39;")
            else -> append(c)
        }
    }
}

/**
 * Full document for the article WebView. The body is already sanitized by the
 * backend, so JavaScript is not needed to show it. Zoom is native: the viewport
 * must not forbid scaling.
 */
fun readerHtml(
    title: String,
    author: String,
    meta: String,
    heroUrl: String?,
    body: String,
    isDark: Boolean,
    fontPx: Float,
    hideRelated: Boolean,
    faviconUrl: String? = null,
): String {
    val source = if (hideRelated) stripCardLinkRuns(body) else body
    val hero = heroUrl?.trim().orEmpty()
    val background = if (isDark) DARK_BACKGROUND else LIGHT_BACKGROUND
    val text = if (isDark) DARK_TEXT else LIGHT_TEXT
    val muted = if (isDark) DARK_MUTED else LIGHT_MUTED
    val link = if (isDark) DARK_LINK else LIGHT_LINK
    // Plenty of feeds never set an author, so the byline is assembled from the
    // parts that are actually there: joining blindly left a separator with
    // nothing in front of it. The favicon is only emitted when the feed has
    // one, because the WebView runs without JavaScript and cannot hide an
    // image that fails to load.
    val icon = faviconUrl?.trim().orEmpty()
    val badge = if (icon.isEmpty()) "" else """<img class="favicon" src="${icon.escapeHtml()}" alt="">"""
    val byline = badge + listOf(author, meta)
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .joinToString(" · ") { it.escapeHtml() }
    return """
        <!doctype html>
        <html>
        <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <style>
          * { box-sizing: border-box; }
          html, body { margin: 0; padding: 0; background: $background; }
          body {
            color: $text;
            font-family: -apple-system, Roboto, "Noto Sans", sans-serif;
            font-size: ${fontPx}px;
            line-height: 1.55;
            padding: 12px 16px 96px 16px;
            word-wrap: break-word;
            overflow-wrap: anywhere;
          }
          h1 { font-size: 1.08em; line-height: 1.25; margin: 4px 0 6px 0; }
          .meta { color: $muted; font-size: 0.8em; margin-bottom: 14px; }
          /* The favicon sits on the byline, as it does on the list rows. The
             box is sized here rather than with width/height attributes, so the
             placeholder rule below does not paint a grey square behind it. */
          .meta .favicon {
            width: 1.15em;
            height: 1.15em;
            border-radius: 2px;
            vertical-align: -0.2em;
            margin-right: 0.4em;
            background: none;
          }
          .hero { width: 100%; height: 200px; object-fit: cover; border-radius: 8px; margin-bottom: 14px; }
          img { max-width: 100%; height: auto; border-radius: 8px; }
          /* Reserve the space before the picture arrives, so the page does not
             jump and redraw while images load over a slow feed. */
          img[width][height], img.hero { min-height: 1px; background: rgba(128,128,128,0.08); }
          a { color: $link; }
          p { margin: 0 0 12px 0; }
          pre, code { font-family: monospace; font-size: 0.9em; }
          pre { white-space: pre-wrap; }
          blockquote { margin: 0 0 12px 0; padding-left: 12px; border-left: 3px solid $muted; color: $muted; }
          table { width: 100%; border-collapse: collapse; }
          td, th { border: 1px solid $muted; padding: 4px; }
          iframe, video { max-width: 100%; }
        </style>
        </head>
        <body>
          <h1>${title.escapeHtml()}</h1>
          <div class="meta">$byline</div>
          ${if (shouldShowHero(heroUrl, source)) """<img class="hero" src="${hero.escapeHtml()}">""" else ""}
          $source
        </body>
        </html>
    """.trimIndent()
}
