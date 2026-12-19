# PROTOTIP OS roadmap

## Phase 0 — foundation and safe engineering

- [x] Create isolated development branch.
- [x] Record reported device and OS details.
- [x] Add read-only device verification checklist.
- [x] Add source audit and identify current kernel/device-tree/vendor gaps.
- [x] Define Google Play, app compatibility, and data migration requirements.
- [x] Add an app inventory/export flow to the Android companion app.
- [x] Build a debug APK in GitHub Actions.
- [x] Write the PROTOTIP OS system architecture specification.
- [x] Add a fail-closed foundation validator to CI.
- [ ] Install and test the APK on the exact Redmi 12 NFC device.
- [ ] Verify live model, product, vendor device, fingerprint, kernel and partition identifiers.

## Phase 1 — companion and desktop foundation

- [x] Refresh the PROTOTIP launcher concept to desktop version 0.3.
- [x] Create a browser preview for the boot identity animation.
- [x] Define the native assistant action envelope, allowlist and confirmation rules.
- [x] Define signed APK update metadata and artifact-integrity verification.
- [x] Add CI checks for the source lock, prototypes, verifier syntax and no-ROM-artifact claim.
- [x] Add an optional native Android home launcher with searchable launchable-app grid.
- [x] Add a native assistant/battery home-screen widget with real chat and control shortcuts.
- [x] Add a safe, deterministic chat command bridge for opening apps and local screens.
- [x] Write a safe install and on-device test guide.
- [x] Build the latest launcher/widget/command-bridge source successfully in GitHub Actions and verify the APK artifact ZIP is valid.
- [ ] Install and runtime-test launcher selection and widget behavior on the Redmi.
- [ ] Connect the pinned assistant chat to a general AI backend tool-call bridge.
- [ ] Implement and test volume and media-session actions end-to-end from chat.
- [ ] Add a permission dashboard and action history.
- [ ] Export the boot concept to Android-compatible frames after target display details are verified.
- [ ] Configure production update endpoint, signing key and key-rotation process.

## Phase 2 — exact device support research

- [x] Search for exact `android_device_xiaomi_heat` and `android_vendor_xiaomi_heat` repositories.
- [x] Identify a candidate kernel repository with a declared `heat` build target.
- [x] Pin a complete fire-labelled device/kernel/vendor source stack for comparison.
- [x] Pin the crDroid Android 16 GKI device tree, prebuilt kernel/modules, vendor blobs, NFC configuration and panel-driver evidence.
- [x] Find historical product configuration explicitly naming model `23053RN02Y` under the `fire` product.
- [x] Record product-model, kernel-version, firmware and license mismatches that block direct use for heat.
- [ ] Confirm the live codename is `heat` for model `23053RN02Y`.
- [ ] Identify the exact display panel revision and required drivers.
- [ ] Verify explicit heat product support, including NFC and radio configuration.
- [ ] Verify kernel source, config, toolchain and ABI compatibility with the chosen Android base.
- [ ] Confirm matching vendor blobs and firmware baseline for the NFC variant.
- [ ] Document partition layout, boot/recovery arrangement and verified stock restore package.
- [ ] Complete the evidence matrix in `docs/ROM_BUILD_READINESS.md`.

## Phase 3 — reproducible ROM build

- [x] Add a fail-closed source-lock template and cloud-build preparation plan.
- [ ] Enable the ROM build only after all Phase 2 evidence is complete.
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

The repository contains an Android companion-app foundation, an optional native Android home launcher, a native assistant/battery widget, a refreshed visual launcher prototype, a boot-animation browser concept, assistant action-contract documentation, an update-integrity verifier, and now a PROTOTIP OS architecture specification plus a fail-closed foundation validator. The latest Android source at commit `2a1e2dd559e606fa1f056ef14b569be910936a43` built successfully in GitHub Actions run `50531441864`; its debug APK artifact was downloaded and verified as an Android package. This is a companion APK, not a custom ROM. It has not been installed or runtime-tested on the owner's Redmi 12 NFC. **There is no flashable PROTOTIP OS ROM and no production OTA service.**

