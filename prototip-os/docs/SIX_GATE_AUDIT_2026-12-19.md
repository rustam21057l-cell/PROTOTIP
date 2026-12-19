# PROTOTIP OS — six compatibility gates (2026-12-19)

This is the consolidated result of the six requested checks. "Completed" means evidence exists at the stated level; it does not mean the phone is approved for flashing.

| # | Gate | Result | Evidence / remaining limit |
|---|---|---|---|
| 1 | Exact model, board and panel | PARTIAL | Owner screenshot confirms model 23053RN02Y, Helio G88 and OS2.0.205.0.VMXRUXM. Xiaomi's official Redmi 12 guide also lists model 23053RN02Y and NFC. Public repair-part listings show M19A display service part compatibility across several Redmi 12 model numbers, including Y, but do not identify the panel physically installed in this handset. Live board and panel revision remain unknown. |
| 2 | Kernel, DTB/DTBO and modules | PARTIAL / BLOCKED | The exact Russia build record reports Linux 6.6.58-android15-8-g33c1ba9ffede-4k and provides a matching 6.6.58 kernel config. This corroborates the stock kernel identity. The candidate crDroid package is still a separate prebuilt payload; its binary release string, KMI, module vermagic/ABI and exact DTB/DTBO match have not been decoded. Stock-kernel config is not proof that the candidate kernel package is compatible. |
| 3 | Firmware provenance | PARTIAL / BLOCKED | The owner build is identified as Redmi 12 Russia fire_ru_global / OS2.0.205.0.VMXRUXM, Android 15. The candidate tree's variant properties cite Redmi 12 Global OS2.0.209.0.VMXMIXM, while its low-level firmware manifest labels blobs as Redmi Note 12S OS2.0.212.0.VHZMIXM. No verified hash equivalence or maintainer statement establishes these blobs as safe substitutes. |
| 4 | Exact partition map | BLOCKED | Public evidence supports dynamic partitions at Redmi 12 family level. The candidate BoardConfig contains its own A/B and super/group assumptions, but those are not the live handset's GPT/by-name map, partition sizes, slot metadata or super metadata. The exact model/region firmware package is identified, but its archive has not been extracted and cross-checked against the actual handset. |
| 5 | Stock restore route | PARTIAL / NOT VALIDATED | An exact Redmi 12 Russia OS2.0.205.0.VMXRUXM Recovery package is indexed (MD5 aa007f016d85914d3935c41501cd501c) and Fastboot package is indexed (MD5 421eed5cda976b7b447c03b2826e28ed). This gives a candidate stock package reference, not a verified restore route. Package integrity, exact Y/NFC applicability, partition scripts and recovery on this physical unit have not been tested. No restore attempt is authorized. |
| 6 | Source and redistribution licenses | PARTIAL / BLOCKED | Current and historical device-tree source files carry Apache-2.0 SPDX identifiers. The candidate kernel repository is a prebuilt binary package and no applicable redistribution license was established in this audit. The proprietary vendor repository contains vendor blobs; redistribution permissions are not established by the available source metadata. A complete license review is still required before redistribution. |

## Important naming clarification

The handset's NFC hardware/model variant is commonly referred to as heat, and the crDroid tree contains ODM/vendor variant properties for heat / heat_global / 23053RN02Y. However, the exact Russia stock build is catalogued as fire_ru_global and its build fingerprint contains fire. These names describe related layers/variants and must not be collapsed into a claim that the live phone reports one particular product codename. The physical product property remains unobserved.

## Verified public references

- Xiaomi official Redmi 12 guide, model 23053RN02Y and NFC: https://alsgp0.fds.api.xiaomi.com/gl123/Redmi/Redmi%2012/%E9%87%8F%E4%BA%A7/M19E/M19E_%E5%85%A5%E9%97%A8%E6%8C%87%E5%8D%97_en%20ar%20HK%EF%BC%88%E5%8E%BB%E5%85%85%E7%94%B5%E5%99%A8%EF%BC%89_A_20230407.pdf
- Russia OS2.0.205.0.VMXRUXM build, fingerprint, kernel release, kernel config and package hashes: https://xmfirmwareupdater.com/hyperos/fire/stable/OS2.0.205.0.VMXRUXM/
- Exact stock kernel config: https://xmfirmwareupdater.com/kernel-configs/91434738ca4b4aae81d0666cd2f46de9340519863e79962d1888d2b08b3e0ccb.txt
- crDroid installation prerequisites (Android 14 firmware and unlocked bootloader): https://crdroid.net/fire/12/install
- Redmi 12 family dynamic partitions: https://test.twrp.me/xiaomi/xiaomiredmi12.html
- crDroid current device tree: https://github.com/crdroidandroid/android_device_xiaomi_fire/tree/16.0
- crDroid prebuilt kernel package: https://github.com/crdroidandroid/android_device_xiaomi_fire-kernel/tree/16.0
- crDroid vendor blobs: https://github.com/crdroidandroid/proprietary_vendor_xiaomi_fire/tree/16.0-gki

## Final gate decision

None of the six gates is fully closed yet. Gates 1, 2, 3, 5 and 6 have partial evidence; gate 4 remains blocked on the live partition map. Therefore the project remains research-only: no full ROM build, no flashable artifact, no image checksum, and no device modification. This is deliberate fail-closed behavior, not a claim that the OS is finished.
