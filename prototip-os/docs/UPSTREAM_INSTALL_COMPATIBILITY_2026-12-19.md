# Additional compatibility findings — 2026-12-19

## crDroid upstream status and installation prerequisites

The official crDroid download index lists Redmi 12 4G (fire) on crDroid 12 / Android 16, with the last build dated 2026-09-29. This confirms that an upstream build existed for the fire family, but does not certify the owner's regional firmware or exact heat/NFC hardware variant.

The official installation guide currently states:
- bootloader must already be unlocked;
- latest Android 14 firmware is required;
- first installation is a clean install and explicitly formats user data;
- Google apps are an optional separate package.

This conflicts with the owner's reported Android 15 Russia firmware OS2.0.205.0.VMXRUXM. Therefore the official installation guide is not a compatible, data-preserving path for the current handset state. No installation steps are approved or performed.

Sources:
- https://crdroid.net/downloads
- https://crdroid.net/fire/12/install

## Independent identity corroboration

A public device report labels Redmi 12 model 23053RN02Y as heat and records Android 15 build AP3A.240905.015.A2, HyperOS 2.0.205.0.VMXRUXM, and kernel 6.6.58-android15-8-g33c1ba9ffede-4k. The report is explicitly user-reported, not maintainer-certified. It corroborates the software identity only; it does not identify the physical panel/board revision or prove custom kernel compatibility.

Source:
- https://github.com/fynks/awesome-temporary-root/blob/main/docs/devices/xiaomi.md

## Decision impact

1. Do not treat the existence of an upstream crDroid fire build as proof of compatibility with the exact Russia/NFC model.
2. Do not use the published crDroid installation guide as the PROTOTIP OS installation plan: its Android 14 prerequisite and data-format step conflict with the current target.
3. Keep the source lock empty and the build gate closed until firmware provenance, candidate binary ABI, physical board/panel identity, live partition metadata, recovery validation, and redistribution licensing are all resolved.
4. Preserve user data and current bootability. No unlock, wipe, downgrade, flash, or boot-chain operation is part of this research.
