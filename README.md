# Tugtugin

Tugtugin is a standalone native Android client for YouTube Music. It is built on the
Metrolist playback and data engine, with its own app identity, Material 3 Expressive UI,
and a three-step local onboarding flow. There is no account, login, ads, or Premium tier.

- Application id: `com.tugtugin` (`com.tugtugin.debug` for debug builds)
- Version: `0.1.0` (version code `1`)
- Platform: Android only (Kotlin, Jetpack Compose)

## What it does

- Play YouTube Music without signing in, using system locale and content region settings.
- Home feed with locally sourced "Start listening" rows that switch to "Quick picks" once
  listening history exists.
- Search with Songs / Albums / Playlists / Artists / Genres & Moods chips, plus browse tiles.
- Library with Playlists / Albums / Artists tabs, playlist sub-filters, and Add artists.
- Player with full-width artwork, inline lyrics preview, full-screen lyrics, queue, device
  selection, share, download progress, and a mini player tinted from the artwork.
- Playlist creation, editing, duplication, sorting, selection, and downloads.
- Settings, listening stats, recents, and a local profile name used by Home and Library.

Tugtugin intentionally does not include podcasts or audiobooks, social/friends features,
collaborative playlists, Shorts, music alarms, a web client, or other playback backends.

## Project layout

| Module | Purpose |
| --- | --- |
| `androidApp` | Android UI, lifecycle, playback and download integration. |
| `shared` | Common UI, view models, networking, database and player engine. |
| `opusDecoder` | Vendored Media3/libopus JNI decoder. |
| `listenTogetherProto` | JVM protobuf generation; models and codecs live in `shared`. |
| `metroproto` | Upstream protobuf schema submodule (not modified here). |
| `mockup` | Interactive HTML/JS UI prototype (`mockup/tugtugin.html`). |
| `docs` | Development, checks, strings and protocol notes. |

## Building

Use the bundled Gradle wrapper with JDK 25:

```sh
./gradlew :androidApp:assembleDebug
```

The debug APK is written to
`androidApp/build/outputs/apk/debug/androidApp-debug.apk`.

On machines with limited memory, pass bounded JVM arguments as a single Gradle argument,
for example:

```sh
./gradlew "-Dorg.gradle.jvmargs=-Xmx2560m -XX:MaxMetaspaceSize=448m -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:CICompilerCount=2 -XX:ReservedCodeCacheSize=96m -XX:MaxDirectMemorySize=128m" :androidApp:assembleDebug
```

Format changed Kotlin with `./gradlew :shared:ktlintCommonMainSourceSetFormat :androidApp:ktlintDebugSourceSetFormat`.

## Strings and locale

All user-facing text lives in `shared/src/commonMain/composeResources/values/strings.xml`
and locale catalogs. Do not hardcode UI text or language/country fallbacks in Kotlin;
derive locale behaviour from system settings or resources.

## Mockup

`mockup/tugtugin.html` is an interactive prototype of the app UI and recorded flows. Open
it in a browser; the side panel lets you replay the recorded flow, jump to any screen or
sheet, switch home states, and toggle the accent palette.

## Notice

Access to YouTube Music may be subject to regional restrictions and YouTube's terms of
service. Use the app at your own risk.

## License

GPL-3.0. See [LICENSE](LICENSE).
