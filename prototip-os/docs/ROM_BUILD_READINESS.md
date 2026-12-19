# ROM build readiness matrix

This is an evidence ledger, not a claim that the device is supported. A row is complete only when a source, immutable revision, exact target match, and validation evidence are recorded.

| Requirement | Current status | Evidence required to close |
|---|---|---|
| Exact model | Reported: `23053RN02Y` | Read-only live property output from the phone |
| Device codename | Public mapping suggests NFC variant `heat` | Live `ro.product.device`, `ro.build.product`, vendor device properties |
| SoC | Reported: MediaTek Helio G88 | Live hardware properties and matching device configuration |
| Display panel | Unknown; candidate kernel trees contain several 0a/0b/0c/0d drivers | Exact panel identifier from this handset and matching driver/config |
| Android base | Reported Android 15 / HyperOS `2.0.205.0.VMXRUXM` | Exact compatible ROM base and firmware requirements |
| Kernel | Reported 6.6.58 Android 15; found candidate sources report 4.19.325 | Decide on a documented compatible kernel/firmware base; do not assume 4.19 and 6.6 are interchangeable |
| Device tree | Complete fire-labelled LineageOS 23.2 tree pinned at `73abdb0f4aa1603f2907e215199fb72a0c7e0e00`; product makefile targets fire / `23053RN02A` | Explicit heat product mapping and validation for NFC model `23053RN02Y` |
| Vendor blobs | Matching fire-labelled vendor tree pinned at `70a3d97fac86a3696269808514f5d727798f7aa3`; NFC-related properties are present | Confirm all NFC, radio, camera, sensor and board-specific blobs for heat |
| Kernel source | fire kernel tree pinned at `9937de9f6e23641ffaae60b57fcaf7f5b610b202`; MoonLightKernel heat/fire project pinned at `8f7daa2c82e226a8c426da17cdcf1cf40660a87f` | Resolve license, exact target, config, toolchain, ABI and matching firmware |
| Firmware baseline | Candidate device tree references older Android 14 / MIUI firmware components | Confirm a compatible baseline and exact required firmware package |
| Partition map | Not verified | Read-only partition inventory and matching image/slot layout |
| Recovery path | Not verified | Verified stock package, recovery route and independently checked restore files |
| GMS / Play | Not verified | Supported licensing/certification route for the chosen base |
| Build pipeline | Foundation CI exists; ROM build pipeline not created | Pinned manifest, toolchain, reproducible build instructions and ROM artifact checks |

## Current decision

**ROM build remains blocked.** A useful fire-labelled Android 16 source stack and a separate heat/fire kernel project have been found and pinned, but they do not establish an exact, compatible source set for the owner's NFC model and current HyperOS 2 / Android 15 / kernel 6.6.58 setup.

The candidate device tree's product makefile hardcodes `fire` and model `23053RN02A`. Although the tree includes NFC-related properties, that is not sufficient proof that the full product configuration supports `heat` / `23053RN02Y`. The candidate kernel sources report Linux `4.19.325`, unlike the reported running kernel `6.6.58`.

Do not create a flashable image from an unverified mixture of sources, and do not unlock, flash, wipe or downgrade the phone as part of this research.

## Work that can continue without the phone

- Compare pinned device/vendor/kernel sources and their licenses.
- Audit NFC, radio, camera, sensor, display and firmware configuration in the common tree.
- Search for explicit heat product definitions and maintainer-confirmed support.
- Prepare the ROM manifest and build environment only after the exact target and firmware base are established.
- Keep the work in source/documentation and non-destructive cloud builds.

## Evidence needed from the owner later

Use the read-only commands in `DEVICE_VERIFICATION.md`. Only model/product/device/build/kernel/panel identifiers are needed; redact serials, IMEI, account identifiers and other unique data. No bootloader unlock or destructive command is needed for this first verification.


## New Android 16 / GKI candidate evidence

A substantially more complete candidate is now pinned: crDroid device tree `fdd64c409913fe0bc8541b79e89e46f011a9d7a5`, kernel/DTB/DTBO/module package `3ec6fc84a30c343821b7db3051e1cb51a8153b60`, and vendor tree `7ccb402fd5c0dd947fc07cc2f93e333b21dbbd2c`. Its dependency manifest includes the MediaTek/Xiaomi hardware repositories, the kernel package and vendor blobs. The source includes NFC init/configuration, NXP NFC blobs/modules, and panel modules for M19A 0a/0b/0c/0d. A historical LineageOS 21 product makefile explicitly targets `23053RN02Y` while retaining product device `fire`.

