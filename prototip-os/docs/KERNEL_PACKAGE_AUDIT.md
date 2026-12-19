# Kernel package audit — Redmi 12 heat / fire

Snapshot: 2026-12-19. This is a static repository audit, not a handset compatibility certification.

## Candidate package

- Repository: https://github.com/crdroidandroid/android_device_xiaomi_fire-kernel
- Branch: `16.0`
- Pinned commit: `3ec6fc84a30c343821b7db3051e1cb51a8153b60`
- Device-tree BoardConfig selects `TARGET_FORCE_PREBUILT_KERNEL := true`, `kernel`, `dtb.img`, and `dtbo.img`.
- Kernel payload blob SHA: `031830fc75612ead5a77e170612493febf834ce0`, size 14,809,218 bytes.
- DTB payload blob SHA: `77caeb7fcfb1a4f60adacfaf2e86a64de6ff4980`, size 33,460,160 bytes.
- DTBO payload blob SHA: `c86c669855178b5bf225250b6f4fc1f7db7549fc`, size 106,816 bytes.
- The package contains system_dlkm, vendor_dlkm, and vendor_ramdisk module sets.
- The commit dated 2026-09-28 changes the load order of `xm_chg_dfs.ko` in normal and recovery vendor ramdisk module lists.

## What this establishes

1. The crDroid device tree is wired to consume a prebuilt kernel/DTB/DTBO package rather than build a full kernel from source.
2. The package is a concrete, pinned set of binary artifacts, not just an empty kernel placeholder.
3. Its module packaging and load lists can be inspected at source level.
4. The device tree's `TARGET_KERNEL_SOURCE` points at a kernel-headers directory, not a complete Linux kernel source tree.

## What it does not establish

- The exact `uname -r` release string inside the kernel binary.
- The kernel KMI / symbol version and vermagic of every module.
- Whether its DTB/DTBO board and panel selection match this particular Redmi 12 NFC handset.
- Whether its low-level firmware dependencies match Russia firmware `OS2.0.205.0.VMXRUXM`.
- Whether the kernel boots, NFC works, or radio/camera/sensors work on this exact handset.

GitHub's text-file interface returns binary blob metadata but not a decoded kernel image. Without extracting and inspecting the actual binary in a controlled build environment, a 6.6.58 match cannot honestly be claimed.

## Board and panel evidence

The device tree has two ODM variant property files:
- `build_S98029AA1.prop`
- `build_S98029BA1.prop`

Both identify `heat`, `heat_global`, and model `23053RN02Y`, with comments referencing Redmi 12 stock `OS2.0.209.0.VMXMIXM`. A vendor property file for `S98029BA1` also sets `ro.product.board=heat`.

These files prove that two variant profiles are represented in the source tree. They do not tell us which panel/board is installed in the owner's physical phone.

## Firmware provenance conflict

The device tree's `proprietary-firmware.txt` explicitly labels its firmware blobs as Redmi Note 12S `OS2.0.212.0.VHZMIXM`. Its product makefile fingerprint instead points to Redmi 12 Global `OS2.0.209.0.VMXMIXM`. The owner's reported firmware is Redmi 12 Russia `OS2.0.205.0.VMXRUXM`.

No maintainer documentation found in this audit proves that these three firmware identities are interchangeable for model `23053RN02Y`. The firmware gate remains closed.

## Build decision

- Candidate package pinned and statically audited: yes.
- Kernel binary release/KMI verified: no.
- Exact handset panel/board matched: no.
- Russia firmware provenance resolved: no.
- Approved ROM build: no.
- Flashable image generated: no.

Do not turn this candidate into a flashable package or use its kernel/DTB/DTBO on the phone until the missing checks are completed.


## Follow-up audit: current crDroid 16.0 candidate (2026-12-19)

Re-read the live public source files through the GitHub connector:
- Device tree: `crdroidandroid/android_device_xiaomi_fire`, branch `16.0`.
- Kernel package dependency: `crdroidandroid/android_device_xiaomi_fire-kernel`, branch `16.0`.
- BoardConfig selects `TARGET_FORCE_PREBUILT_KERNEL := true`, `TARGET_PREBUILT_KERNEL`, `TARGET_PREBUILT_DTB`, and `BOARD_PREBUILT_DTBOIMAGE`. `TARGET_KERNEL_SOURCE` points to `kernel-headers`; this is not a full kernel source tree.
- BoardConfig target platform is `mt6768`; boot header v3; page size 4096; vendor_boot partition size declaration 67,108,864 bytes.
- Declared A/B OTA partition set includes boot, dtbo, system, odm_dlkm, system_dlkm, system_ext, product, vendor, vendor_boot, vendor_dlkm, vbmeta, vbmeta_system, vbmeta_vendor.
- Declared super size: 9,130,336,256 bytes. Declared dynamic group size: 9,126,141,952 bytes. These are build constants, not measured handset partition capacities.
- The source fstab expects logical slot-selected system/system_ext/product/vendor and DLKM partitions, plus physical by-name partitions including boot, vendor_boot, vbmeta, dtbo, modem and multiple MediaTek firmware partitions. This is the candidate ROM's mount configuration, not proof the user's live GPT matches it.
- The candidate uses test AVB keys from the Android source tree. This is not a production signing configuration and does not establish compatibility with the handset's current verified-boot chain.

## Kernel/firmware comparison

The owner screenshot confirms Android 15 build `AP3A.240905.015.A2` and Russia firmware `OS2.0.205.0.VMXRUXM`. The candidate `proprietary-firmware.txt` explicitly labels its seven low-level firmware blobs as Redmi Note 12S `OS2.0.212.0.VHZMIXM`. The device-tree variant property comments separately cite Redmi 12 Global `OS2.0.209.0.VMXMIXM`. These provenance labels conflict with the owner's Russia package. They may reflect shared MediaTek platform blobs, but no authoritative compatibility declaration or checksum match was found. Treat the candidate low-level firmware set as **unverified and blocking**.

The kernel image, DTB, DTBO and module payloads are binary artifacts. The repository text interface supplies blob hashes and sizes but not a decoded `uname -r`, KMI, vermagic, kernel config, or module ABI report. Thus the reported handset kernel family `6.6.58-android15-8-g33c1ba9ffede-4k` cannot be declared matched to this candidate. No kernel boot test or NFC/radio peripheral validation exists for this exact handset.

## Conclusion

Candidate is structurally useful for source analysis, but not yet safe to build into a device image for this handset. Do not mix the candidate's Note 12S-labelled firmware, test AVB keys, or declared partition sizes into a release image without maintainer-confirmed provenance and device-side read-only evidence.
