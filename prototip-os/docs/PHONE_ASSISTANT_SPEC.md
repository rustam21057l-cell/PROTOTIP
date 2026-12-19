# PROTOTIP OS — Dedicated Phone Assistant

## Goal
Create a persistent, separate assistant conversation inside PROTOTIP that can understand natural-language text and speech, remember its own conversation history, and invoke approved Android capabilities through a local action layer.

This is a product specification and implementation plan. It does not claim that the current ChatGPT session can remotely control the device or that the current app has privileged system access.

## Identity and conversation
- Add a pinned conversation named "Мой помощник" / "PROTOTIP Assistant".
- Keep it separate from ordinary chats; do not silently merge or delete its history.
- Persist messages locally first, with optional encrypted backup/sync only after the user enables it.
- Support text, speech-to-text, assistant spoken responses, image attachments, and action-result cards.
- The assistant identity is PROTOTIP. It may use a configured model provider, but it is not literally this ChatGPT session and cannot inherit this account's private conversation state automatically.
- Provide export and clear-history controls. Clearing history requires confirmation.

## Action architecture
The model never receives unrestricted shell, root, or arbitrary code execution. It can only request typed actions from an allowlisted Android bridge. The app validates arguments, permission state, and risk level before execution.

### Low-risk actions
- Launch an installed app by exact/confirmed app match.
- Open Android settings pages and system panels.
- Read current battery level, charging state, device model, and app version.
- Adjust media volume within system limits.
- Change wallpaper after the user chooses or approves an image.
- Open a user-selected file using Android's Storage Access Framework.
- Control playback through Android MediaSession where the active app exposes a session.

### Permission-gated actions
- Set brightness only after the user grants the Android modify-system-settings permission.
- Read notifications only through an explicitly enabled and explained NotificationListenerService.
- Accessibility automation only through a separately enabled AccessibilityService, with a clear disclosure of what it can inspect and operate. Never enable it silently.
- Microphone use only after runtime permission and a visible listening state.

### Confirmation-required actions
Always ask before sending messages, making calls, deleting or sharing files, installing/uninstalling apps, changing security/privacy settings, making purchases, or performing actions with external consequences.

### Not promised
- No "control absolutely everything": Android sandboxing, app permissions, hardware/vendor restrictions, and OS security boundaries prevent that.
- No silent bypass of lock screen, permissions, device admin, or security protections.
- No root access in the initial release.
- Wi-Fi and Bluetooth toggles may open Android system panels instead of silently changing state on modern Android.

## Wallpaper flow
1. User asks for a wallpaper or chooses an image.
2. Assistant shows a preview and destination (home screen, lock screen, or both, where supported).
3. User confirms.
4. App applies it with Android WallpaperManager and reports success/failure.
5. Keep the previous wallpaper untouched unless the user confirms replacement.

## Dedicated chat tools
- `open_app(package_or_confirmed_label)`
- `open_settings(destination)`
- `set_media_volume(direction, bounded_step)`
- `set_brightness(level)` (permission required)
- `set_wallpaper(uri, target)` (confirmation required)
- `open_file_picker(mime_types)`
- `media_control(action)`
- `get_device_status(fields)`
Each tool returns a structured success/error result. The assistant must never claim an action succeeded before receiving success from Android.

## Widgets
Initial widgets:
1. PROTOTIP Assistant: compact greeting, quick text entry, microphone button.
2. Device status: battery and charging state.
3. Media: current track and playback controls when a MediaSession exists.
4. Quick controls: shortcuts to approved system panels, not fake toggles.
5. Tasks: user-created reminders/tasks, with honest notification limitations.

Widgets must use Android AppWidgetProvider/RemoteViews (or an explicitly supported Glance implementation), support resize where useful, and refresh within Android background execution limits. A web mockup is not an Android home-screen widget.

## Security and privacy
- Explicit, revocable permissions; explain each permission in plain Russian.
- No hidden microphone, camera, notification, or accessibility monitoring.
- Local-first chat storage; backup/sync opt-in.
- Redact secrets and authentication tokens from logs.
- Keep a visible action history with timestamps and results.
- Destructive or external actions require a confirmation step.

## Device target and release gates
Target device remains Redmi 12 4G NFC, model 23053RN02Y. Codename `heat` is provisional until verified on-device. Do not use `fire` images or flash artifacts on assumption.
Before any firmware flashing: verify exact codename, board, panel, partition map, bootloader state, matching vendor/firmware, recovery path, and a tested stock restore package. Until then, ship only ordinary installable app builds and visual prototypes.

## Implementation phases
1. Dedicated assistant chat, persistent history, text/voice input, action-result cards.
2. Safe local action bridge: launch app, open settings, volume, device status.
3. Wallpaper picker/preview/confirmation and WallpaperManager integration.
4. MediaSession integration and brightness permission flow.
5. Android widgets: assistant, device status, media, tasks.
6. Optional NotificationListenerService and narrowly scoped AccessibilityService, each opt-in.
7. Device-specific ROM research and build only after all hardware compatibility gates pass.
