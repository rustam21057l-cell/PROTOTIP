# Read-only device verification: Redmi 12 NFC (heat)

This checklist gathers the minimum device facts needed before selecting an Android ROM/device tree. It does not unlock the bootloader, change partitions, or modify user data.

## Target reported by the owner

- Model: `23053RN02Y`
- Product variant: Redmi 12 NFC / `heat` (provisional until checked on-device)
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

- Model mapping lists `23053RN02Y` as the Redmi 12 Global NFC variant associated with `heat`; this supports the provisional target but does not replace checking live properties.
- The public Xiaomi kernel source index currently exposes `fire-t-oss` for Android 13, not a confirmed source drop matching the reported Android 15 / kernel 6.6.58 build.
- The MoonLightKernel `heat/fire` repository is a candidate kernel project, not a complete ROM/device tree/vendor package. Its license and exact compatibility must be resolved before reuse.
- A public `fire` device tree is not evidence of a compatible `heat` build. Do not mix targets based only on the shared Redmi 12 marketing name.

## Exit criteria before any ROM build

1. Live identifiers confirm the exact product and variant.
2. Kernel source and configuration match the running kernel ABI/version or a documented compatible base.
3. Device tree and vendor blobs explicitly support this exact variant and panel revision.
4. Partition layout and firmware baseline are documented.
5. A verified stock restore package and recovery route exist.
6. User data is backed up independently.

Until all criteria are met, keep work in source/documentation and non-destructive prototypes. No flashing or bootloader unlocking.
