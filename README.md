<div align="center">
  <img src="docs/icon.png" width="128" alt="Crosshair Overlay app icon">
  <h1>Crosshair Overlay</h1>
  <p>An Android app that draws a customizable crosshair on top of other apps (e.g. games).</p>
</div>

## Features
- Styles: Dot, Plus, Plus gap, Circle, Circle + dot, Glass donut
- Color presets plus a custom HSV color picker
- Size, thickness, opacity and glass clarity sliders; X/Y offset steppers
- Five quick presets (tap to apply, long-press to save)
- Live preview over a mock game scene
- Quick Settings tile to toggle the overlay
- Touch pass-through: the overlay never blocks game input

## Screenshots
| Overlay running | Shape sliders | Custom color |
|:---:|:---:|:---:|
| <img src="docs/screenshots/main.png" width="240" alt="Main screen with preview, presets and styles while the overlay is active"> | <img src="docs/screenshots/sliders.png" width="240" alt="Size, thickness, opacity and clarity sliders"> | <img src="docs/screenshots/picker.png" width="240" alt="Custom color picker with hue, saturation and brightness"> |

## Updating from v1.0
Releases from v1.1 onward are signed with a new key, so Android will not install them over v1.0. Uninstall v1.0 first,
then install the latest release. Updating from v1.1 or later works normally.
Uninstalling removes your saved settings and presets.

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

## License
Released under the [MIT License](LICENSE).
