# PROTOTIP OS — Android Widgets

This document defines real Android home-screen widgets, not HTML mock widgets.

## First widget set
- Assistant widget: opens the pinned "Мой помощник" chat and offers text/voice entry.
- Device status widget: battery percentage and charging status.
- Media widget: active MediaSession title and play/pause/next controls when available.
- Quick access widget: opens Android Wi-Fi, Bluetooth, display, and sound panels.
- Tasks widget: shows the next user-created task and opens the task list.

## Technical rules
- Implement using AppWidgetProvider and RemoteViews unless the project adds a verified Glance dependency.
- Use explicit PendingIntent mutability flags and immutable intents by default.
- Keep widget updates bounded by Android background execution limits; use scheduled work only where justified.
- Do not claim instant background updates or permanent real-time monitoring.
- Every widget must have a useful empty state and work when optional permissions are denied.
- Quick access buttons open supported system panels; they must not display a fake on/off state when Android does not allow the app to change it.
- The assistant widget must open the dedicated assistant conversation, not create a new ordinary chat each time.

## Acceptance checks
- Add, resize, remove, and re-add each widget on the Redmi target.
- Verify tap targets and text at common launcher grid sizes.
- Verify state after process death and device reboot.
- Verify no widget requests microphone, notifications, or accessibility access merely to display basic information.
