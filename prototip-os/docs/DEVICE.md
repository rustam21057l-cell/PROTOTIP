# Target device: Redmi 12 NFC (4G)

## Owner-provided information

- Device name shown in Settings: Redmi 12
- Exact model shown: `23053RN02Y`
- Storage shown: 256 GB
- SoC shown: MediaTek Helio G88
- Android version shown: 15
- HyperOS build shown: `2.0.205.0.VMXRUXM`

## Device identity

The model number `23053RN02Y` is catalogued as the NFC variant of Redmi 12, commonly associated with codename `heat`. The non-NFC Redmi 12 variants are commonly associated with `fire`. This distinction matters: do not assume that `fire` recovery images, device trees, or ROM packages are compatible with `heat`.

Before any device-specific build, verify the live product/device identifiers from the phone and confirm that all source repositories explicitly support this exact variant.

## Required verification before any ROM work

- Live product/device identifiers reported by Android
- Full build fingerprint and region
- Current bootloader state (read-only check only)
- Partition scheme and dynamic partition layout
- Availability and license status of kernel source, device tree, and vendor blobs for `heat`
- Verified stock recovery package and recovery method for this exact model/build

## Do not do yet

- Do not unlock the bootloader.
- Do not flash boot, vendor_boot, recovery, vbmeta, super, or any other partition.
- Do not wipe or format data.
- Do not use a `fire` image merely because the marketing name is Redmi 12.
- Do not assume that an OTA package is a full recovery image.

Any bootloader unlock or ROM installation must wait until a complete backup and a tested recovery route exist.