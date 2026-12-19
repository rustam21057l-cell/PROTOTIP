# PROTOTIP OS

An experimental Android-based OS project for Xiaomi Redmi 12 4G.

> **Status: foundation only.** This repository does not contain a flashable ROM yet. No device partitions are modified by this project at this stage.

## Target device

- Marketing name: Xiaomi Redmi 12 4G
- Android currently reported by owner: Android 15
- MIUI/HyperOS version reported: HyperOS 2.0.205.0
- Region/build suffix reported: RUXM
- Expected device family codename: `fire` (must be verified against the exact model and firmware before any device-specific build)

## Project principles

1. Preserve the ability to return to stock firmware.
2. Never flash an image until its device target, partition layout, checksum, and recovery path are verified.
3. Keep personal data and chat history on backed-up server-side storage where possible.
4. Separate updateable apps/UI from core OS updates.
5. Prefer reproducible cloud builds and publish checksums for every artifact.

## Current phase

This is a planning and validation scaffold. The first deliverables are device identification, source compatibility research, and a recovery/backup plan. A real ROM build requires a compatible device tree, kernel source/configuration, vendor blobs, and a supported Android source base.

## Repository layout

- `docs/DEVICE.md` — device facts and items that still need verification
- `docs/ROADMAP.md` — staged development plan
- `device/target.json` — machine-readable target metadata
- `.github/workflows/validate.yml` — safe metadata validation (not a ROM build)

## Safety

Do not use fastboot, recovery, bootloader unlock, or flash commands from random guides. Bootloader unlocking may erase user data. An incorrect image can make the phone unbootable.