# PROTOTIP CONTROL

Status: concept and interface prototype. No Android device controls are active yet.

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

## Current limitations

The current HTML page is a visual interaction demo. Its buttons only change the demo interface or show explanatory messages. They do not control the Redmi 12, request Android permissions, listen to the microphone, or execute commands. No firmware or APK has been built or installed.
