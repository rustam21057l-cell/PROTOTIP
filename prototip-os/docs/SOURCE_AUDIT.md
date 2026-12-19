# Source audit: Redmi 12 NFC (heat)

Research snapshot: 2026-12-19. This document distinguishes public repository evidence from assumptions about the owner's individual handset.

## Target reported by owner
- Model: `23053RN02Y` (Redmi 12 4G NFC)
- Provisional codename: `heat` (public model mapping supports this; live phone properties have not been checked)
- Reported platform: MediaTek Helio G88 / MT6769H family
- Reported software: Android 15, HyperOS `2.0.205.0.VMXRUXM`
- Reported kernel: `6.6.58-android15-8-g33c1ba9ffede-4k`

## Important variant distinction

Public model mappings and community device discussions distinguish:
- `heat`: Redmi 12 4G NFC, model `23053RN02Y`
- `fire`: Redmi 12 4G non-NFC variants, including `23053RN02A`, `23053RN02I`, and `23053RN02L`

The exact codename must still be confirmed from the owner's live device properties. A shared product family name is not enough to prove that a ROM product, NFC stack, panel driver or firmware is compatible.

## Newly found pinned source candidates

A coherent public **fire-labelled** LineageOS 23.2 source stack now exists:

- Device tree: [mt6768-dev/android_device_xiaomi_fire](https://github.com/mt6768-dev/android_device_xiaomi_fire/tree/lineage-23.2), commit `73abdb0f4aa1603f2907e215199fb72a0c7e0e00`.
- Kernel: [mt6768-dev/android_kernel_xiaomi_fire](https://github.com/mt6768-dev/android_kernel_xiaomi_fire/tree/lineage-23.2), commit `9937de9f6e23641ffaae60b57fcaf7f5b610b202`.
- Vendor blobs: [mt6768-dev/proprietary_vendor_xiaomi_fire](https://github.com/mt6768-dev/proprietary_vendor_xiaomi_fire/tree/lineage-23.2), commit `70a3d97fac86a3696269808514f5d727798f7aa3`.

The device tree's `lineage.dependencies` declares MediaTek vendor sepolicy, MediaTek hardware, Xiaomi hardware and the kernel. The vendor repository has the matching generated build files. The device tree also includes proprietary-file extraction metadata and a firmware list.

However, this stack is not a verified heat target:
- `lineage_fire.mk` sets `PRODUCT_DEVICE := fire` and `PRODUCT_MODEL := 23053RN02A`.
- The tree's `vendor.prop` contains `ro.hardware.nfc_nci=pn8xt` and its board configuration declares an HCE-SIM manifest. This is encouraging evidence that NFC-related support exists in the common tree, but it does not prove complete support for the owner's NFC model.
- The device tree firmware list refers to `fire-user 14 UP1A.231005.007 V816.0.8.0.UMXMIXM`, an older firmware baseline.
- The pinned kernel tree's Makefile reports Linux `4.19.325`, not the owner's reported `6.6.58`.

A separate [MoonLightKernel_xiaomi_heat_fire](https://github.com/1VicTim1/MoonLightKernel_xiaomi_heat_fire) project explicitly documents both `heat` and `fire` build targets. Its inspected commit is `8f7daa2c82e226a8c426da17cdcf1cf40660a87f`; its Makefile also reports Linux `4.19.325`. The commit touches several panel drivers (0a/0b/0c/0d). Repository metadata reports `Other / NOASSERTION`, and no top-level LICENSE file was found. It is not approved for reuse or redistribution until licensing and exact target compatibility are resolved.

Detailed pins and limitations are recorded in [ROM_SOURCE_CANDIDATES.md](ROM_SOURCE_CANDIDATES.md).

## Current kernel-source gap

[Xiaomi kernel-source issue #40903](https://github.com/MiCode/Xiaomi_Kernel_OpenSource/issues/40903) reports that Redmi 12 heat/fire Android 15 firmware using kernel 6.6.58 did not have a corresponding source drop in Xiaomi's public source index at the time of the report. The Xiaomi source index lists an older `fire-t-oss` source release, not a verified match for the owner's reported kernel.

## Community ROM evidence

- [ROMDB's heat entry](https://romdb.tel/device/xiaomi/heat) lists an unofficial LineageOS 22.1 Android 15 build for heat and describes fire/heat naming as interchangeable. It also notes an older firmware prerequisite. This is a community index, not proof of compatibility for this exact handset.
- [4PDA's Redmi 12 custom-ROM thread](https://4pda.to/forum/index.php?showtopic=1081071&st=1400) lists Android 16 ROMs and warns that panel revisions matter. Community posts distinguish NFC heat from non-NFC fire.
- Panel identifiers mentioned in community material include `dsi_panel_m19a_36_02_0a_dsc_vdo`, `dsi_panel_m19a_42_03_0b_dsc_vdo`, and later 0c/0d variants. The owner's exact panel is unknown.

## Evidence table

| Component | Finding | Decision |
|---|---|---|
| Model/codename | Public mapping associates `23053RN02Y` with NFC variant `heat` | Provisional until live verification |
| Device tree | Complete fire-labelled LineageOS 23.2 tree pinned; product hardcodes fire / `23053RN02A` | Candidate, not heat-approved |
| Vendor blobs | Matching fire-labelled vendor tree pinned; NFC-related properties present | Candidate, not heat-approved |
| Kernel | 4.19.325 source stacks found; current reported phone kernel is 6.6.58 | Not a direct match |
| MoonLight kernel | Explicit heat/fire build targets; 4.19.325; license unresolved | Research only |
| Panel | Several drivers exist; owner's panel unknown | Must verify |
| Firmware/partitions | Candidate source uses older firmware baseline; owner's exact layout unknown | Must verify |
| Complete heat source set | No immutable source set explicitly mapping to this exact heat model and current firmware | Build blocked |

## Conclusion

The search has found substantially more than a standalone kernel: a pinned device tree, kernel tree, vendor tree, dependency list, firmware list, extraction metadata, and a separate heat/fire kernel project. But they do not prove compatibility with the owner's exact NFC model and current HyperOS 2 / 6.6.58 firmware.

Do not unlock, flash, wipe, downgrade, or mix the fire-labelled sources into a heat build based on this research alone. No flashable image should be built or advertised yet.

Remaining evidence is read-only: live product/device/board/panel/build properties, exact partition inventory, and a verified stock restore package. The build remains disabled until those checks and the kernel/firmware compatibility decision are complete.

Status: `candidate_sources_pinned`; `heat_build_approved=false`; `flashable_artifacts_available=false`.


## Stronger Android 16 / GKI source candidate found

The crDroid organization publishes a Redmi 12 4G `fire` Android 16 device tree with a complete dependency chain:
- Device tree `crdroidandroid/android_device_xiaomi_fire`, branch `16.0`, commit `fdd64c409913fe0bc8541b79e89e46f011a9d7a5`.
- Prebuilt GKI kernel package `crdroidandroid/android_device_xiaomi_fire-kernel`, branch `16.0`, commit `3ec6fc84a30c343821b7db3051e1cb51a8153b60`.
- Vendor blobs `crdroidandroid/proprietary_vendor_xiaomi_fire`, branch `16.0-gki`, commit `7ccb402fd5c0dd947fc07cc2f93e333b21dbbd2c`.

The device dependency file declares MediaTek sepolicy, MediaTek hardware, Xiaomi hardware, the matching kernel package and vendor blobs. The tree contains NFC init/configuration; the vendor package contains NXP NFC config; kernel modules include `nfc.ko`, `nxp_i2c.ko`, `p73.ko`. The kernel package also contains M19A panel drivers 0a/0b/0c/0d. This is stronger evidence for a shared fire/heat-family build than the earlier sources.

A historical LineageOS 21 tree, [redmi-fire-devs/android_device_xiaomi_fire](https://github.com/redmi-fire-devs/android_device_xiaomi_fire/tree/lineage-21), commit `f3050de18ab6556fbfe20daf345136df914217a7`, explicitly sets model `23053RN02Y` under product device `fire`; matching vendor tree commit is `bd73a5b83dbbfd287ac26bfebce524020583ce05`. It is WIP and old, but confirms that a fire product tree has previously been configured for the owner's exact model number.

Important blockers remain: the current crDroid tree uses a generic model string; the kernel is prebuilt and its exact release string has not been independently verified; its firmware list says Redmi Note 12S `OS2.0.212.0.VHZMIXM`, not the owner's Redmi 12 `VMXRUXM`; the official install documentation and source-tree firmware fingerprint do not line up cleanly; exact panel and board ID remain unknown. The GKI source candidate `lvd3767/android_kernel_xiaomi_fire_gki6.6-tigerkitty` at commit `641da2c8095e5308e4c81167a0218b6b6f91285e` reports Linux `6.6.143`, not the owner's `6.6.58`, and is not proven to generate the crDroid prebuilt.

The search has therefore found a substantial Android 16 fire/heat-family candidate source stack, but it has not proven that its firmware and kernel package match this exact handset. Keep ROM builds and flashable artifacts blocked until those mismatches are resolved. No unlock, flash, wipe or downgrade is part of this research.


## Regional product/codename clarification

The reported `OS2.0.205.0.VMXRUXM` firmware is catalogued as Redmi 12 `fire_ru_global` (Russia, Android 15). Xiaomi's user guide identifies model `23053RN02Y` and lists NFC. A historical LineageOS device tree explicitly used `PRODUCT_MODEL := 23053RN02Y` with `PRODUCT_DEVICE := fire`. This indicates that the fire product tree has been configured for the NFC model Y; the product/codename distinction is more nuanced than treating every `fire` tree as non-NFC only. The exact live `ro.product.device` and board identity still need confirmation.

The newer crDroid source candidate remains blocked by its firmware list referencing Redmi Note 12S `OS2.0.212.0.VHZMIXM`, rather than the owner's Redmi 12 Russia `OS2.0.205.0.VMXRUXM`. No source-level evidence yet proves that this cross-device firmware set is correct for this exact phone.


## Official install instructions expose a hard firmware and data-retention blocker

The official [crDroid install page for Redmi 12 4G (fire)](https://crdroid.net/fire/12/install) lists latest Android 14 firmware for Redmi 12 / POCO M6 Pro 4G (fire) as a prerequisite. It also requires an unlocked bootloader and, for first install, a factory reset / format-data operation. The owner's reported system is Android 15 / HyperOS 2.0.205.0.VMXRUXM. This is not a compatible, ready-to-follow install path, and it cannot satisfy the wish to retain installed apps/data.

Direct inspection of the current crDroid 16.0 source files confirms:
- proprietary-firmware.txt labels the firmware blobs as coming from Redmi Note 12S OS2.0.212.0.VHZMIXM (missi-user).
- lineage_fire.mk sets PRODUCT_DEVICE := fire, PRODUCT_MODEL := Redmi 12 4G, and a fire_global product/fingerprint based on OS2.0.209.0.VMXMIXM.

These are three different firmware references: the owner's Redmi 12 Russia VMXRUXM, the device tree's Redmi Note 12S VHZMIXM blobs, and the product makefile's Redmi 12 global VMXMIXM fingerprint. They may reflect maintainer-specific blob sourcing, but no evidence currently proves they are interchangeable for the owner's exact handset. Treat this as a blocking provenance/compatibility question, not a harmless naming difference.

No ROM build is approved. Do not unlock, downgrade, format data, flash or use the crDroid install procedure on the owner's phone based on this candidate. A clean install's format-data step also means existing apps/data cannot be guaranteed to survive.


## Exact NFC model mapping found in the pinned crDroid source

A targeted source search found variant property files present even at the pinned crDroid device-tree commit `fdd64c409913fe0bc8541b79e89e46f011a9d7a5`:

- `configs/props/variants/odm/build_S98029AA1.prop`
- `configs/props/variants/odm/build_S98029BA1.prop`
- `configs/props/variants/vendor/build_S98029BA1.prop`

These files explicitly set `ro.product.odm.device=heat`, `ro.product.odm.name=heat_global`, and `ro.product.odm.model=23053RN02Y`. The vendor variant additionally sets `ro.product.vendor.device=heat`, `ro.product.vendor.model=23053RN02Y`, and `ro.product.board=heat`. Their comments identify the source board identity as Redmi 12 stock OS2.0.209.0.VMXMIXM.

This is strong source-level evidence that the crDroid fire tree includes exact Redmi 12 NFC / heat / model-Y variant properties. It corrects the earlier assumption that the current tree had no explicit model-Y mapping. It does **not** prove that this individual phone has one of these board variants or that the whole ROM/firmware combination is safe. The phone's live properties and panel revision remain unverified.

The crDroid firmware provenance issue remains open: the tree's firmware list labels several low-level blobs as Redmi Note 12S OS2.0.212.0.VHZMIXM, while its variant property files are explicitly derived from Redmi 12 stock OS2.0.209.0.VMXMIXM and the owner's reported firmware is Redmi 12 Russia OS2.0.205.0.VMXRUXM. The maintainer's intended compatibility relationship is not documented in the inspected files. Do not treat this as resolved without confirmation.


## Compatibility re-check: model mapping vs firmware/kernel provenance (2026-12-19)

The current crDroid 16.0 tree contains explicit ODM/vendor variant properties for heat, heat_global, and model 23053RN02Y, with comments identifying Redmi 12 stock OS2.0.209.0.VMXMIXM. This confirms that the fire-named source family includes an exact model-Y variant configuration; it is stronger evidence than the generic PRODUCT_MODEL string in lineage_fire.mk.

The owner's reported OS2.0.205.0.VMXRUXM is catalogued as Redmi 12 Russia / fire_ru_global / Android 15. Public firmware records report the Redmi 12 GKI kernel generation as 6.6.58 / android15-6.6 beginning with OS2.0.201.0. That aligns with the owner's reported kernel family, but is not proof that the crDroid prebuilt kernel, DTB, DTBO and modules are binary/ABI-compatible with the handset's current firmware.

The crDroid kernel repository is a prebuilt payload repository, not a source tree. The exact kernel release string from its binary was not independently verified here. Its firmware list labels several low-level blobs as Redmi Note 12S OS2.0.212.0.VHZMIXM, while the device tree's build fingerprint and model-Y variant comments cite Redmi 12 global OS2.0.209.0.VMXMIXM. The owner reports Redmi 12 Russia OS2.0.205.0.VMXRUXM. This three-way provenance mismatch remains a hard blocker.

Official crDroid metadata lists Redmi 12 4G Android 16 version 12.12, build date 2026-09-29, and currently marks it outdated/no longer supported. Its install guide requires Android 14 firmware and a first-install format-data step. Do not treat it as a safe drop-in update for the owner's Android 15 Russia firmware; it does not meet the user's data-retention preference.

**Updated conclusion:** model-level source mapping is evidenced; exact firmware/kernel/panel/board compatibility is not. Keep heat_build_approved=false, build_enabled=false, and flashable_artifacts_available=false. A full ROM build and image inspection remain gated until the firmware provenance and exact device identifiers are resolved. No destructive phone operation is authorized.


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
