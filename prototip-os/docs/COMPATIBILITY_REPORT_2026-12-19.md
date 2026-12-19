# PROTOTIP OS compatibility report — 2026-12-19

## Target
- Reported handset: Redmi 12 4G NFC, model 23053RN02Y
- Reported firmware: Android 15 / HyperOS OS2.0.205.0.VMXRUXM
- Reported kernel: 6.6.58-android15-8-g33c1ba9ffede-4k
- Candidate family: heat variant in the fire-named crDroid source family

## Confirmed from source/public records
1. The crDroid 16.0 device tree contains ODM and vendor property files that explicitly identify heat, heat_global, and 23053RN02Y. The comments cite Redmi 12 stock OS2.0.209.0.VMXMIXM.
2. Public firmware records identify OS2.0.205.0.VMXRUXM as Redmi 12 Russia / fire_ru_global / Android 15.
3. Public Redmi 12 firmware records report the Android 15 GKI family as kernel 6.6.58 / android15-6.6 from OS2.0.201.0 onward. This is consistent with the owner's reported kernel family, but not a binary match proof.
4. The crDroid kernel repository contains prebuilt kernel, DTB, DTBO and module payloads. It is not the kernel source tree, and the exact release string/configuration was not independently verified in this pass.
5. Official crDroid metadata lists Android 16 build 12.12 for Redmi 12 4G, dated 2026-09-29, and marks it outdated/no longer supported.

## Blocking incompatibilities / unknowns
- Firmware provenance conflicts: crDroid's proprietary-firmware.txt labels low-level blobs as Redmi Note 12S OS2.0.212.0.VHZMIXM; its product fingerprint cites Redmi 12 Global OS2.0.209.0.VMXMIXM; the owner has Redmi 12 Russia OS2.0.205.0.VMXRUXM.
- The official crDroid install guide requires Android 14 firmware and a clean first install with format-data. It is not an approved route for the current Android 15 Russia build and cannot preserve existing app data.
- The physical phone's live board, panel revision, partition map and exact boot/vendor_boot arrangement are not yet verified.
- The prebuilt kernel's exact release, KMI, DTB/DTBO compatibility and module ABI have not been independently matched to this handset.

## Build/image decision
- Source research: advanced; exact model-Y mapping found.
- Compatibility: not fully verified.
- Reproducible ROM build: not started.
- Flashable PROTOTIP OS image: does not exist.
- sources.lock.json: remains empty; build_enabled=false.
- Device operations: none. No unlock, wipe, downgrade, flash or format was performed.

## Next technical gates
1. Verify live read-only model/product/board/panel/kernel properties from the phone.
2. Resolve the firmware provenance mismatch with maintainer evidence or matching firmware metadata.
3. Inspect the prebuilt kernel's release/config/DTB and module ABI against the target firmware.
4. Pin an exact, licensed source set and only then run a non-release cloud build.
5. Inspect image metadata and checksums; do not install until recovery and restore are independently validated.

## References
- https://github.com/crdroidandroid/android_device_xiaomi_fire/tree/16.0
- https://github.com/crdroidandroid/android_device_xiaomi_fire-kernel/tree/16.0
- https://github.com/crdroidandroid/proprietary_vendor_xiaomi_fire/tree/16.0-gki
- https://crdroid.net/fire/12
- https://crdroid.net/fire/12/install
- https://xmfirmwareupdater.com/firmware/fire/
