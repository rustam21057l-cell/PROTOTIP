# PROTOTIP update and artifact integrity design

## Scope
This update channel is for the ordinary PROTOTIP companion APK and its public web assets. It is not a firmware/ROM OTA channel. The app must never download or install a ROM image through this mechanism.

## Release metadata
A release manifest should include:
- schema version and monotonically increasing app version code;
- package name and minimum supported Android version;
- HTTPS artifact URL;
- exact artifact byte length and SHA-256;
- signing key identifier;
- detached signature over the exact raw manifest bytes.

## Verification sequence
1. Download manifest and detached signature over HTTPS.
2. Verify signature with a public key embedded in the installed app (key rotation requires a separately reviewed release).
3. Parse the manifest only after signature verification.
4. Check package name, version monotonicity, minimum Android version and maximum permitted artifact size.
5. Download the APK to app-private storage.
6. Verify exact byte length and SHA-256.
7. Hand the APK to Android's package installer. The user must approve installation.
8. Keep the currently installed version untouched if any check fails.

SHA-256 detects accidental corruption but does not authenticate the publisher. A signed manifest is mandatory for production. The repository currently has no production signing key or configured OTA endpoint, so update delivery remains disabled.

## Safety and privacy
- Never ask for or store the user's Google password.
- Never bypass Android's package installer or user confirmation.
- Do not auto-install, downgrade, or replace unrelated apps.
- Do not collect device identifiers for update checks.
- No firmware, boot, recovery, vendor, modem or partition images in this channel.

## Current state
The repository includes a verifier utility for signed release manifests. A production key, backend, key rotation procedure and Android-side integration still need to be configured and independently reviewed.
