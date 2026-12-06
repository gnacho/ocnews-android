package app.ocnews.ui.list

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
    ) = readerHtml(
        title = title,
        author = author,
        meta = "3 h ago",
        heroUrl = heroUrl,
        body = body,
        isDark = isDark,
        fontPx = 18f,
        hideRelated = hideRelated,
    )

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
}
