# PROTOTIP OS — system architecture

Status: design specification only. This document does not claim that a ROM, device tree, system image, or production OTA service exists.

Target under investigation:
- Device: Xiaomi Redmi 12 4G NFC
- Model: 23053RN02Y
- Provisional device codename: heat (not yet verified from live device properties)
- Reported platform: MediaTek Helio G88 / MT6769H
- Reported stock software: Android 15, HyperOS 2.0.205.0.VMXRUXM

## 1. Product goals

PROTOTIP OS is intended to be a complete Android operating-system build, not a launcher APK. The product priorities are:
1. Keep normal Android app compatibility and Google Play only through a supported, lawful GMS route.
2. Provide a clean, simple PROTOTIP visual identity without replacing core Android settings or accessibility behavior.
3. Integrate the PROTOTIP assistant as a system-level experience with explicit permission boundaries.
4. Support ordinary Android widgets and a signed operating-system update path.
5. Prefer reliability, battery life, thermal stability, and recovery over flashy features.

## 2. Layered architecture

### A. Android platform base
Use an AOSP-derived base (candidate: a maintained LineageOS-compatible platform) only after exact heat device support and firmware prerequisites are established. The Android release must match the verified kernel/vendor interface. Do not select a release based only on the owner's current Android version.

### B. Device adaptation layer
A dedicated heat device configuration must own:
- product and board configuration;
- init scripts, fstab and verified partition definitions;
- device-specific SELinux policy;
- display, touch, audio, camera, sensors, NFC, Wi-Fi, Bluetooth and modem integration;
- kernel, modules, DTBO/vendor_boot dependencies where applicable;
- proprietary vendor blobs and firmware compatibility.

No fire-only tree may be relabeled as heat without source-level and hardware validation. Panel identifiers and partition layout must come from read-only evidence for the exact handset.

### C. PROTOTIP system experience
Keep the visual layer separate from hardware adaptation:
- PROTOTIP System UI theme: colors, typography, icons, quick settings styling where supported;
- home experience: simple app grid, search, dock and optional widgets;
- boot identity: lightweight boot animation adapted only after display dimensions and frame-rate constraints are verified;
- settings: retain Android's complete Settings app and expose PROTOTIP preferences as a small, clearly separated section.

Do not remove the stock recovery path, accessibility services, permission manager, or core Android settings to achieve a visual effect.

### D. Assistant integration
Implement the assistant as a dedicated system application/service, not as unrestricted root access.

Proposed components:
- Assistant UI: chat, voice entry and action previews.
- Intent router: maps approved requests to documented Android intents or public system APIs.
- Permission broker: checks Android runtime permissions and user consent before protected actions.
- Action history: records what the assistant requested and whether the user approved it.
- Widget provider: exposes a small chat/status widget through standard Android AppWidget APIs.

Safety boundaries:
- no arbitrary shell execution from natural-language messages;
- no silent changes to accounts, security settings, permissions, payments, or personal data;
- sensitive actions require a clear preview and explicit user confirmation;
- actions unavailable to ordinary apps must not be promised unless the OS implementation and permission model are reviewed and tested.

### E. Apps and Google Play
Keep package compatibility as close to the chosen Android base as possible. Google Play is not bundled by assumption: the project must establish a supported distribution/licensing path and device certification requirements before claiming Play Store support. If that path is unavailable, the build must state that clearly rather than shipping an unofficial substitute.

### F. Updates
There are three separate update channels and they must never be mixed:
1. Website and remote content updates: web assets only.
2. Companion-app updates: APKs verified by package identity, signature and SHA-256.
3. PROTOTIP OS updates: complete signed OTA payloads using the update mechanism supported by the final partition layout.

The existing APK/web update verifier is not an OS firmware updater. OS OTA requires a separate signing key, verified boot integration, rollback strategy, payload metadata, and tested recovery behavior. No OS OTA endpoint is configured.

## 3. Data and app preservation

A custom ROM installation cannot guarantee preservation of installed apps, app-private data, accounts, or local settings. The design must not promise a no-wipe upgrade. Before any future device test, require an independently verified backup and a tested stock restore path. The current research phase does not modify the phone.

## 4. Build and release pipeline

The eventual pipeline should be reproducible and isolated:
1. Validate the source lock and reject moving branch references.
2. Sync only immutable, reviewed source revisions.
3. Build the exact heat product target in a pinned Linux environment.
4. Run static checks and inspect boot/vendor_boot/dtbo/system/vendor image metadata as applicable.
5. Verify AVB/signing metadata, partition fit, checksums and provenance.
6. Publish test artifacts separately from release artifacts.
7. Keep installation manual and gated; CI must never flash a connected device.

The pipeline remains disabled until the exact device tree, vendor inputs, kernel ABI/source, panel, firmware and partition layout are verified.

## 5. Performance principles

The reported Helio G88 platform is a constrained mid-range target. Prioritize:
- low background memory use;
- no always-on heavyweight animation;
- bounded assistant background work;
- efficient widget refresh intervals;
- thermal and battery testing under sustained use;
- graceful fallback when network or AI services are unavailable.

## 6. Milestones

- M0 — research foundation: record exact target, source gaps, safety gates and architecture. Current stage.
- M1 — hardware evidence: live device identity, panel, partition map, firmware and stock recovery route.
- M2 — source closure: complete heat device tree, vendor blobs, compatible kernel and immutable dependency lock.
- M3 — first reproducible build: non-release image, static validation and checksums.
- M4 — controlled test: independent backup, recovery/rollback validation and hardware test matrix.
- M5 — product integration: System UI, assistant service, widgets, Play/GMS decision and signed OS OTA.

No milestone is marked complete merely because documentation or a prototype exists.
