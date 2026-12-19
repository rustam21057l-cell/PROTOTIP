# PROTOTIP CONTROL

Status: Android companion-app implementation exists in the repository; the latest source successfully builds as a debug APK, but device runtime validation is still pending. The HTML page remains a visual prototype.

## Product behavior

PROTOTIP CONTROL is an on-device assistant surface for user-approved actions:

- Launch an installed app through Android package launch intents.
- Adjust screen brightness only after the user grants the appropriate system-write permission.
- Read and control active media sessions through Android MediaSession APIs, subject to app/session availability.
- Change volume through supported Android audio APIs.
- Open Android system panels for Wi-Fi, Bluetooth, and other restricted settings. Modern Android versions restrict silently toggling several connectivity settings, so the assistant must not promise unrestricted toggles.
- Access user-selected files through Android Storage Access Framework. Do not request broad file access unless a clearly justified feature requires it.
- Voice input through Android speech recognition or an explicitly selected speech service.

## Permission model

1. Explain each permission in plain language before opening its Android permission screen.
2. Keep the assistant usable when optional permissions are denied.
3. Provide a visible page listing granted permissions and a way to revoke or reconfigure them.
4. Use AccessibilityService only if a later feature genuinely needs UI-level interaction. It must be opt-in, explain exactly what it can observe/do, and never be enabled or hidden automatically.
5. Never collect passwords, one-time codes, payment details, or private screen content for general assistant context.

## Confirmation policy

Require a clear confirmation immediately before:
- deleting, overwriting, or sharing files;
- sending messages, emails, or posts;
- making purchases, payments, or subscriptions;
- changing security, account, or device-admin settings;
- any action with an external or difficult-to-reverse consequence.

Allow low-risk actions such as opening an app or changing volume without repeated confirmation after the user has enabled the feature.

## Implementation stages

- Stage A: interface prototype (current): `prototype/control.html`, linked from the home concept.
- Stage B: Android companion app/service with a foreground notification, voice input, app launching, volume, and MediaSession integration.
- Stage C: opt-in integrations for brightness, files, notifications, and supported system settings.
- Stage D: optional AccessibilityService for carefully scoped UI actions, with explicit enable/disable controls and an action log.

## Implementation status and limitations

The native Android companion app includes a CONTROL screen with a wallpaper-picker intent, a brightness slider guarded by Android's write-settings permission, app-launch commands, basic volume commands, and an app-inventory entry point. The assistant chat handles a small allowlisted set of explicit local commands: open an installed app, open Android settings, open PROTOTIP CONTROL, and open the app inventory. It does not execute arbitrary shell commands or let the AI invent device actions. The project also contains an optional native home activity with a searchable grid of launchable apps and a real home-screen widget with assistant/control shortcuts and a battery reading. The Android manifest registers the home activity as an optional HOME handler; Android's current default launcher is not replaced automatically.

The latest launcher/widget source at commit `2a1e2dd559e606fa1f056ef14b569be910936a43` built successfully in GitHub Actions run `50531441864`. The debug APK artifact ZIP was downloaded and its contained file was identified as an Android APK. It has not been installed or runtime-tested on the owner's Redmi 12 NFC.

The HTML pages remain visual demos and do not control the phone. The local chat command bridge is deterministic and limited; it is not yet a general AI tool-call bridge. End-to-end MediaSession integration, robust voice execution of local commands, permission dashboard, action log, and full native ROM integration remain unfinished. The companion APK is not a custom ROM and does not replace HyperOS.