This advances source discovery, but does not close the build gate. The current crDroid product model is generic; the kernel package is prebuilt and its exact release string is unverified; its firmware manifest names Redmi Note 12S `OS2.0.212.0.VHZMIXM`, not the owner's Redmi 12 `VMXRUXM`; and the exact panel/board ID are unknown. A separate GKI source candidate reports Linux `6.6.143`, not the owner's reported `6.6.58`, and is not proven to match the prebuilt kernel.

**Decision remains: no approved heat ROM build and no flashable artifact.** Keep `sources.lock.json` empty and `build_enabled=false` until the exact model/panel/board identity and firmware/kernel compatibility are confirmed.


## Regional identity check

The reported firmware version is catalogued as `fire_ru_global` for Redmi 12 Russia, Android 15. Xiaomi's user guide identifies model `23053RN02Y` as the NFC model, and a historical source tree explicitly configured that model under product device `fire`. This strengthens the case that the fire-family source tree can cover the NFC model. The exact live product/codename still must be read from the phone.

The crDroid candidate's firmware list still names Redmi Note 12S `OS2.0.212.0.VHZMIXM`, not the owner's Redmi 12 Russia `OS2.0.205.0.VMXRUXM`. Until maintainers or matching source metadata confirm this firmware reuse, the firmware/kernel compatibility row remains open and the build gate stays closed.


## Official crDroid install/firmware cross-check (2026-12-19)

The official crDroid 12 install page for Redmi 12 4G (fire) explicitly lists latest Android 14 firmware for Redmi 12 / POCO M6 Pro 4G (fire) as a pre-installation requirement. Its first-install procedure requires an unlocked bootloader and a factory reset / format-data step. This does not match the owner's reported Android 15 / HyperOS 2.0.205.0.VMXRUXM environment, and it means retaining installed apps/data cannot be promised for that install path.

Direct inspection of the crDroid 16.0 source files adds a separate provenance mismatch:
- proprietary-firmware.txt labels its unpinned firmware blobs as Redmi Note 12S OS2.0.212.0.VHZMIXM (missi-user).
- lineage_fire.mk sets PRODUCT_DEVICE := fire and PRODUCT_MODEL := Redmi 12 4G, while its build fingerprint references Redmi 12 fire_global OS2.0.209.0.VMXMIXM.

These are not the owner's Redmi 12 Russia VMXRUXM firmware. They may reflect maintainer-specific blob sourcing, but no evidence currently proves the firmware is interchangeable for this exact handset.

**Updated gate:** do not follow the crDroid install instructions on this phone, do not downgrade firmware, and do not unlock/format/flash. Build remains disabled until a firmware baseline explicitly compatible with model 23053RN02Y and the live panel/board identifiers is established.


## Exact model-Y variant evidence found

The pinned crDroid device tree is not merely generic fire-only metadata: its ODM and vendor variant property files explicitly map board `heat`, product `heat_global`, and model `23053RN02Y`. Their comments cite Redmi 12 stock OS2.0.209.0.VMXMIXM. This closes the **source-level model mapping** question for at least those listed variants, but not the live handset's exact board/panel identity or the firmware compatibility gate.

The firmware provenance question remains open because `proprietary-firmware.txt` labels several blobs as Redmi Note 12S OS2.0.212.0.VHZMIXM, while the variant properties cite Redmi 12 OS2.0.209.0.VMXMIXM and the owner reports OS2.0.205.0.VMXRUXM. Keep build disabled until the maintainer's intended firmware baseline is established.


## Compatibility re-check (2026-12-19, current public evidence)

New evidence improves the target mapping but does not clear the ROM build gate:

- The crDroid 16.0 device tree has ODM and vendor variant properties explicitly mapping heat, heat_global, and model 23053RN02Y. The source comments identify Redmi 12 stock OS2.0.209.0.VMXMIXM. This is direct source-level evidence for the NFC model variant.
- Public firmware catalog data identifies the owner's reported OS2.0.205.0.VMXRUXM as Redmi 12 Russia / fire_ru_global / Android 15. It also reports the Redmi 12 GKI kernel generation as 6.6.58 / android15-6.6 from OS2.0.201.0 onward. This is consistent with the owner's reported kernel family, but does not prove that the crDroid prebuilt kernel package is the same binary or has the same DTB/module ABI.
- The crDroid kernel repository contains prebuilt kernel, DTB, DTBO and module payloads, not a reproducible kernel source tree. Its kernel binary's exact release string has not been independently extracted in this audit.
- Firmware provenance remains contradictory: proprietary-firmware.txt labels firmware blobs as Redmi Note 12S OS2.0.212.0.VHZMIXM, while the product fingerprint and model-Y variant properties cite Redmi 12 global OS2.0.209.0.VMXMIXM, and the owner reports Redmi 12 Russia OS2.0.205.0.VMXRUXM.
- The official crDroid download page lists the Redmi 12 4G Android 16 build dated 2026-09-29 and marks the version outdated/no longer supported. Its official installation guide requires Android 14 firmware and a clean first install with format-data. This is not a validated installation route for the owner's current firmware and cannot preserve existing app data.

