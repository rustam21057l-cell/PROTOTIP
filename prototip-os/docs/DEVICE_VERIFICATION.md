# Read-only device verification: Redmi 12 NFC (heat)

This checklist gathers the minimum device facts needed before selecting an Android ROM/device tree. It does not unlock the bootloader, change partitions, or modify user data.

## Target reported by the owner

- Model: `23053RN02Y`
- Product variant: Redmi 12 4G NFC / `heat` (public model mapping; live confirmation pending)
- SoC: MediaTek Helio G88
- Current software: Android 15 / HyperOS `2.0.205.0.VMXRUXM`
- Kernel reported by public device records: `6.6.58-android15-8-g33c1ba9ffede-4k`

## Read-only collection

If Android Platform Tools are already available on a trusted computer, enable USB debugging only for this check, connect the phone, and run:

```sh
adb devices
adb shell getprop ro.product.model
adb shell getprop ro.product.device
adb shell getprop ro.build.product
adb shell getprop ro.product.vendor.device
adb shell getprop ro.build.fingerprint
adb shell getprop ro.build.version.release
adb shell getprop ro.build.version.incremental
adb shell getprop ro.boot.hardware
adb shell uname -a
```

These commands read Android properties and the running kernel. They do not write to the phone.

Optional read-only partition-layout inventory:

```sh
adb shell ls -l /dev/block/by-name
```

Do not run any command containing `flash`, `erase`, `format`, `unlock`, `wipe`, or `fastboot set_active` as part of this verification.

## Privacy before sharing output

Do not share IMEI, serial number, phone number, account identifiers, Wi-Fi details, or personal files. The commands above should not require them. If a fingerprint or diagnostic output contains a unique identifier, redact it before posting.

## Current source findings

- Public model mapping associates `23053RN02Y` with the Redmi 12 NFC variant `heat`; community device discussions distinguish it from non-NFC `fire` models.
- A complete fire-labelled LineageOS 23.2 source stack is now pinned in `ROM_SOURCE_CANDIDATES.md`. Its product makefile still names `fire` and `23053RN02A`, so it is not yet approved for this heat model.
- The fire tree contains NFC-related vendor properties, but that alone does not establish correct NFC, radio and product configuration for this phone.
- The candidate kernel projects report Linux `4.19.325`; the owner's reported Android 15 firmware uses `6.6.58`. The sources are not a direct kernel match.
- Community sources list multiple panel revisions. The exact panel in this phone has not been observed.

## Exit criteria before any ROM build

1. Live identifiers confirm the exact product and variant.
2. The exact panel revision is known and supported by the selected tree/kernel.
3. Kernel source and configuration match the chosen firmware/base ABI or a documented compatible base.
4. Device tree and vendor blobs explicitly support this exact variant.
5. Partition layout and firmware baseline are documented.
6. A verified stock restore package and recovery route exist.
7. User data is backed up independently.

Until all criteria are met, keep work in source/documentation and non-destructive prototypes. No flashing or bootloader unlocking.


## Updated exact-variant source evidence (2026-12-19)

The pinned crDroid Android 16 device tree now has been checked at file level. Its ODM and vendor variant property files explicitly identify:
- product/device: `heat_global` / `heat`
- model: `23053RN02Y`
- board: `heat`
- source comment: Redmi 12 stock OS2.0.209.0.VMXMIXM

This confirms that the fire-named source tree includes a configuration for the exact Redmi 12 NFC model number. It does not confirm that the owner's live handset has the same board/panel variant. The exact panel revision still requires read-only hardware identification.

The crDroid firmware package remains unresolved: its firmware list labels several blobs as Redmi Note 12S OS2.0.212.0.VHZMIXM, while the model-Y variant properties cite Redmi 12 OS2.0.209.0.VMXMIXM and the owner reports OS2.0.205.0.VMXRUXM. No flashing or firmware downgrade is approved.

## If no computer is available

Do not install random diagnostic APKs or change developer/bootloader settings just to collect this information. The ordinary About phone screen can confirm the model and HyperOS build, but it may not expose the exact panel and board identifiers. If those values are not already visible through trusted built-in diagnostics, leave them marked unknown until a safe read-only method is available. The project can continue source review without them, but the ROM build gate stays closed.


## Compatibility update (2026-12-19)

The crDroid 16.0 source contains exact model-Y variant properties for heat / heat_global / 23053RN02Y, with source comments pointing to Redmi 12 stock OS2.0.209.0.VMXMIXM. The reported OS2.0.205.0.VMXRUXM is catalogued as Redmi 12 Russia Android 15. Public firmware records associate Redmi 12 Android 15 GKI with kernel 6.6.58 / android15-6.6, consistent with the reported kernel family.

This does not close the compatibility check. The crDroid prebuilt kernel's exact release string is not independently verified, and its firmware list cites Redmi Note 12S OS2.0.212.0.VHZMIXM, while its product fingerprint cites Redmi 12 global OS2.0.209.0.VMXMIXM. The exact panel/board identity of this physical handset is still unknown. The official crDroid install guide also asks for Android 14 firmware and a format-data clean install, so it is not an approved path for the current phone or for preserving installed apps.

No computer-side source review can replace the missing live device identifiers. The project remains read-only and build-disabled until the exact firmware/kernel/panel match is proven.


## Exact physical panel remains unknown

The public source has separate variant configuration filenames S98029AA1 and S98029BA1, but neither proves which panel is installed in the owner's specific handset. The source BoardConfig's A/B, dynamic partition and vendor_boot declarations are build configuration only; live partition layout must not be assumed from them. The crDroid kernel is a prebuilt payload with a headers-only source path in BoardConfig, so its exact binary release/KMI still needs independent verification.


## Owner screenshot verification (2026-12-19)

The owner supplied a screenshot from Settings → Detailed information and specifications. The screenshot directly confirms the following visible values:
- Model: `23053RN02Y`
- Processor label: `MediaTek Helio G88`, eight cores, up to 2.00 GHz
- RAM shown by Settings: `8.0 + 4.0 GB` (the additional 4 GB is virtual memory, not physical RAM)
- HyperOS build: `OS2.0.205.0.VMXRUXM`
- Android: 15, build `AP3A.240905.015.A2`
- Android security update: `2026-09-01`
- Baseband string visible: `MOLY...` (the screenshot's stylized font makes the complete string unsuitable for transcription)

This upgrades the model, SoC label, OS build and Android version from owner-reported to screenshot-confirmed. The screenshot does not show the live product codename, board revision, panel identifier, kernel release, partition map or boot-chain state. Do not infer those values from this screen. The build gate remains closed.
