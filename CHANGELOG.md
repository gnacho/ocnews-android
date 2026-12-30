# Changelog

All notable changes to ocnews-android are documented here.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/).

## [0.2.35] - 2026-12-30

### Added

- Setting to fetch the full article by default when an article opens, matching the web app. Feeds that already send the whole article are skipped and hide the per-article fetch action (#205).
- Log out action at the bottom of the navigation drawer, with confirmation (#199).

### Changed

- The article list keeps its scroll position while reading and brings the article the reader ended on into view; changing feed, folder, filter or search resets it to the top, and a fresh app open starts at the top (#203).
- The reader three-dot menu hugs its labels with the same padding on both sides and opens right below the icon (#207).
- The empty list shows a playful animated newspaper icon with a friendly title and a hint to pull down to refresh (#209).

## [0.2.34] - 2026-12-29

### Fixed

- Signing in to a server on the local network timed out on Android 17 because the app did not declare or request the local network permission (#200).

## [0.2.32] - 2026-12-26

### Fixed

- The title in the top bar is tappable again in the all articles view and switches between "All" and "Unread" with one tap. Since the filter moved to its own icon it took two.

## [0.2.31] - 2026-12-25

### Fixed

- Status bar and navigation bar icons were white on the light theme and barely visible. They now follow the app theme, including the in-app light/dark setting.
- The login error for a server name that only resolves to private addresses was shown in Spanish whatever the app language. The advice is now translated, and the technical detail and the connection report no longer mix in Spanish words.

## [0.2.30] - 2026-12-25

### Added

- The byline in the reader shows the favicon of the feed next to the name.

### Fixed

- The byline no longer ends in a hanging separator.

## [0.2.29] - 2026-12-22

### Added

- The article list filters by unread, read or all, from a menu on the filter icon instead of a switch that only knew two of those. "Read" is the one that was missing, and the archive it shows is the reason anybody opens a filter in the first place.
- The first sync now brings down read articles as well, up to 500 of the most recent ones, so "Read" has something to show on a fresh install instead of whatever happened to be reported since.

### Changed

- The "Show only unread articles" switch in the settings became a three-way choice, matching the menu in the toolbar. Whatever the switch was set to is carried over, so the list you were looking at stays the list you were looking at.

## [0.2.28] - 2026-12-19

### Fixed

- Switching the title to "Unread articles" hides the articles read in this session instead of keeping them, so the filter does something visible again.
- Closing an article takes it out of the list when the unread filter is on, rather than leaving it behind greyed out until the next refresh.

## [0.2.27] - 2026-12-19

### Added

- The app now finds out about its own new releases. It asks GitHub once a day, and when a newer version is out it shows what changed and offers to download and install it, without going through the browser. "Later" puts the notice away for this start, and "Skip this version" silences it until something newer arrives.
- The settings carry a "Check for updates" row that asks right away and says what it found, even for a version that was skipped.
- The downloaded APK is checked against the checksum GitHub publishes for it, and is kept until it is installed, so a download that finished before the app closed is not made again. Android still asks for your permission before any install, and still refuses a build signed with another key.

## [0.2.26] - 2026-12-18

### Changed

- The article text reads 20% smaller and the headline comes down 20% more, so it sits just above the body size.
- Articles are read in a WebView with the zoom of the system browser, like the Nextcloud News app. Tables, links, images and embeds render as the feed wrote them, and the hand written zoom is gone.
- The side menu rows are a little larger, and the menu opens with an OpenCloud band carrying the app mark.
- The title in the top bar reads as a control, because it toggles between unread and all articles.
- The relative time reads as a sentence: "hace 3 h" in Spanish and "3 h ago" in English.

### Fixed

- The article picture is no longer shown twice. The header picture is compared against the body by image identity, so it also matches when the body carries the same picture through the image proxy.
- A sideways drag changes article, also while the article is magnified. A pinch or a vertical drag never changes it: it zooms or moves inside the article.
- The pager neighbours no longer show through the article while it is magnified.
- The window no longer paints a light background when the system is in dark theme.

## [0.2.22] - 2026-12-05

### Fixed

- The pinch zoom and the horizontal pan were fighting for the same drag: a sideways gesture with a slight vertical arc could be taken by the scroll, so the article moved both ways and the pan felt weak. The axis is now decided once per gesture, like a scroll: more horizontal pans the magnified article, more vertical scrolls it.

## [0.2.20] - 2026-12-05

### Fixed

- The horizontal pan of a magnified article glides after the finger lifts, like the vertical scroll, and keeps the stretch dragged before the gesture was recognised. Sideways movement no longer feels shorter and stickier than the scroll.

## [0.2.18] - 2026-12-05

### Added

- The relative time now reads as a sentence: "hace 3 h" in Spanish and "3 h ago" in English, also for minutes and days.

### Fixed

- With the article magnified, one finger pans it horizontally, so the rest of the line is reachable. The navigation drawer swipe stays disabled while the article is zoomed or being pinched.

## [0.2.16] - 2026-12-05

### Fixed

- The zoom is anchored at the point of the pinch instead of the top of the article, so the line under the fingers stays in place. The room needed to reach both ends of the article while zoomed is added above and below, without moving the reader to another line when the pinch ends.

## [0.2.14] - 2026-12-04

### Fixed

- The pinch now magnifies the article continuously instead of resizing the text on every frame, which made the zoom move in steps. The magnified content can be panned horizontally, the end of the article is reachable while zoomed, and a double tap returns to normal size.

## [0.2.12] - 2026-12-04

### Added

- Pinch to zoom in the article reader, like the Nextcloud News app. Zoom goes from 0.8x to 2.5x, the text reflows instead of getting blurry, double tap returns to normal size, and a pinch no longer turns the page.

## [0.2.10] - 2026-11-16

### Changed

- Swiping a row to the read action toggles: an article that is already read gets marked unread, and the hint behind the row shows which way the swipe will go (filled check to mark read, empty circle to mark unread).

## [0.2.8] - 2026-11-14

### Changed

- New launcher icon: the lucide message-circle-text glyph in #E2BAFF, replacing the newspaper.

## [0.2.6] - 2026-11-11

### Fixed

- Sync against the Nextcloud News app failed because it sends null for the fields of a feed that has never been fetched (nextUpdateTime, faviconLink, link). The list stayed empty after signing in, which looked like a login problem.

## [0.2.4] - 2026-11-11

### Added

- The connection report warns when the server name only resolves to a private address, which means a local DNS entry that will not work outside the local network.
- A rejected sign in now points to the page where the server issues an app password, which is what an account password cannot replace when two factor is enabled.

## [0.2.2] - 2026-11-11

### Added

- "Test the connection" on the login screen: it reports DNS, TCP, TLS, status.php and the News API call with timings and errors, and the report can be copied.

## [0.2.0] - 2026-11-11

### Fixed

- Signing in can no longer stay on "Signing in..." forever: the request is bounded to 20 seconds and then an error explains whether the server could be reached at all (status.php) or only the API did not answer.

## [0.1.98] - 2026-11-11

### Changed

- The imported account fills the server and user fields, and a failed sign in shows the HTTP code with the server and user used, so the problem can be identified.

## [0.1.96] - 2026-11-11

### Added

- Sign in with the Nextcloud account already configured on the phone: a new button imports it through Nextcloud Single Sign-On, the same mechanism the official News and Notes apps use, so the server, the user and the app password come from the Nextcloud app.

### Notes

Requires the Nextcloud Files app installed and signed in. Core library desugaring is enabled because the library needs it.

## [0.1.94] - 2026-11-10

### Changed

- The login screen shows the app version at the bottom, so it can be checked without signing in.
- While the Nextcloud authorisation is starting, the screen says whether it is checking the server or waiting for the browser.

## [0.1.92] - 2026-11-10

### Added

- The Nextcloud authorisation page opens inside the app, so the sign in completes even on phones that block launching another app. The top bar still opens the same page in the system browser.

## [0.1.90] - 2026-11-10

### Added

- While the Nextcloud browser sign in is waiting, the screen offers "Open in the browser again" and "Copy link", so the login can be finished in any browser when the phone blocks launching it.
- The browser intent asks for a new task, which helps on systems that restrict background activity launches.

## [0.1.88] - 2026-11-10

### Changed

- New icon: flat #20434F background with the newspaper glyph in #E2BAFF, replacing the radial gradient and the white glyph. The legacy PNGs are regenerated too.

## [0.1.86] - 2026-11-10

### Added

- Before signing in, the app checks /status.php on the address and says plainly when there is no Nextcloud or OpenCloud there, instead of failing later with a 404 from the login flow.

## [0.1.84] - 2026-11-10

### Added

- When the Nextcloud browser sign in fails, the reason is shown under the message instead of a generic error.
- If no browser can be opened, the login link is copied to the clipboard and the app says so.

## [0.1.82] - 2026-11-10

### Added

- Nextcloud sign in through the browser (login flow v2): the app asks the server for a login URL, opens it in the browser, and receives the app password when you authorise it. No need to create and paste one by hand.

### Fixed

- The login screen had no themed surface, so with the dark theme the text was light over the window background and almost unreadable.

## [0.1.80] - 2026-11-10

### Changed

- The login screen asks which server it is talking to (Nextcloud or OpenCloud) and adapts the password label and the hint that explains where to create it.
- The server URL no longer needs the scheme: anything without http(s) is taken as https, and trailing slashes are dropped.
- Log out lives only in Settings now; it was removed from the top bar menu.

## [0.1.78] - 2026-11-10

### Added

- Settings has an Account section with the server, the user and Log out (with confirmation).
- When the server does not return the full text, the app says so instead of doing nothing; Nextcloud's News app has no per-item full text endpoint.

## [0.1.76] - 2026-11-10

### Fixed

- The first article opened in a reader session showed as unread even though it was being marked read: its row was read from the database before the pending write landed and overwrote the state. The loaded row now respects what the session already decided.

## [0.1.74] - 2026-11-10

### Added

- Videos play inline in the reader with Media3 ExoPlayer: tap the card and it plays with the usual controls, without leaving the app.
- If the device cannot decode the video, the card says so and tapping opens it outside.

## [0.1.72] - 2026-11-10

### Added

- Videos inside articles are shown as a card with a play button, and tapping it opens the video outside the app. Feed HTML rarely includes the video, but the server-side full text keeps the <video> tag, so it appears for feeds with "fetch full article" on.

## [0.1.70] - 2026-11-10

### Changed

- The side drawer is now half the screen wide on a phone, narrower on wide screens and never wider than 320 dp, instead of a fixed 80% on every device.

## [0.1.68] - 2026-11-09

### Changed

- Leaving an article slides the reader out to the right, both with the back arrow and with the system back gesture, instead of swapping the screen at once. The list stays underneath, so it is already in place when the reader has gone.

## [0.1.66] - 2026-11-09

### Changed

- Every feed in the drawer shows a settings button, so the per-feed settings are one tap away instead of hidden behind a long press.

## [0.1.64] - 2026-11-09

### Added

- Per-feed settings dialog: choose the folder and turn on "fetch full article" for that feed. Open it by long-pressing the feed in the drawer or from the reader menu ("Feed settings").
- Feeds with that option on get the server-side full text automatically when an article opens, and it is stored for offline reading.

### Notes

- The folder change goes to the server (POST /feeds/{id}/move).
- The News API has no per-feed full-text flag, so it is kept locally and applied on open.

## [0.1.62] - 2026-11-09

### Changed

- Articles read while browsing stay in the list until the next refresh, even with the unread filter on, so going back from the reader does not make them vanish.
- Read articles are shown without bold and with a translucent tone.
- Swiping a row now shows the action it will run: a green check for read, an amber star for favourite. The action only runs when the swipe passes the threshold; a shorter one springs back.

## [0.1.60] - 2026-11-09

### Added

- Pull down on the article list to refresh the feeds, with the Material spinner. The indicator stays for at least 0.9 s so a pull always gives feedback, even when the server has nothing new.
- Pull to refresh also works when the list is empty.

## [0.1.58] - 2026-11-09

### Fixed

- Related-article cards glued to the next paragraph (thumbnail, "En Xataka" label and another title, all as links) are now removed. They appear in the middle of articles, so the previous per-block rules could not catch them.
- A warning: single links inside prose and inline images wrapped in a link are kept.

## [0.1.56] - 2026-11-09

### Changed

- New app icon background: the OpenCloud radial gradient (lilac centre to dark teal edge) replaces the flat lilac. It applies to the adaptive icon and to the legacy PNGs, and the gradient radius is tuned so the dark rim stays inside the launcher mask.

## [0.1.54] - 2026-11-09

### Changed

- The related-content filter also uses link density, the rule modern extractors rely on: a short block in the last part of the article that is mostly a link is dropped, whatever wording the site uses. It removes cross references ("En <site> | <title>"), image credits ("Imágenes | <author>"), sources ("Vía | <site>") and attribution lines, in any language. The heading list stays as a complement.

## [0.1.52] - 2026-11-09

### Changed

- The related-content filter covers more publishers: more Spanish and English headings ("Artículos relacionados", "Noticias relacionadas", "Te recomendamos", "Lee también", "More from", "You might also like", "Related stories"...) plus French and German variants. The "En <site> | <title>" rule already worked for any site, not only the feeds tested.

## [0.1.50] - 2026-11-09

### Changed

- Opening an article marks it read, and the reader keeps its own copy of the list, so marking an article read or unread no longer switches to another article or closes the reader.
- An article the user marks unread stays unread while swiping through the reader; opening it again from the list marks it read again.

### Fixed

- Cross-reference lines such as "En Xataka | <another article>" are now dropped by the related-content filter.

## [0.1.48] - 2026-11-09

### Added

- Setting to hide the "you may also like" blocks that many sites append to the article: when the reader finds a heading like "También te puede interesar", "Related articles" or "You may also like", it drops it and everything after it. On by default, and it can be turned off in Settings.

## [0.1.46] - 2026-11-09

### Changed

- Smaller reader title and tighter line spacing.

### Fixed

- Images that belong inside the article are rendered again, in the order the article places them, instead of being dropped.
- No more blank gaps between paragraphs: empty paragraphs and the newlines the HTML parser adds are trimmed.

## [0.1.44] - 2026-11-09

### Added

- Cache images offline policy: never, over Wi-Fi only, over Wi-Fi and mobile, or ask when not on Wi-Fi. It decides whether the download images action runs.
- Max cache size setting, which sizes the image disk cache (250 MB to 10 GB).

### Fixed

- Clear cache now really clears the image disk cache and the downloaded article text.
- Back in Settings returns to the list instead of closing the app.
- The max cache size row no longer crashes the settings screen.

## [0.1.42] - 2026-11-09

### Added

- Black background option for the dark theme, for OLED screens.
- Volume buttons change article while the reader is open: volume down goes to the next article, volume up to the previous one. The key is consumed, so the system volume does not change.

## [0.1.40] - 2026-11-09

### Added

- Download articles offline: fetches the full text of every unread article from the server and stores it locally, so articles can be read without a connection.
- Download images: prefetches the hero image of every unread article into the disk cache.
- Both actions live in the top bar menu, show progress while running and summarise what was downloaded when they finish.

### Notes

- The full text is kept when a later sync replaces the item.
- Room schema v3 adds the fullBody column, migrated in place.

## [0.1.38] - 2026-11-09

### Fixed

- Every way of closing a menu now plays the same collapse animation and leaves the screen behind untouched: a tap outside, the system back gesture, and a tap on the menu card outside its entries.
- Back no longer reaches the screen behind while a menu is open, so it cannot close the reader or navigate away.

## [0.1.36] - 2026-11-09

### Fixed

- Tapping outside an open menu no longer activates anything underneath it: taps outside only close the menu. This affected the top bar menu, the reader menu and the choice rows in Settings.
- Menus now collapse with a fade and scale animation instead of disappearing.

## [0.1.34] - 2026-11-09

### Changed

- The reader header shows the feed favicon before the author and keeps the publication time on the same line, aligned to the right.

## [0.1.32] - 2026-11-09

### Changed

- The list, the unread view and the starred view read a lightweight projection without the article HTML, and the thumbnail is precomputed at sync time, so marking an article read or starred no longer reloads every article body.
- Body search now runs in SQLite and returns only matching ids.
- The reader loads the full article on demand, one page at a time.

### Fixed

- Opening a long article no longer freezes the reader: the HTML is parsed off the main thread and paragraphs are laid out lazily.

### Upgrade notes

- Room schema v2 adds a `thumbnailUrl` column. Existing rows are migrated in place and their thumbnails are backfilled in the background on first launch.

## [0.1.30] - 2026-11-08

### Changed

- The reader now renders articles natively with Compose instead of a WebView. The body keeps bold, italic and links, and the first image is shown as a hero.

### Fixed

- Swipe between articles is smooth and responds to fling: swipe left goes to the next article, swipe right to the previous one, even with a short flick.
- Vertical scrolling never switches article and no longer fights the horizontal gesture.
- Removed the flicker caused by recreating the WebView on every page.
- The reader top bar, title, meta and body follow the theme, including dark mode.

## [0.1.28] - 2026-11-08

### Fixed

- A quick flick now advances to the next or previous article using the fling velocity, instead of requiring a long drag; a slow short drag still snaps to the nearest page.

## [0.1.26] - 2026-11-08

### Fixed

- Reader swipe is now axis-locked: it follows the finger live but only on clearly horizontal drags, so scrolling vertically never switches article.
- The reader top bar darkens with the theme (surface background plus theme text/icon colors).
- Reduced WebView flicker with a hardware layer.

## [0.1.24] - 2026-11-08

### Fixed

- Smooth swipe between articles: the reader uses the native pager again (the article follows the finger and snaps) instead of a jump-on-release detector that felt stuck; vertical drags still scroll the article.

## [0.1.22] - 2026-11-08

### Changed

- The reader now respects the dark theme (dark background and text in the WebView).
- The top-bar title is the All / Unread articles toggle; the duplicated toggle button is gone.
- Drawer is more compact (smaller fonts, less vertical space); About moved to Settings.
- Settings General now has New feed, New folder and Import OPML.

## [0.1.20] - 2026-11-08

### Changed

- Top bar: add-feed, refresh and logout moved into a three-dot profile menu; the extra +, sync glyph and avatar are gone.
- Drawer: 80% width, smaller fonts; Import OPML and Log out moved out.
- List: smaller title font, square 80dp thumbnails, configurable swipe actions, optional titles-only list.
- Import OPML moved to Settings.

### Added

- Settings screen mirroring Nextcloud News: General (sync on start, only unread, swipe right/left action, sort, search in), Display (theme, feed list, text size), Data & sync (sync interval, clear cache), About (license, report, contribute, version).
- Mark all as read.
- Log out now asks for confirmation.

## [0.1.18] - 2026-11-08

### Changed

- Reader: the hero image now sits below the title/author/time.
- Home list: each article shows a thumbnail on the right (same height as the row), and swipe left marks it read while swipe right stars it.
- The star and read buttons change clearly: starred shows a gold filled star, read shows a filled check versus an empty circle when unread.

### Fixed

- The reader no longer switches articles when you scroll down (the pager now only reacts to deliberate horizontal swipes).

## [0.1.16] - 2026-11-08

### Added

- Fetch full content in the reader: the overflow menu extracts the full article text via the backend (readability) even when the RSS feed only carries a summary.

### Changed

- The reader is now a single scroll: hero image, title, author/time and body scroll together, giving the article the full screen height.
- The floating share button is replaced by "Open in browser" (share stays in the top bar).

### Fixed

- Reader top bar was drawn under the status bar, so the overflow menu was unreachable.
- Out-of-memory crash when swiping between articles: each page's WebView is now destroyed on release (they were leaking native memory).

## [0.1.14] - 2026-11-08

### Added

- Search: filter the article list by title or author from the top bar.
- Swipe between articles in the reader (left/right to move to the next/previous one).

### Fixed

- Out-of-memory crash on large feeds: unread and starred counts now use `SELECT COUNT(*)` instead of loading full items (with their HTML bodies).
- No more crash when a sync fails (e.g. a transient HTTP 502); the app logs it and keeps the cached list.

## [0.1.12] - 2026-11-08

### Added

- Redesigned drawer: leading icons and trailing counts (unread per feed/folder, total unread, starred), clickable folders, bottom actions (Import OPML, Settings, About, Log out) and a user avatar in the top bar.
- Redesigned reader: single top bar with the source feed name, share and overflow, a hero image at the top, and a floating action bar (star, read, share).
- System back in the reader returns to the article list.

### Fixed

- Article images now load: the ocnews `/img?u=` proxy returns 403, so the original CDN image URL is unpacked from the `u` parameter (and the body's image srcs are rewritten) for both the hero image and inline images.

## [0.1.10] - 2026-11-08

### Added

- Spanish (es) localization for all UI strings, error messages and relative time (#10).

### Fixed

- The navigation drawer now has a proper surface background instead of rendering transparent over the article list (#8).
- Feed favicons now load: server-relative favicon URLs are resolved against the server (#9).

## [0.1.8] - 2026-11-08

### Fixed

- Login fields (server URL, username, app token) no longer autocorrect or auto-capitalize, so typing an app token (a space-separated passphrase) or the case-sensitive username no longer causes a spurious "Invalid username or app token".

## [0.1.6] - 2026-11-08

### Fixed

- Incremental sync now refreshes folders and feeds, so changes made from another client reach the app (#1).
- `renameFolder` now updates the local folder state (#2).

### Security

- The app token is encrypted at rest with AES-256-GCM in the Android Keystore instead of plaintext DataStore, with a one-time migration of the legacy plaintext token (#3).

## [0.1.4] - 2026-11-08

### Added

- App launcher icon (Lucide "newspaper" on OpenCloud `#E2BAFF` background): adaptive icon + legacy PNGs.

## [0.1.2] - 2026-11-08

First functional release of the native Android client for ocnews.

### Added

- Login with server URL + username + OpenCloud app token (Basic auth).
- Full News API v1.3 sync: initial (folders/feeds/unread/starred), incremental
  (`/items/updated` watermark) and optimistic state push (read/unread/star/unstar
  with batching).
- Feed drawer with folders, feeds and favicons (Coil).
- Article list with relative time and thumbnails; only-unread toggle.
- Article reader (WebView) with star/read actions and "open original".
- Add feed with discover fallback (422 -> multi-select).
- OPML import (local parse -> create folders/feeds).
- Settings: theme (system/light/dark) and sync interval (WorkManager).
- Offline-first local storage (Room) and periodic background sync.
- 46 unit tests covering the sync engine, repository, parsers and ViewModels.
