# Source audit: Redmi 12 NFC (heat)

Research snapshot: 2026-12-19. This document distinguishes public repository evidence from assumptions about the owner's individual handset.

## Target reported by owner
- Model: `23053RN02Y` (Redmi 12 4G NFC)
- Provisional codename: `heat` (supported by public model/codename references, but not yet read from the phone's live properties)
- Reported platform: MediaTek Helio G88 / MT6769H family
- Reported software: Android 15, HyperOS `2.0.205.0.VMXRUXM`
- Reported kernel: 6.6.58

## Candidate kernel

[MoonLightKernel_xiaomi_heat_fire](https://github.com/1VicTim1/MoonLightKernel_xiaomi_heat_fire) documents a MediaTek arm64 kernel build and separate `fire` and `heat` targets. Its README says it packages a kernel in an AnyKernel3 archive. This is a kernel project, not a complete ROM, device tree, vendor tree, or recovery package.

Open questions before this kernel can be considered for any future ROM build:
- exact commit/tag and source license;
- whether its `heat` target matches the exact current Android 15 / 6.6.58 kernel ABI and firmware;
- exact panel revision and corresponding driver/configuration;
- required modules, DTBO, vendor_boot and firmware dependencies;
- reproducible build and maintainer validation for model 23053RN02Y.

No kernel archive is approved for installation.

## Device tree, vendor, and ROM search

- Searches for the exact public repository names `android_device_xiaomi_heat` and `android_vendor_xiaomi_heat` did not identify a complete matching source pair.
- The public [crDroid Redmi 12 device tree](https://github.com/crdroidandroid/android_device_xiaomi_fire) and the [TeamWin Redmi 12 recovery tree](https://github.com/TeamWin/android_device_xiaomi_fire) explicitly identify themselves as `fire`. They are not accepted as proof of support for this NFC `heat` target.
- Public ROM indexes list an unofficial LineageOS 22.1 build for Redmi 12 and say that `fire/heat` are sometimes used interchangeably. This is a community listing, not a source manifest or proof that this exact handset, panel, firmware, and partition layout are supported.
- Community posts mention at least two panel identifiers for some Redmi 12 builds: `dsi_panel_m19a_36_02_0a_dsc_vdo` and `dsi_panel_m19a_42_03_0b_dsc_vdo`. These are leads for later read-only verification only; neither identifier has been observed on the owner's phone.
- A matching vendor repository and a coherent, immutable dependency manifest for this exact target have not been identified.

## Kernel-source mismatch warning

A [Xiaomi kernel-source issue #40903](https://github.com/MiCode/Xiaomi_Kernel_OpenSource/issues/40903) reports a Redmi 12 heat/fire Android 15 build using kernel 6.6.58 while the corresponding source was not available in the Xiaomi source index at the time of the report. This is a public issue report, not independent proof of the exact source state for the owner's build.

The Xiaomi source index lists an older `fire-t-oss` source release. It is not a verified source match for the reported Android 15 kernel.

## Evidence table

| Component | Finding | Decision |
|---|---|---|
| Kernel | Candidate project has separate heat target | Research only |
| Device tree | fire trees and community ROM references exist; exact heat tree not verified | Missing |
| Vendor blobs | No matching heat vendor tree verified | Missing |
| Panel | Community references list multiple IDs; owner's panel unknown | Must verify on device |
| Firmware/partitions | Exact compatibility unknown | Must verify |
| Complete ROM source set | Not established | Build blocked |

## Conclusion

A candidate kernel and community ROM references exist, but a complete, compatible and reproducible `heat` ROM source set has not been verified. No flashable image should be built from a mixture of `heat` and `fire` components. Do not unlock, flash, wipe, or downgrade based on this research.

Next safe evidence collection is read-only: exact product/device/board/panel/build properties and partition inventory, with serial numbers, IMEI and account identifiers redacted.

Status: `research_in_progress`; `flashable_artifacts_available=false`.
