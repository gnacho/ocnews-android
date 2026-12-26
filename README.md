# ocnews-android

<p align="center">
  <a href="README.md">English</a> |
  <a href="README.es.md">Español</a>
</p>

![release](https://img.shields.io/github/v/release/gnacho/ocnews-android)

Native Android client for [ocnews](https://github.com/gnacho/ocnews), the RSS reader for OpenCloud.

Kotlin + Jetpack Compose + MVVM. It talks to the [Nextcloud News REST API v1.3](https://nextcloud.github.io/news/development/api/api-v1-3/) that ocnews implements, so it works against ocnews and any Nextcloud News server.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/screenshot-list-en-dark.png">
    <source media="(prefers-color-scheme: light)" srcset="assets/screenshot-list-en-light.png">
    <img alt="Article list with thumbnails, grouped by day" src="assets/screenshot-list-en-light.png" width="240">
  </picture>
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/screenshot-drawer-en-dark.png">
    <source media="(prefers-color-scheme: light)" srcset="assets/screenshot-drawer-en-light.png">
    <img alt="Drawer with folders, feeds and unread counts" src="assets/screenshot-drawer-en-light.png" width="240">
  </picture>
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/screenshot-reader-en-dark.png">
    <source media="(prefers-color-scheme: light)" srcset="assets/screenshot-reader-en-light.png">
    <img alt="Article open in the reader" src="assets/screenshot-reader-en-light.png" width="240">
  </picture>
</p>

<p align="center"><sub>Taken on an emulator against a mock server with made-up data. They follow your light or dark theme.</sub></p>

## Install

Android 10 or later.

- **F-Droid client** (F-Droid, Droid-ify, Neo Store...): add the repository of
  the cloudless.club apps, `https://fdroid.cloudless.club/repo`, with the
  fingerprint `A48781F4D34B36BD22F64093BEFD5AA184047E42388758EFD7167FD224176F4A`,
  or open [this link](fdroidrepos://fdroid.cloudless.club/repo?fingerprint=a48781f4d34b36bd22f64093befd5aa184047e42388758efd7167fd224176f4a)
  on the phone. It is maintained in
  [gnacho/cloudless-fdroid](https://github.com/gnacho/cloudless-fdroid).
- **APK**: download it from [the latest release](../../releases/latest).

Both are the same APK signed with the same key, so you can move from one to the
other without reinstalling.

## Features

- Log in with your server URL, username and app token.
- Offline-first sync: folders, feeds and articles, with incremental updates and
  optimistic read/star state pushed back to the server.
- Feed drawer with folders and favicons.
- Article list with relative time and thumbnails; only-unread toggle.
- Reader with star/read actions and "open original" in the browser.
- Add feed (with discover fallback), OPML import.
- Settings: theme (system/light/dark) and sync interval.
- Background periodic sync via WorkManager.
- English and Spanish.

## Build

Requires JDK 17 and the Android SDK (compileSdk 37).

```
./gradlew :app:assembleDebug
```

## License

AGPL-3.0. See [LICENSE](LICENSE).
