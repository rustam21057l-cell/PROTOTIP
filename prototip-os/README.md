# PROTOTIP OS

An experimental Android-based OS project for Xiaomi Redmi 12 NFC (4G).

> **Status: foundation only.** This repository does not contain a flashable ROM. No device partitions are modified by this project.

## Target device

- Marketing name: Xiaomi Redmi 12 4G with NFC
- Exact model reported by owner: `23053RN02Y`
- Provisional device codename: `heat` (NFC variant; must be verified on-device)
- SoC: MediaTek Helio G88
- Android reported: 15
- HyperOS reported: `2.0.205.0.VMXRUXM`
- Storage reported: 256 GB

**Important:** Do not substitute `fire` images or device trees without explicit evidence that they support `heat`. The non-NFC Redmi 12 is commonly identified as `fire`; model `23053RN02Y` is listed as the NFC `heat` variant.

## Project principles

1. Preserve the ability to return to stock firmware.
2. Never flash an image until its exact device target, partition layout, checksum, and recovery path are verified.
3. Keep personal data and chat history on backed-up server-side storage where possible.
4. Separate updateable apps/UI from core OS updates.
5. Prefer reproducible cloud builds and publish checksums for every artifact.

## Current phase

This is a planning and validation scaffold, not a ROM build. A real ROM build requires a compatible `heat` device tree, kernel source/configuration, vendor blobs, and a supported Android source base.

## Repository layout

- `docs/DEVICE.md` and `docs/DEVICE_VERIFICATION.md` — reported device facts and read-only verification checklist
- `docs/ROADMAP.md` — staged development plan
- `docs/APP_COMPATIBILITY_AND_MIGRATION.md` — Google Play, app compatibility, backup, and migration requirements
- `device/target.json` — machine-readable target metadata
- `docs/ROM_BUILD_READINESS.md` — evidence gates before a ROM build
- `.github/workflows/prototip-os-validate.yml` — safe metadata validation (not a ROM build)

## Safety

Do not unlock the bootloader, wipe data, or flash any partition at this stage. Bootloader unlocking may erase user data. An incorrect image can make the phone unbootable.