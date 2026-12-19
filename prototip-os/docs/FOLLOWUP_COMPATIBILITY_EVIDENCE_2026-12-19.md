# PROTOTIP OS — follow-up compatibility evidence

Snapshot: 2026-12-19. This note records additional public evidence gathered after the owner screenshot. It does not authorize a ROM build or device modification.

## Kernel / firmware gate

- The Android kernel lifetime metadata maintained in the crDroid source organization lists `6.6.58` as a release in the `android15-6.6` GKI branch. This makes the owner's reported `6.6.58-android15` string plausible for the Android 15 GKI family.
- This is only a kernel-family/version reference. It does **not** identify the kernel binary packaged in crDroid's `fire-kernel` repository, nor prove matching KMI, symbol list, config, DTB/DTBO, module vermagic, or module ABI.
- GitHub code search of the pinned prebuilt-kernel repository for `6.6.58`, `uname -r`, `KERNEL_VERSION`, and the ODM variant identifier returned no indexed text matches. Binary metadata remains unavailable through the repository text interface.
- The owner firmware remains `OS2.0.205.0.VMXRUXM` (Russia / Android 15). The candidate device tree's firmware manifest still labels low-level firmware as Redmi Note 12S `OS2.0.212.0.VHZMIXM`, while its variant comments cite Redmi 12 Global `OS2.0.209.0.VMXMIXM`. No primary maintainer statement or verified hash comparison was found to resolve this provenance conflict.

**Result:** Android 15 / 6.6.58 family consistency is corroborated, but candidate binary and firmware compatibility are not proven. Gate remains BLOCKED.

## Partition-layout gate

- Team Win's Redmi 12 device page explicitly states that the `fire` device uses dynamic partitions. It describes the stock `super` partition as containing logical partitions. This is independent confirmation of the broad dynamic-partition design for the Redmi 12 family.
- FindMyROM's Redmi 12 device index explicitly lists model `23053RN02Y` among the device's supported hardware model numbers and indexes the exact Russia package `OS2.0.205.0.VMXRUXM` as Android 15.
- The same index exposes a partition-inspection entry for that Russia package, but its package-extractor page could not be retrieved during this audit. No extracted GPT, by-name inventory, exact partition byte sizes, slot metadata, or logical-partition group metadata was therefore available.
- The TWRP page is family-level `fire` evidence, not a per-unit readout. The candidate ROM's BoardConfig sizes remain build assumptions and must not be substituted for the live phone's actual partition metadata.

**Result:** Dynamic partitions are corroborated at device-family level and the exact model/region firmware package is indexed. The exact live partition map for this handset remains UNVERIFIED. Gate remains BLOCKED.

## Build and safety decision

- Do not infer the physical phone's GPT from a ROM BoardConfig or a family-level recovery page.
- Do not mix the candidate's Note 12S-labelled firmware with the owner's Redmi 12 Russia build.
- Do not produce or advertise a flashable image until kernel binary ABI, firmware provenance, and actual partition metadata are independently matched.
- No unlock, wipe, downgrade, flash, root, or boot-chain operation was performed.
- No full Android ROM build was started; no flashable artifact exists.

## Sources

- crDroid Android kernel lifetime metadata: https://github.com/crdroidandroid/android_kernel_configs/blob/16.0/kernel-lifetimes.xml
- Team Win Redmi 12 device page: https://test.twrp.me/xiaomi/xiaomiredmi12.html
- FindMyROM Redmi 12 device and Russia firmware index: https://findmyrom.com/devices/fire
- Candidate crDroid kernel package: https://github.com/crdroidandroid/android_device_xiaomi_fire-kernel/tree/16.0
- Candidate crDroid device tree: https://github.com/crdroidandroid/android_device_xiaomi_fire/tree/16.0
- Owner firmware record: https://xmfirmwareupdater.com/hyperos/fire/stable/OS2.0.205.0.VMXRUXM/
