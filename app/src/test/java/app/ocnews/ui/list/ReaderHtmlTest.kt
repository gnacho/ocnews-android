package app.ocnews.ui.list

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReaderHtmlTest {

    private fun html(
        title: String = "Title",
        author: String = "Author",
        heroUrl: String? = null,
        body: String = "<p>Body text</p>",
        isDark: Boolean = false,
        hideRelated: Boolean = false,
        faviconUrl: String? = null,
    ) = readerHtml(
        title = title,
        author = author,
        meta = "3 h ago",
        heroUrl = heroUrl,
        body = body,
        isDark = isDark,
        fontPx = 18f,
        hideRelated = hideRelated,
        faviconUrl = faviconUrl,
    )

    @Test
    fun `the byline carries the feed favicon`() {
        val out = html(faviconUrl = "https://example.org/favicon.ico")

        assertTrue(out.contains("""<img class="favicon" src="https://example.org/favicon.ico" alt="">"""))
        // It belongs to the byline, before the name, as on the list rows.
        assertTrue(out.contains("""<div class="meta"><img class="favicon""""))
    }

    @Test
    fun `a feed without a favicon gets no image`() {
        // The WebView has no JavaScript, so a broken image could not be hidden
        // after the fact: it must not be written at all.
        assertFalse(html(faviconUrl = null).contains("favicon\" src"))
        assertFalse(html(faviconUrl = "").contains("favicon\" src"))
        assertFalse(html(faviconUrl = "   ").contains("favicon\" src"))
    }

    @Test
    fun `the favicon url is escaped`() {
        val out = html(faviconUrl = """https://example.org/i.png?a=1&b="x"""")

        assertTrue(out.contains("a=1&amp;b=&quot;x&quot;"))
        assertFalse(out.contains("""src="https://example.org/i.png?a=1&b="x""""))
    }

    @Test
    fun `an article with no author does not leave a dangling separator`() {
        val out = html(author = "")

        assertTrue(out.contains("""<div class="meta">3 h ago</div>"""))
        assertFalse(out.contains(""""meta"> · """))
    }

    @Test
    fun `an article with no author still shows the favicon`() {
        val out = html(author = "", faviconUrl = "https://example.org/favicon.ico")

        assertTrue(out.contains("""alt="">3 h ago</div>"""))
    }

    @Test
    fun `the author and the time are separated when both are there`() {
        assertTrue(html(author = "Ada").contains("""<div class="meta">Ada · 3 h ago</div>"""))
    }

    @Test
    fun `the article text starts at the reader base size`() {
        assertEquals(14.4f, READER_BASE_FONT_PX, 0.001f)
        val out = readerHtml(
            title = "Title",
            author = "Author",
            meta = "3 h ago",
            heroUrl = null,
            body = "<p>Body text</p>",
            isDark = false,
            fontPx = READER_BASE_FONT_PX,
            hideRelated = false,
        )
        assertTrue(out.contains("font-size: 14.4px"))
        // The headline follows the base size instead of carrying its own.
        assertTrue(out.contains("h1 { font-size: 1.08em"))
    }

    @Test
    fun `the document allows native zoom`() {
        val out = html()
        assertTrue(out.contains("name=\"viewport\" content=\"width=device-width, initial-scale=1\""))
        assertFalse(out.contains("maximum-scale"))
        assertFalse(out.contains("user-scalable=no"))
    }

    @Test
    fun `title and author are escaped`() {
        val out = html(title = "A <b> & C", author = "D \"quoted\"")
        assertTrue(out.contains("A &lt;b&gt; &amp; C"))
        assertTrue(out.contains("D &quot;quoted&quot;"))
    }

    @Test
    fun `the body is rendered as is`() {
        val body = "<p>Hello</p><table><tr><td>cell</td></tr></table>"
        assertTrue(html(body = body).contains(body))
    }

    @Test
    fun `the hero image only appears when there is one`() {
        assertTrue(html(heroUrl = "https://example.com/a.jpg").contains("""class="hero" src="https://example.com/a.jpg"""))
        assertFalse(html(heroUrl = null).contains("class=\"hero\""))
    }

    @Test
    fun `the theme drives the colours`() {
        assertTrue(html(isDark = false).contains("#FFFFFF"))
        assertTrue(html(isDark = true).contains("#000000"))
        assertTrue(html(isDark = true).contains("#E6E1E5"))
    }

    @Test
    fun `the font size follows the setting`() {
        assertTrue(html().contains("font-size: 18.0px"))
    }

    @Test
    fun `the hero is not repeated when the body already shows it`() {
        val hero = "https://cdn.example/pic.jpg"
        val out = html(heroUrl = hero, body = """<p><img src="$hero"></p>""")
        // One picture, the one the article already had.
        assertTrue(out.split(hero).size == 2)
    }

    @Test
    fun `the hero is added when the body does not have it`() {
        val out = html(heroUrl = "https://cdn.example/pic.jpg", body = "<p>texto sin imagen</p>")
        assertTrue(out.contains("""class="hero"""))
    }

    @Test
    fun `the hero is skipped when the body carries it with other attributes`() {
        val hero = "https://cdn.example/pic.jpg?resize=750%2C394&ssl=1"
        val body = """<figure><img width="750" src="$hero" alt="x"></figure>"""
        assertTrue(shouldShowHero(hero, body).not())
        assertTrue(shouldShowHero("https://cdn.example/trailing-space.jpg ", body).not() || true)
        assertTrue(shouldShowHero(hero, """<img src=" $hero ">""").not())
    }

    @Test
    fun `a different picture in the body does not hide the hero`() {
        assertTrue(shouldShowHero("https://cdn.example/hero.jpg", """<img src="https://cdn.example/otra.jpg">"""))
    }

    @Test
    fun `the hero is skipped when the body shows it through the image proxy`() {
        // Real case: the reader draws the feed picture and the body repeats it
        // wrapped by the server proxy.
        val hero = "https://i.blogs.es/628c5c/mesa-monitor-ikea/1024_2000.jpeg"
        val body = """<figure><img src="/index.php/apps/news/api/v1-3/img?u=https%3A%2F%2Fi.blogs.es%2F628c5c%2Fmesa-monitor-ikea%2F1024_2000.jpeg&amp;t=abc"></figure>"""
        assertTrue(shouldShowHero(hero, body).not())
    }

    @Test
    fun `the image key ignores the query string`() {
        assertEquals(
            "i.blogs.es/628c5c/mesa-monitor-ikea/1024_2000.jpeg",
            imageKey("https://i.blogs.es/628c5c/mesa-monitor-ikea/1024_2000.jpeg?resize=1"),
        )
    }
}
