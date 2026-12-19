# PROTOTIP OS — Android Widgets

This document defines real Android home-screen widgets, not HTML mock widgets.

## Implemented in the companion app

- [x] PROTOTIP assistant widget using `AppWidgetProvider` and `RemoteViews`.
- [x] Button to open the existing assistant chat.
- [x] Button to open PROTOTIP CONTROL.
- [x] Battery percentage read from Android's sticky battery broadcast when the widget updates.
- [ ] Runtime verification on the Redmi 12 NFC, including add/resize/remove/re-add and reboot.

The first widget is deliberately small and does not request microphone, notification-listener, accessibility, or broad file permissions. Battery text refreshes when Android updates the widget; it is not a real-time monitor.

## Planned widget set

- Media widget: active MediaSession title and play/pause/next controls when an eligible session is available.
- Quick access widget: opens Android Wi-Fi, Bluetooth, display, and sound panels.
- Tasks widget: shows the next user-created task and opens the task list.

## Technical rules

- Implement using AppWidgetProvider and RemoteViews unless the project adds a verified Glance dependency.
- Use explicit PendingIntent mutability flags and immutable intents by default.
- Keep widget updates bounded by Android background execution limits; use scheduled work only where justified.
- Do not claim instant background updates or permanent real-time monitoring.
- Every widget must have a useful empty state and work when optional permissions are denied.
- Quick access buttons open supported system panels; they must not display a fake on/off state when Android does not allow the app to change it.
- The assistant widget currently opens the existing chat activity. The pinned chat is retained by the app's local chat store.

## Acceptance checks

- Add, resize, remove, and re-add the widget on the Redmi target.
- Verify tap targets and text at common launcher grid sizes.
- Verify state after process death and device reboot.
- Verify no widget requests microphone, notifications, or accessibility access merely to display basic information.
