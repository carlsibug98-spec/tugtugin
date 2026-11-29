# Tugtugin agent guide

Tugtugin is a standalone Android music app (Kotlin + Compose). It reuses the Metrolist engine for data, view models, playback and storage, but its UI and flows are its own.

## Source of truth

- `mockup/tugtugin.html` is the canonical UI and interaction reference. Implement screens to match it, not Metrolist's UI.
- The screen recordings in the task context define additional flows that the mockup does not yet cover. Add those flows using the same visual language.
- Do not fall back to a Metrolist screen when a Tugtugin design exists.

## Product rules

- Android only: Kotlin + Compose.
- No login, ads, Premium, friends/social, podcasts, audiobooks, collaborative playlists, Blend/Jam, Shorts, music alarms, or web client.
- Every visible control must be wired to real behavior or removed. No dead buttons.
- Home is data-driven: section order and content follow the user's real feed and listening activity. Never hardcode a fixed editorial layout.
- Release and playlist headers use a cover-derived gradient fading to near-black.
- One download glyph everywhere; the release/album icon is canonical.
- The default player seek bar must use the stock Material 3 `Slider`; only `colors` may be customized.

## Code rules

- No hardcoded user-facing strings. Add English to `shared/src/commonMain/composeResources/values/strings.xml` and use `stringResource` / `pluralStringResource`.
- Never hardcode language or country fallbacks. Derive them from the system locale, user settings or resource directories.
- No placeholder values, workaround hacks or hardcoded supported-language lists.
- Use imports, never inline fully qualified class names.
- Keep Listen Together's schema, generated JVM types, shared models and codecs in sync.
- Match the surrounding style; comment only non-obvious reasons.

## Modules

| Module | Purpose |
| --- | --- |
| `androidApp` | Android host, services, widgets and UI entry point. |
| `shared` | Data, view models, playback, storage and shared Compose UI. |
| `listenTogetherProto` | JVM protobuf generation. |
| `opusDecoder` | Vendored Media3/libopus JNI decoder. |
| `metroproto` | Upstream protobuf schema. Do not modify. |

## Build

```
$env:JAVA_HOME="C:\Users\clarisse sibug\.gradle\jdks\eclipse_adoptium-25-amd64-windows.2"
.\gradlew.bat :androidApp:assembleDebug --console=plain --no-configuration-cache --max-workers=2
```

Run one Gradle build at a time. The debug application id is `com.tugtugin.debug`.

## Git and releases

- Do not commit, push, merge or rewrite history without explicit human approval.
- Do not bump the app version unless release work is explicitly authorized.
- Keep each change focused; do not mix unrelated refactors.
