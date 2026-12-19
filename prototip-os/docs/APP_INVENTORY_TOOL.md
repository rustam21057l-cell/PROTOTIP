# Inventory tool status

The native PROTOTIP app now has an initial read-only app inventory screen, reachable from **PROTOTIP CONTROL → Список приложений для переноса**.

## What it does

- Queries apps that expose a launcher activity, using Android's package-visibility rules.
- Deduplicates packages and shows app label and version.
- Separates system apps from user-installed apps.
- Exports a UTF-8 CSV file through Android's Storage Access Framework. The user chooses where to save it.

## What it does not do

- It does not copy APK files.
- It does not copy private app data, account sessions, passwords, messages, banking data, or authenticator secrets.
- It does not create a full phone backup.
- It does not modify installed apps or system partitions.

Android intentionally restricts access to private data belonging to other apps. The user must use each app's own backup/export feature for its data, and should separately back up photos, documents, contacts and authenticator recovery methods.

## Build and verification

The source has been committed to the `prototip-os-foundation` branch. A successful Android build and on-device test are still required before treating the screen as verified.
