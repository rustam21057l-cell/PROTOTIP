# Pinned source candidates: Redmi 12 heat/fire

Research snapshot: 2026-12-19. These are pinned research candidates, not an approved build manifest.

## Variant identity

- The owner's reported model is `23053RN02Y`, the Redmi 12 4G NFC variant publicly associated with `heat`.
- Public model mapping distinguishes `heat` (NFC, `23053RN02Y`) from `fire` (non-NFC model numbers such as `23053RN02A`).
- The public LineageOS/crDroid source family uses the `fire` directory and product name. Some community ROM references say `fire/heat` can be used interchangeably, but that is not sufficient evidence for this exact device, panel, firmware or NFC configuration.
- Notably, the candidate fire tree contains NFC-related settings (`ro.hardware.nfc_nci=pn8xt`) and an HCE-SIM manifest, while its product makefile still hardcodes `PRODUCT_DEVICE := fire` and `PRODUCT_MODEL := 23053RN02A`. This is a useful lead, not proof of heat support.

## Candidate source stack: LineageOS 23.2 / Android 16

| Layer | Repository / branch | Pinned commit | Evidence | Status |
|---|---|---|---|---|
| Device tree | [mt6768-dev/android_device_xiaomi_fire](https://github.com/mt6768-dev/android_device_xiaomi_fire/tree/lineage-23.2) / `lineage-23.2` | `73abdb0f4aa1603f2907e215199fb72a0c7e0e00` | Has Android product files, BoardConfig, manifests, proprietary blob list, firmware list and extract script. Product is still named `fire`, model `23053RN02A`. | Candidate only |
| Kernel | [mt6768-dev/android_kernel_xiaomi_fire](https://github.com/mt6768-dev/android_kernel_xiaomi_fire/tree/lineage-23.2) / `lineage-23.2` | `9937de9f6e23641ffaae60b57fcaf7f5b610b202` | Kernel Makefile reports Linux `4.19.325`; tree uses `fire_defconfig`. | Candidate only; not the reported 6.6.58 kernel |
| Vendor blobs | [mt6768-dev/proprietary_vendor_xiaomi_fire](https://github.com/mt6768-dev/proprietary_vendor_xiaomi_fire/tree/lineage-23.2) / `lineage-23.2` | `70a3d97fac86a3696269808514f5d727798f7aa3` | Matching vendor package exists with generated Android.bp, BoardConfigVendor.mk and fire-vendor.mk. | Candidate only; fire-labelled |
| Device dependencies | `lineage.dependencies` in device tree | Included in device-tree commit above | Declares MediaTek vendor sepolicy, MediaTek hardware, Xiaomi hardware and kernel source. | Candidate only |
| Firmware baseline | `proprietary-firmware.txt` in device tree | Included in device-tree commit above | References `fire-user 14 UP1A.231005.007 V816.0.8.0.UMXMIXM` firmware components. | Not matched to owner's HyperOS 2 / Android 15 report |

### Kernel candidate with an explicit heat target

[1VicTim1/MoonLightKernel_xiaomi_heat_fire](https://github.com/1VicTim1/MoonLightKernel_xiaomi_heat_fire), branch `main`, commit `8f7daa2c82e226a8c426da17cdcf1cf40660a87f`:

- README describes Redmi 12 `fire/heat` and the build script exposes both `fire` and `heat` targets.
- Its Makefile reports Linux `4.19.325`, not Linux `6.6.58`.
- The pinned commit modifies panel drivers for `0a`, `0b`, `0c` and `0d` panel families. This does not identify which panel is installed in the owner's phone.
- The repository metadata reports license `Other / NOASSERTION`; no top-level LICENSE file was found in the inspected tree. Do not incorporate or redistribute it until the license is clarified.
- This is kernel source only. It does not replace a device tree, vendor blobs, firmware, recovery or a complete ROM manifest.

## Why this stack is not build-approved for the owner's phone

1. The source stack is labelled `fire`; the product makefile hardcodes model `23053RN02A`, not the owner's reported `23053RN02Y`.
2. The presence of NFC-related vendor properties is encouraging but does not prove that the complete product, secure element, NFC service, firmware and radio configuration are correct for `heat`.
3. Both inspected kernel trees report Linux `4.19.325`, while the owner's reported HyperOS 2 / Android 15 kernel is `6.6.58-android15-6.6`. These are not interchangeable kernel sources.
4. The device tree firmware list points to an older Android 14 / MIUI firmware baseline. A community ROM listing for heat also mentions an older firmware prerequisite. Do not infer compatibility with the current HyperOS 2 firmware.
5. The owner's exact panel, partition map, boot image layout and restore route remain unverified.

## Other community evidence

- [ROMDB heat entry](https://romdb.tel/device/xiaomi/heat) lists an unofficial LineageOS 22.1 Android 15 build for heat and describes fire/heat naming as interchangeable, with an older firmware prerequisite. Treat this as a lead, not a verified source manifest.
- [4PDA Redmi 12 custom-ROM thread](https://4pda.to/forum/index.php?showtopic=1081071&st=1400) lists Android 16 ROMs and repeatedly warns that display panel revisions matter. Its discussion also distinguishes the NFC heat variant from non-NFC fire.
- [Xiaomi kernel-source issue #40903](https://github.com/MiCode/Xiaomi_Kernel_OpenSource/issues/40903) documents the reported Android 15 / kernel 6.6.58 source gap for Redmi 12 heat/fire.

## Decision

A substantial, pinned `fire` source stack and a separate kernel project with an explicit `heat` target have now been found. They do **not** yet form a proven, compatible `heat` build set for `23053RN02Y` on HyperOS `2.0.205.0.VMXRUXM`.

Keep `prototip-os/device/sources.lock.json` empty and `build_enabled=false`. Do not create a ROM image by combining these repositories until the exact heat product mapping, panel, firmware baseline, kernel ABI, partitions and recovery/restore path are independently verified.

Status: `candidate_sources_pinned`; `heat_build_approved=false`; `flashable_artifacts_available=false`.


## Stronger candidate: crDroid 12.12 / Android 16 GKI stack

A newer, more complete source set has been found in the crDroid organization. The official crDroid device page lists Redmi 12 4G (`fire`), crDroid 12.12 / Android 16, build date 2026-09-29. The corresponding source revisions are pinned:

| Layer | Repository / branch | Commit | Findings |
|---|---|---|---|
| Device tree | [crdroidandroid/android_device_xiaomi_fire](https://github.com/crdroidandroid/android_device_xiaomi_fire/tree/16.0) / `16.0` | `fdd64c409913fe0bc8541b79e89e46f011a9d7a5` | Android 16 product tree; generic model name Redmi 12 4G; fingerprint references Android 15 / HyperOS `OS2.0.209.0.VMXMIXM`. |
| Kernel package | [crdroidandroid/android_device_xiaomi_fire-kernel](https://github.com/crdroidandroid/android_device_xiaomi_fire-kernel/tree/16.0) / `16.0` | `3ec6fc84a30c343821b7db3051e1cb51a8153b60` | Matching prebuilt kernel, DTB, DTBO, system_dlkm, vendor_dlkm and vendor_ramdisk modules. It is a prebuilt package, not kernel source. |
| Vendor blobs | [crdroidandroid/proprietary_vendor_xiaomi_fire](https://github.com/crdroidandroid/proprietary_vendor_xiaomi_fire/tree/16.0-gki) / `16.0-gki` | `7ccb402fd5c0dd947fc07cc2f93e333b21dbbd2c` | Matching GKI vendor tree; BoardConfigVendor and fire-vendor.mk present. |
| Device dependencies | `crdroid.dependencies` in device tree | Included above | Declares MediaTek vendor sepolicy, MediaTek hardware, Xiaomi hardware, the fire-kernel package and the vendor tree. |

NFC support is represented in several independent files in this candidate stack: the device makefile installs `init.vnd_fire.nfc.rc` and NFC packages; the vendor tree includes NXP NFC configuration files; the kernel package lists `nfc.ko`, `nxp_i2c.ko` and `p73.ko`. The kernel package's vendor ramdisk module list also includes panel drivers for the known M19A 0a/0b/0c/0d revisions. This is stronger evidence for a shared NFC-capable fire/heat family tree than the older source candidate above.

There is also a historical exact-model configuration: [redmi-fire-devs/android_device_xiaomi_fire](https://github.com/redmi-fire-devs/android_device_xiaomi_fire/tree/lineage-21), commit `f3050de18ab6556fbfe20daf345136df914217a7`, explicitly sets `PRODUCT_MODEL := 23053RN02Y` while keeping `PRODUCT_DEVICE := fire`. Its matching vendor tree is [redmi-fire-devs/proprietary_vendor_xiaomi_fire](https://github.com/redmi-fire-devs/proprietary_vendor_xiaomi_fire/tree/lineage-21), commit `bd73a5b83dbbfd287ac26bfebce524020583ce05`. That older LineageOS 21 tree is WIP and dated 2024, so it is evidence that the fire product can target model Y, not a current Android 16 build manifest.

### Remaining mismatches in the newer stack

- The crDroid product makefile uses generic `PRODUCT_MODEL := Redmi 12 4G` and `PRODUCT_DEVICE := fire`, not an explicit `23053RN02Y` model string. The older LineageOS 21 product file does explicitly name model Y.
- The crDroid kernel repository contains prebuilt binary images and modules; its exact kernel release string has not been independently read from the binary. Do not label it as the owner's `6.6.58` kernel without verification.
- The crDroid device tree's `proprietary-firmware.txt` labels its firmware blobs as sourced from Redmi Note 12S `OS2.0.212.0.VHZMIXM`, not the owner's Redmi 12 `VMXRUXM` package. This is a material mismatch that needs maintainer confirmation.
- The official crDroid install page describes a firmware prerequisite that does not line up cleanly with the Android 15 / HyperOS 2 fingerprint in the source tree. Treat the firmware baseline as unresolved.
- The user's exact panel revision, live board ID, boot layout and restore image remain unverified.
- A separate GKI source candidate, [lvd3767/android_kernel_xiaomi_fire_gki6.6-tigerkitty](https://github.com/lvd3767/android_kernel_xiaomi_fire_gki6.6-tigerkitty), is pinned at `641da2c8095e5308e4c81167a0218b6b6f91285e` and its Makefile reports Linux `6.6.143`. It is not proven to be the source of the crDroid prebuilt package or ABI-matched to the owner's `6.6.58` build.

### Updated decision

The project now has a much stronger Android 16 fire/heat-family ROM source candidate: device tree, dependency manifest, GKI kernel/DTB/DTBO/module package, vendor blobs, NFC configuration and multiple panel modules. Historical source explicitly targets model `23053RN02Y`. This is enough to plan a controlled source-based build experiment after the firmware and panel questions are resolved, but it is **not** enough to approve a flashable ROM for the owner's phone today.

Keep `sources.lock.json` empty and `build_enabled=false` until the exact panel and board identity are known and the firmware/kernel package is confirmed for model `23053RN02Y` on the owner's regional HyperOS build.


## Regional identity clarification

The owner's reported firmware `OS2.0.205.0.VMXRUXM` is catalogued as Redmi 12 `fire_ru_global` (Russia, Android 15). The exact model `23053RN02Y` is the NFC model in Xiaomi's own user guide. Historical device source also explicitly sets `PRODUCT_MODEL := 23053RN02Y` while using `PRODUCT_DEVICE := fire`. Therefore the source/product naming is not a simple one-to-one `heat` versus `fire` split: the same `fire` product family has been configured for the NFC model Y. Keep the live codename unverified until the phone's own product properties are read.

This supports using the current crDroid `fire` tree as the strongest source candidate, but it does not close the firmware gate: the candidate source's firmware list names Redmi Note 12S `OS2.0.212.0.VHZMIXM`, not Redmi 12 Russia `OS2.0.205.0.VMXRUXM`.


## Exact model-Y / heat variant properties in the pinned crDroid tree

Further inspection of the pinned device-tree commit `fdd64c409913fe0bc8541b79e89e46f011a9d7a5` found explicit variant property files:

- `configs/props/variants/odm/build_S98029AA1.prop`
- `configs/props/variants/odm/build_S98029BA1.prop`
- `configs/props/variants/vendor/build_S98029BA1.prop`

The ODM files identify `heat_global`, device `heat`, and model `23053RN02Y`. The vendor file identifies device `heat`, model `23053RN02Y`, and board `heat`. The comments say these identities came from Redmi 12 stock OS2.0.209.0.VMXMIXM.

This is direct source evidence for the exact NFC model variant within the otherwise fire-named crDroid tree. It materially strengthens the candidate and supersedes the earlier statement that the current source had no explicit model-Y mapping. It is still not live verification of the owner's board variant, panel, or complete firmware compatibility.

Firmware remains unresolved: the same tree's proprietary firmware list labels low-level blobs as Redmi Note 12S OS2.0.212.0.VHZMIXM, while these variant files cite Redmi 12 stock OS2.0.209.0.VMXMIXM. The owner reports Redmi 12 Russia OS2.0.205.0.VMXRUXM. No inspected maintainer note explains whether the blobs are intentionally shared or whether this regional/version difference is supported.