**Decision:** target-family/model mapping is now supported by source evidence; exact firmware + kernel-package + board/panel compatibility is still unproven. Do not build or publish a flashable image for the phone yet. Keep build_enabled=false and sources=[]. No unlock, downgrade, format or flash.


## BoardConfig and kernel payload audit (2026-12-19)

Direct inspection of the current crDroid BoardConfig shows an mt6768 arm64 A/B dynamic-partition target with boot header v3 and vendor_boot. It explicitly forces a prebuilt kernel, DTB and DTBO from a separate kernel payload repository; TARGET_KERNEL_SOURCE points to kernel-headers rather than a full kernel source tree. The kernel payload contains a 14.8 MB kernel file and 33.5 MB DTB image, plus system_dlkm/vendor_dlkm/vendor_ramdisk modules. Exact kernel release/KMI and binary DTB panel compatibility were not extracted, so the reported 6.6.58 version-family similarity is not enough to approve it.

The tree has NFC init/config and framework packages, but no live test of the handset's NFC controller. Panel variant config files exist for S98029AA1 and S98029BA1; the physical handset's installed panel cannot be identified from public source files. The BoardConfig partition map is a build definition, not proof of the phone's actual partition layout.

**Gate remains closed.** Do not generate a flashable ROM using this candidate until exact physical panel/board, firmware provenance, kernel KMI and live partition map are verified.


## New hard blockers from binary and BoardConfig audit

- Candidate kernel package binary release/KMI/vermagic/module ABI have not been decoded and matched to the stock `6.6.58-android15-8-g33c1ba9ffede-4k` report.
- Physical ODM panel/board variant is not known; source includes `S98029AA1` and `S98029BA1` profiles.
- Candidate firmware manifest names Redmi Note 12S `OS2.0.212.0.VHZMIXM`, while the product variant comments cite Redmi 12 Global `OS2.0.209.0.VMXMIXM` and the target handset reports Redmi 12 Russia `OS2.0.205.0.VMXRUXM`.
- BoardConfig AVB uses Android's test key. This is not a production-signed release.
- A/B and dynamic-partition declarations require comparison with the handset's actual partition metadata before any packaging.
- Public corroboration of exact model/build/kernel is a user report only, not a maintainer-certified ROM compatibility test.

Build remains blocked; no flashable artifact is approved or generated.


## Owner screenshot update (2026-12-19)

The supplied Settings screenshot directly confirms model `23053RN02Y`, MediaTek Helio G88, Android 15 build `AP3A.240905.015.A2`, HyperOS `OS2.0.205.0.VMXRUXM`, and security update `2026-09-01`. The Settings memory display is `8.0 + 4.0 GB`; the additional 4 GB is virtual memory and must not be counted as physical RAM.

The screenshot does not identify the live product codename, board/panel variant, kernel release, partition map, or boot-chain state. It therefore does not close the kernel, firmware, panel, or partition compatibility gates. No ROM build or phone modification is authorized by this evidence.


## Updated evidence gate — kernel/firmware and partition map (2026-12-19)

| Requirement | Updated status | Evidence still needed |
|---|---|---|
| Candidate kernel package | Prebuilt kernel/DTB/DTBO set identified in crDroid 16.0; exact release/KMI/module ABI unknown | Maintainer-published binary metadata or safe offline decode and ABI comparison |
| Kernel vs owner build | Owner confirms Android 15 `AP3A.240905.015.A2`; candidate kernel binary is not decoded | Exact running kernel release plus candidate kernel release, KMI, vermagic and DTB compatibility match |
| Low-level firmware provenance | Candidate manifest labels blobs as Redmi Note 12S `OS2.0.212.0.VHZMIXM`; ODM variant comments cite Redmi 12 Global `OS2.0.209.0.VMXMIXM`; owner has Russia `OS2.0.205.0.VMXRUXM` | Explicit maintainer confirmation or verified hashes for the exact Redmi 12 NFC Russia baseline |
| Candidate partition design | A/B + dynamic super; build constants and fstab inspected | Exact live handset GPT/by-name map and logical partition metadata |
| Super partition | Candidate declares 9,130,336,256 bytes; not handset-measured | Read-only actual capacity and group metadata for this exact unit |
| Boot/AVB chain | Candidate declares boot header v3, vendor_boot, vbmeta and test AVB keys | Live boot/vendor_boot/vbmeta arrangement and production signing compatibility; test keys are not release keys |

**Gate remains BLOCKED.** The source tree is useful for continued analysis but cannot yet be certified against the user's live phone. No image build or device modification is authorized by this evidence.
