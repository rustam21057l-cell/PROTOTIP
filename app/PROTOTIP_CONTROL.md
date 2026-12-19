# Native PROTOTIP CONTROL foundation

The first Android-native screen is `PrototipControlActivity.kt` in package `com.rustam.prototip`.

## Inputs
- Text: the user enters a command in the EditText field and taps Execute.
- Voice: the screen launches Android speech recognition for Russian (ru-RU), places the recognized phrase into the same text field, then sends it through the same parser.

## Implemented low-risk actions
- Launch an installed app by matching its visible launcher label.
- Open Android Settings.
- Raise or lower music volume using Android AudioManager.

## Entry point
The PROTOTIP chat's top bar has a compass-style CONTROL shortcut that opens this Activity.

## Boundaries
This is an early Android companion-app foundation, not a custom ROM and not privileged firmware. Speech recognition depends on a recognition service installed on the device and may use that service's own network/privacy behavior. App discovery depends on Android package-visibility rules. Wi-Fi/Bluetooth silent toggles, arbitrary screen tapping, background microphone listening, file deletion, message sending, and payments are intentionally not implemented. Do not claim those features work until separately implemented, permission-reviewed, and tested on the exact Redmi 12 NFC model.
