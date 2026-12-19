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
