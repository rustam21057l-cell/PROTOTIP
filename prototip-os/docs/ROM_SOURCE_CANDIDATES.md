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
