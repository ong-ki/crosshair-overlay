# Crosshair Overlay

An Android app that draws a customizable crosshair on top of other apps (e.g. games).

## Features
- Styles: Dot, Plus, Plus gap, Circle, Circle + dot, Glass donut
- Color presets plus a custom HSV color picker
- Size, thickness, opacity and glass clarity sliders; X/Y offset steppers
- Five quick presets (tap to apply, long-press to save)
- Live preview over a mock game scene
- Quick Settings tile to toggle the overlay
- Touch pass-through: the overlay never blocks game input

## Build
Requirements: JDK 17, Android SDK 35.

```sh
./gradlew assembleDebug      # debug APK
./gradlew assembleRelease    # minified release APK
./gradlew installDebug       # install on a connected device
```

APKs are written to `app/build/outputs/apk/`.

## Overlay permission
The app needs **Display over other apps** (`SYSTEM_ALERT_WINDOW`). On first start, tap **Grant** and enable it
for Crosshair in system settings. Notification permission (Android 13+) is optional and only used for the
ongoing "Crosshair is on" notification with a Stop action.

On Android 12+ the overlay opacity is capped at 80% so touches still pass through to the app underneath.
