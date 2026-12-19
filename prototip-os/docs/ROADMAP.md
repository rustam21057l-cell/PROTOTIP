# PROTOTIP OS roadmap

## Phase 0 — foundation and safe engineering

- [x] Create isolated development branch.
- [x] Record reported device and OS details.
- [x] Add read-only device verification checklist.
- [x] Add source audit and identify current kernel/device-tree/vendor gaps.
- [x] Define Google Play, app compatibility, and data migration requirements.
- [x] Add an app inventory/export flow to the Android companion app.
- [x] Build a debug APK in GitHub Actions.
- [ ] Install and test the APK on the exact Redmi 12 NFC device.
- [ ] Verify live model, product, vendor device, fingerprint, kernel and partition identifiers.

## Phase 1 — finish the companion and desktop prototype

- [ ] Validate app inventory and CSV export on-device.
- [ ] Validate brightness permission flow and wallpaper picker on-device.
- [ ] Connect the pinned assistant chat to a configured AI backend.
- [ ] Implement and test app launch, volume and media-session actions.
- [ ] Add a permission dashboard and action history.
- [ ] Create PROTOTIP launcher, settings and boot-animation visual assets.
- [ ] Define signed app/update metadata and a rollback strategy for app updates.

## Phase 2 — exact device support research

- [ ] Confirm the live codename is `heat` for model `23053RN02Y`.
- [ ] Identify the exact display panel revision and required drivers.
- [ ] Find a complete device tree explicitly supporting this exact variant.
- [ ] Verify kernel source, config, toolchain and ABI compatibility with the chosen Android base.
- [ ] Identify matching vendor blobs and firmware baseline.
- [ ] Document partition layout, boot/recovery arrangement and verified stock restore package.
- [ ] Complete the evidence matrix in `docs/ROM_BUILD_READINESS.md`.

## Phase 3 — reproducible ROM build

- [ ] Select an Android base only after Phase 2 evidence is complete.
- [ ] Create a reproducible Linux/cloud build manifest and pinned toolchain.
- [ ] Build a non-release test image for the exact target.
- [ ] Run static checks, inspect image metadata and publish checksums.
- [ ] Verify recovery and rollback independently before any installation.

## Phase 4 — controlled device testing

- [ ] Back up user data independently.
- [ ] Obtain explicit owner approval for any device modification.
- [ ] Test boot, display, touch, charging, cameras, audio, sensors, Wi-Fi, Bluetooth, mobile network and NFC.
- [ ] Test Google Play/GMS only through a lawful, supported compatibility path.
- [ ] Keep a documented rollback path and test it before wider use.

## Current release truth

The repository contains an Android companion-app foundation and prototype UI. A debug APK has been built by CI, but it has not been confirmed installed or runtime-tested on the owner's phone. **There is no flashable PROTOTIP OS ROM.** CI validation and APK builds are not ROM builds.

## Data and updates

App/UI updates can be delivered separately from core firmware. Firmware updates are higher risk and may require recovery/reboot. A ROM cannot preserve another app's private data or a ChatGPT conversation by itself. Keep chat history in a backed-up account/backend and back up photos, files and contacts separately.
