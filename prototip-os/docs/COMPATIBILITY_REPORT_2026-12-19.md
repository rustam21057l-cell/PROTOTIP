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

## Additional source-level audit (2026-12-19)

The current crDroid BoardConfig and device makefiles were inspected directly:

- The target is configured as MediaTek platform mt6768, arm64, Android 16 device tree, A/B OTA, dynamic partitions, boot header v3, vendor_boot ramdisk, and a 64 MiB vendor_boot partition. These are candidate build assumptions, not verified live partition facts for the owner's phone.
- The build explicitly forces a prebuilt kernel, DTB and DTBO from device/xiaomi/fire-kernel. TARGET_KERNEL_SOURCE points only at the kernel-headers subdirectory; this is not a full kernel source build. The prebuilt package's kernel binary is about 14.8 MB and its DTB image about 33.5 MB. Binary release string and KMI could not be inspected through the text-only repository interface, so no ABI match is claimed.
- The product includes an NFC init rc and NFC framework packages, and the variant config maps model 23053RN02Y. This is source-level NFC support, not proof that the phone's exact NXP controller, wiring and board revision are supported at runtime.
- The tree defines OTA partitions and dynamic partition sizes, but the live handset partition map has not been read. Do not copy these values into a flashing plan without device verification.
- The device tree's README describes the Redmi 12 platform and screen dimensions, but it does not identify the physical panel vendor/revision fitted to this handset. Panel IDs S98029AA1/S98029BA1 appear as separate variant config filenames; which one belongs to this phone is unknown.

## Status of requested five tasks

1. Physical board/panel verification: blocked on read-only data from the actual handset. The repository cannot infer the installed panel SKU.
2. Kernel compatibility: partially audited. Candidate uses prebuilt GKI payloads; exact release/KMI/config/DTB match is not proven.
3. Firmware conflict: narrowed but unresolved. Owner firmware is fire_ru_global Android 15; candidate tree's fingerprint is fire global OS2.0.209.0.VMXMIXM and proprietary low-level firmware manifest cites Redmi Note 12S OS2.0.212.0.VHZMIXM. No safe cross-region/other-device equivalence has been established.
4. Reproducible source lock/cloud ROM build: not approved. Source lock remains intentionally empty. GitHub-hosted standard runners are not a credible full AOSP ROM build environment for this target due to storage/RAM/time requirements; no full ROM build job was started.
5. Image inspection: impossible until a ROM image exists. No image, checksum or flashable package has been generated.

The current safe deliverable is the source audit and a fail-closed build gate. No phone was modified.


## Additional binary-package audit (2026-12-19)

A direct file-level inspection of the pinned crDroid device tree and kernel package confirms:

- `BoardConfig.mk` forces a prebuilt kernel and selects separate `kernel`, `dtb.img`, and `dtbo.img` payloads. Its `TARGET_KERNEL_SOURCE` points to `kernel-headers`, not a complete Linux kernel source tree.
- The pinned kernel package commit is `3ec6fc84a30c343821b7db3051e1cb51a8153b60`. GitHub reports the kernel binary blob as 14,809,218 bytes, DTB as 33,460,160 bytes, and DTBO as 106,816 bytes. The text interface exposes blob metadata, not decoded kernel ELF/image metadata; exact `uname -r`, KMI, vermagic and module ABI remain unverified.
- The package contains system_dlkm, vendor_dlkm and vendor_ramdisk modules. Its 2026-09-28 commit reorders `xm_chg_dfs.ko` in normal and recovery module-load lists.
- ODM variant files `build_S98029AA1.prop` and `build_S98029BA1.prop` both map `heat`, `heat_global`, and model `23053RN02Y`; the vendor `S98029BA1` profile also sets board `heat`. These are source variants, not proof of which panel/board is installed in the physical phone.
- The BoardConfig defines A/B OTA, dynamic partitions, boot header v3 and vendor_boot settings. Those are ROM build declarations only; the phone's live partition map remains unknown.

## Build and artifact status

A complete Android ROM build was not started. The candidate source set is not approved because firmware provenance, binary kernel ABI and physical panel/board remain unresolved. The existing GitHub Actions workflow is a lightweight foundation validator, not a full AOSP ROM builder. No flashable image, checksum or install package exists. The safe gate remains closed.


## Additional public-device and build-config evidence (2026-12-19)

### Exact stock build/kernel corroboration
A public device report for model `23053RN02Y` / codename `heat` records Android 15 build `AP3A.240905.015.A2`, HyperOS `2.0.205.0.VMXRUXM`, and kernel `6.6.58-android15-8-g33c1ba9ffede-4k`. The report is explicitly labeled **User Reported**, not maintainer verified. It corroborates the user's stated software identity but does not reveal the physical panel/board variant or certify any custom ROM compatibility. Source: https://github.com/fynks/awesome-temporary-root/issues/27

