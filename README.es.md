# ocnews-android

<p align="center">
  <a href="README.es.md">Español</a> |
  <a href="README.md">English</a>
</p>

![release](https://img.shields.io/github/v/release/gnacho/ocnews-android)

Cliente Android nativo de [ocnews](https://github.com/gnacho/ocnews), el lector RSS para OpenCloud.

Kotlin + Jetpack Compose + MVVM. Usa la [API REST v1.3 de Nextcloud News](https://nextcloud.github.io/news/development/api/api-v1-3/), que ocnews implementa, así que funciona con ocnews y con cualquier servidor de Nextcloud News.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/screenshot-list-es-dark.png">
    <source media="(prefers-color-scheme: light)" srcset="assets/screenshot-list-es-light.png">
    <img alt="Lista de artículos con miniaturas, agrupados por día" src="assets/screenshot-list-es-light.png" width="240">
  </picture>
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/screenshot-drawer-es-dark.png">
    <source media="(prefers-color-scheme: light)" srcset="assets/screenshot-drawer-es-light.png">
    <img alt="Menú lateral con carpetas, fuentes y no leídos" src="assets/screenshot-drawer-es-light.png" width="240">
  </picture>
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/screenshot-reader-es-dark.png">
    <source media="(prefers-color-scheme: light)" srcset="assets/screenshot-reader-es-light.png">
    <img alt="Artículo abierto en el lector" src="assets/screenshot-reader-es-light.png" width="240">
  </picture>
</p>

<p align="center"><sub>Hechas en un emulador contra un servidor simulado con datos inventados. Siguen tu tema claro u oscuro.</sub></p>

## Instalación

Android 10 o posterior.

- **Cliente F-Droid** (F-Droid, Droid-ify, Neo Store...): añade el repositorio
  de las apps de cloudless.club, `https://fdroid.cloudless.club/repo`, con la
  huella `A48781F4D34B36BD22F64093BEFD5AA184047E42388758EFD7167FD224176F4A`,
  o abre [este enlace](fdroidrepos://fdroid.cloudless.club/repo?fingerprint=a48781f4d34b36bd22f64093befd5aa184047e42388758efd7167fd224176f4a)
  desde el móvil. Se mantiene en
  [gnacho/cloudless-fdroid](https://github.com/gnacho/cloudless-fdroid).
- **APK**: descárgalo de [la última release](../../releases/latest).

Los dos son el mismo APK firmado con la misma llave, así que puedes pasar de uno
a otro sin reinstalar.

## Características

- Inicio de sesión con la URL del servidor, el usuario y un token de aplicación.
- Sincronización pensada para funcionar sin conexión: carpetas, fuentes y
  artículos, con actualizaciones incrementales y el estado de leído y destacado
  que se aplica al momento y se envía después al servidor.
- Menú lateral de fuentes con carpetas y favicons.
- Lista de artículos con tiempo relativo y miniaturas, y un filtro de solo no
  leídos.
- Lector con acciones de destacar y marcar como leído, y "abrir el original" en
  el navegador.
- Añadir fuentes (con descubrimiento si la URL no es un feed) e importar OPML.
- Ajustes: tema (sistema, claro u oscuro) e intervalo de sincronización.
- Sincronización periódica en segundo plano con WorkManager.
- En inglés y en español.

## Compilar

Necesita JDK 17 y el Android SDK (compileSdk 37).

```
./gradlew :app:assembleDebug
```

## Licencia

AGPL-3.0. Consulta [LICENSE](LICENSE).