## Data and updates

The signed update design applies only to ordinary companion APK releases and web assets. It must not be used to deliver firmware, boot, recovery, vendor, modem or partition images. A ROM cannot preserve another app's private data or a ChatGPT conversation by itself. Keep chat history in a backed-up account/backend and back up photos, files and contacts separately.


## Compatibility re-check update (2026-12-19)

- [x] Re-check current crDroid source for explicit Redmi 12 NFC model-Y mapping (heat / heat_global / 23053RN02Y).
- [x] Cross-check the reported Russia firmware against current public Redmi 12 firmware records.
- [x] Cross-check the reported 6.6.58 kernel family against Redmi 12 Android 15 GKI records.
- [x] Re-check official crDroid build status and install prerequisites.
- [ ] Extract and compare the exact kernel release/config/DTB metadata from the candidate prebuilt package.
- [ ] Resolve the Redmi 12 Russia vs Redmi 12 Global vs Redmi Note 12S firmware provenance conflict.
- [ ] Verify the physical phone's live board and panel identifiers.
- [ ] Only then approve a source lock and a non-release cloud ROM build.

This update does not mark a ROM build complete. The model-Y mapping is now source-confirmed, but the firmware and prebuilt-kernel match remain unproven. No flashable image is approved.


## Kernel-package audit update (2026-12-19)

- [x] Inspect pinned crDroid BoardConfig kernel selection and boot/partition declarations.
- [x] Record exact kernel/DTB/DTBO blob sizes and immutable blob identifiers.
- [x] Inspect the two ODM model-Y variant profiles and vendor board property.
- [x] Confirm that the kernel source path is headers-only and the device tree consumes a prebuilt kernel package.
- [ ] Extract the binary kernel release, KMI, vermagic and module ABI in a controlled environment.
- [ ] Match the physical handset's panel/board profile.
- [ ] Resolve the Redmi 12 Russia vs Global vs Redmi Note 12S firmware provenance.

The audit is recorded in [KERNEL_PACKAGE_AUDIT.md](KERNEL_PACKAGE_AUDIT.md). It does not approve a ROM build or create a flashable artifact.


## Candidate inventory and CI hardening (2026-12-19)

- [x] Record immutable research-only pins for the current Android 16 device tree, prebuilt kernel package, vendor blobs, and historical model-Y sources in `device/candidate_sources.json`.
- [x] Keep research candidates separate from the approved source lock; `device/sources.lock.json` remains empty and `build_enabled=false`.
- [x] Add `scripts/validate_candidates.py` to validate immutable commit IDs, target identity, and the closed build gate.
- [x] Extend the foundation workflow to run candidate-inventory and foundation-gate validators as separate steps.
- [ ] Obtain live board/panel and partition identifiers from the handset through a safe read-only method.
- [ ] Decode and verify the candidate kernel binary/module ABI and resolve firmware provenance before considering any ROM build.

This is CI and source-inventory hardening only. It is not a ROM build, and no flashable artifact is produced.


## Six-gate audit update (2026-12-19)

- [x] Confirm exact stock Russia build record and full reported kernel release; obtain the matching stock 6.6.58 kernel config.
- [x] Identify the Russia stock recovery/Fastboot package records and published MD5 values as candidate restore references (not yet integrity-tested or validated on this handset).
- [x] Clarify naming: model/variant properties use heat/heat_global, while the Russia stock package is catalogued as fire_ru_global and its fingerprint contains fire.
- [x] Audit available license evidence: device-tree files declare Apache-2.0; redistribution permissions for prebuilt kernel payload and proprietary vendor blobs remain unestablished.
- [x] Publish consolidated six-gate status in SIX_GATE_AUDIT_2026-12-19.md.
- [ ] Verify live board/panel identifiers and exact live partition metadata from the handset.
- [ ] Decode candidate kernel binary ABI/DTB/DTBO and establish vendor-firmware equivalence or replace the mismatched blobs.
- [ ] Complete binary/license review and validate the stock restore package before any ROM build.

The six-gate audit is not a ROM build. Build remains disabled and no flashable artifact exists.
