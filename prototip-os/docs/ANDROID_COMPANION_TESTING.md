# PROTOTIP Android companion — test guide

This is a test guide for the Android companion APK. It is not a custom ROM and does not replace HyperOS.

## What's included in the current source

- Existing PROTOTIP assistant chat and its local chat history.
- A small local command bridge for explicit phrases:
  - `открой YouTube` (or another installed app's exact name);
  - `открой настройки`;
  - `открой управление`;
  - `открой список приложений`.
- PROTOTIP CONTROL for wallpaper picker, brightness (after Android permission), and basic volume actions.
- Optional PROTOTIP OS home activity with a searchable grid of launchable apps.
- A home-screen widget with buttons for the assistant and control page, plus a battery reading.

The chat command bridge only launches an app or an Android/PROTOTIP screen. It does not execute arbitrary commands, send messages, delete files, or change security settings.

## Latest verified build

- GitHub Actions run: `50531441864`
- Source commit: `2a1e2dd559e606fa1f056ef14b569be910936a43`
- Debug artifact: `PROTOTIP-debug-apk`
- Artifact ZIP was downloaded; it contains `app-debug.apk` (51,513,160 bytes).
- APK SHA-256: `85ba308af694d42ce312dc9ee14a0431af73249ccacb779186e6942509840ff6`
- Build result: success.
- Device installation/runtime result: not yet tested.

## Safe installation and testing

1. Download the debug APK from the successful GitHub Actions build artifact for the latest branch commit.
2. Install it as an ordinary Android app. Do not unlock the bootloader or flash partitions for this test.
3. Open PROTOTIP and test the assistant chat and CONTROL page first.
4. To try the optional home screen, open Android's default-app settings and choose **PROTOTIP OS** as the Home app. The exact menu labels vary by Android/HyperOS version.
5. To return to the previous home screen, use the same Android setting and select the previous launcher.
6. To add the widget, long-press an empty area of the home screen, open Widgets, and place the PROTOTIP widget if the launcher supports it.

## What must be checked on the actual Redmi 12 NFC

- The APK installs and opens without crashing.
- App search lists the expected launchable apps.
- App taps launch the correct app.
- Assistant chat commands return a result and open the intended screen.
- The widget appears, opens both destinations, and shows a plausible battery percentage.
- Screen rotation, dark/light system settings, reboot, and process recreation do not break the launcher/widget.
- Existing apps, photos, files, and the previous launcher remain available.

## Important limits

- The optional launcher does not become the default automatically.
- The widget's battery label updates when Android asks the widget to update; it is not a continuous live monitor.
- The local command bridge is not yet a general AI tool-call system.
- App inventory is only a list/export. It cannot copy private data from other apps.
- A successful CI build is not proof of device runtime compatibility.
- Do not flash a ROM. The exact heat device tree, vendor set, panel revision, and stock recovery route are still unverified.