### Build configuration risks found
The candidate crDroid BoardConfig declares:
- A/B OTA partitions including boot, dtbo, system, vendor_boot, vendor_dlkm, vbmeta and related partitions.
- Dynamic partition group size of 9,126,146,? bytes (the literal configured values must be compared with the handset's actual super partition metadata before any image is packaged).
- Boot header v3, 4 KB kernel pages, vendor_boot, and a 64 MiB vendor_boot size.
- AVB enabled with the repository's Android test key at `external/avb/test/data/testkey_rsa4096.pem` and rollback index values set to 1.
- The target OTA assert device is `fire`.

These are build-tree declarations, not proof that the owner's live partition table, rollback indexes, AVB state, or boot chain match. Test-key AVB configuration is not a production signing arrangement and must not be presented as a ready-to-install release.

### Firmware source remains a hard blocker
The candidate `proprietary-firmware.txt` labels its seven low-level firmware blobs as Redmi Note 12S `OS2.0.212.0.VHZMIXM`. The tree's ODM properties cite Redmi 12 Global `OS2.0.209.0.VMXMIXM`; the owner's stock firmware is Redmi 12 Russia `OS2.0.205.0.VMXRUXM`. No primary maintainer evidence located in this audit establishes that these firmware packages are interchangeable.

### Updated decision
- Exact model and software build corroborated by an independent **user report**: yes, with that evidence limitation.
- Physical panel / board variant: still unknown.
- Candidate kernel KMI family: Android 15 6.6 is consistent with the stock kernel's reported family, but candidate binary's exact release, KMI symbol list, vermagic and module ABI are not decoded/verified.
- Partition/AVB compatibility: not verified; test signing key is present in candidate config.
- Firmware compatibility: unresolved.
- Full ROM build and image validation: not performed.
- Build/flash approval: no.


## Owner screenshot evidence (2026-12-19)

A Settings screenshot supplied by the owner confirms the handset's displayed model `23053RN02Y`, MediaTek Helio G88, Android 15 / `AP3A.240905.015.A2`, HyperOS `OS2.0.205.0.VMXRUXM`, and Android security update `2026-09-01`. Settings displays `8.0 + 4.0 GB`; the extra 4 GB is virtual memory, not additional physical RAM.

This is direct handset-screen evidence for the displayed identity/software values. It does not expose the live product codename, physical board/panel variant, running kernel release, partition layout, or AVB/bootloader state. Accordingly, the source-level model mapping is strengthened, but exact hardware/firmware/kernel compatibility remains unresolved and no ROM image has been built.


## Follow-up findings: kernel, firmware and partitions (2026-12-19)

### Kernel and firmware (item 2)
- Current crDroid 16.0 BoardConfig for `fire` explicitly forces prebuilt kernel, DTB and DTBO payloads. Its `TARGET_KERNEL_SOURCE` is only a kernel-headers path, not full kernel source.
- The candidate firmware manifest labels the low-level `gz`, `lk`, `md1img`, `scp`, `spmfw`, `sspm`, and `tee` blobs as Redmi Note 12S `OS2.0.212.0.VHZMIXM`.
- Its ODM variant property comments identify Redmi 12 Global `OS2.0.209.0.VMXMIXM`, while the owner screenshot confirms Redmi 12 Russia `OS2.0.205.0.VMXRUXM` and Android 15 build `AP3A.240905.015.A2`.
- These sources do not prove the candidate's firmware blobs are interchangeable with the user's regional build. Binary kernel release, KMI, vermagic, DTB board selection and module ABI are also not verified. **Status: BLOCKED.**

### Partition layout (item 3)
- Candidate BoardConfig declares A/B OTA and logical dynamic partitions, with super size 9,130,336,256 bytes and dynamic group size 9,126,141,952 bytes; it also declares vendor_boot size 67,108,864 bytes.
- Candidate fstab expects slot-selected logical system/system_ext/product/vendor and DLKM partitions, plus named physical boot, vendor_boot, vbmeta, dtbo and MediaTek firmware partitions.
- These values describe what the candidate ROM build expects. They do not prove the live phone has the same GPT, slot state, partition sizes, logical-partition metadata or boot-chain configuration. The Settings screenshot cannot expose those facts.
- No exact stock scatter/GPT dump or authoritative partition map for this handset and this precise Russia build was verified in this pass. **Status: BLOCKED.**

### Decision

Items 2 and 3 have been researched and documented, but neither is closed. No ROM image, flash package or installation procedure should be produced from these assumptions. The safe next step is obtaining read-only device-side evidence through a controlled diagnostic process; no unlocking, wiping, flashing, downgrade or boot-chain changes are part of this audit.


## Six-gate audit consolidation (2026-12-19)

See [SIX_GATE_AUDIT_2026-12-19.md](SIX_GATE_AUDIT_2026-12-19.md) for the full six-item status table.

New findings:
- The exact Russia stock record identifies `fire_ru_global`, Android 15, kernel `6.6.58-android15-8-g33c1ba9ffede-4k`, and publishes a matching 6.6.58 kernel config. This validates the reported stock kernel family, not the separate crDroid prebuilt kernel binary.
- The same stock record publishes Recovery MD5 `aa007f016d85914d3935c41501cd501c` and Fastboot MD5 `421eed5cda976b7b447c03b2826e28ed`. These are package references only; the archives were not downloaded or tested, so a working restore route is not claimed.
- Xiaomi's official Redmi 12 guide identifies model 23053RN02Y and NFC. Repair-part listings show a shared M19A service display across several Redmi 12 models, including Y, but cannot identify the panel fitted to this handset.
- Device-tree files expose Apache-2.0 SPDX identifiers. The prebuilt kernel package and proprietary vendor blobs do not have redistribution permissions established by this audit.
- Naming is now recorded explicitly: `heat/heat_global` is present in variant properties, while the Russia stock package is named `fire_ru_global` and its fingerprint contains `fire`. Live product property is still unobserved.

**Final decision unchanged:** the six checks are partially researched, not fully passed. The source lock stays empty, build remains disabled, and no flashable image exists.
