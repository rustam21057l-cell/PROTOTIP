# Source audit: Redmi 12 NFC (heat)

Research snapshot: 2026-12-19. This document distinguishes public repository evidence from assumptions about the owner's individual handset.

## Target reported by owner
- Model: `23053RN02Y` (Redmi 12 4G NFC)
- Provisional codename: `heat` (not yet read from the phone)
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

## Device tree and vendor search

Searches for the exact public repository names `android_device_xiaomi_heat` and `android_vendor_xiaomi_heat` returned no matching repositories in the connected GitHub code search. This is not proof that no private, unindexed, renamed, or newly published source exists.

The public [crDroid Redmi 12 device tree](https://github.com/crdroidandroid/android_device_xiaomi_fire) explicitly identifies itself as codename `fire`. It must not be treated as a verified device tree for the NFC `heat` target. A matching vendor repository and a coherent dependency manifest for this exact target have not been identified.

## Kernel-source mismatch warning

A [Xiaomi kernel-source issue](https://github.com/MiCode/Xiaomi_Kernel_OpenSource/issues/40908) reports a Redmi 12 heat/fire Android 15 build using kernel 6.6.58 while the corresponding source was not available in the Xiaomi source index at the time of the report. This is a public issue report, not independent proof of the exact source state for the owner's build.

The Xiaomi source index lists an older `fire-t-oss` source release. It is not a verified source match for the reported Android 15 kernel.

## Evidence table

| Component | Finding | Decision |
|---|---|---|
| Kernel | Candidate project has separate heat target | Research only |
| Device tree | No exact heat tree found in this search | Missing |
| Vendor blobs | No matching heat vendor tree verified | Missing |
| Panel | Individual panel ID unknown | Must verify on device |
| Firmware/partitions | Exact compatibility unknown | Must verify |
| Complete ROM source set | Not established | Build blocked |

## Conclusion

A candidate kernel exists, but a complete, compatible and reproducible `heat` ROM source set has not been verified. No flashable image should be built from a mixture of `heat` and `fire` components. Do not unlock, flash, wipe, or downgrade based on this research.

Next safe evidence collection is read-only: exact product/device/board/panel/build properties and partition inventory, with serial numbers, IMEI and account identifiers redacted.

Status: `research_in_progress`; `flashable_artifacts_available=false`.
