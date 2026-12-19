# ROM source findings — 2026-12-19

Target: Redmi 12 4G NFC, model `23053RN02Y`, product/codename reported as `heat_ru` / `heat`, Android 15 HyperOS `2.0.205.0.VMXRUXM`, reported kernel `6.6.58-android15-8-g33c1ba9ffede-4k`.

## Important identity correction

- Public model mapping distinguishes `23053RN02A` (Redmi 12, `fire`) from `23053RN02Y` (Redmi 12 NFC, `heat`). See [MobileModels Xiaomi mapping](https://github.com/KHwang9883/MobileModels/blob/master/brands/xiaomi_en.md) and [device record](https://specdeviceinfo.com/devices/xiaomi/23053rn02y-126487/).
- The device's reported `heat_ru` product is consistent with the NFC model. The live property values still have not been read directly from the owner's phone.
- The community often uses `fire/heat` as a shared family name, but source repositories and product makefiles still need exact-variant review.

## Candidate source stack found

These are real public source repositories, not approved build inputs. Branch names and commit IDs below are recorded so the candidate cannot silently move.

| Layer | Candidate | Revision / evidence | Compatibility decision |
|---|---|---|---|
| Device tree | [mt6768-dev/android_device_xiaomi_fire](https://github.com/mt6768-dev/android_device_xiaomi_fire/tree/lineage-23.2) | branch `lineage-23.2`, commit `73abdb0f4aa1603f2907e215199fb72a0c7e0e00` | Shared `fire` tree; product make currently identifies model `23053RN02A`, not `23053RN02Y`. It does contain an HCE-SIM SKU manifest with NFC 1.2 and secure-element interfaces, plus NFC packages. This is evidence of NFC plumbing, not proof the full tree is validated for `heat`. |
| Device tree, newer base | [crDroid android_device_xiaomi_fire](https://github.com/crdroidandroid/android_device_xiaomi_fire/tree/17.0) | branch `17.0`, commit `c4eb3745572c0b08322621591d007e3e5fabab4f` | Has Android 15/16-era boot-header v3, vendor_boot, dynamic partitions and prebuilt-kernel integration. Target assertion remains `fire`; exact `heat` support is not stated. |
| Vendor blobs | [mt6768-dev/proprietary_vendor_xiaomi_fire](https://github.com/mt6768-dev/proprietary_vendor_xiaomi_fire/tree/lineage-23.2) | branch `lineage-23.2`, commit `70a3d97fac86a3696269808514f5d727798f7aa3` | Large proprietary blob set for `fire`; matching `heat` firmware provenance has not been demonstrated. |
| Newer vendor blobs | [crDroid proprietary_vendor_xiaomi_fire](https://github.com/crdroidandroid/proprietary_vendor_xiaomi_fire/tree/17.0) | branch `17.0`, commit `d8afd7e04b36c0bad8099c825f36c9f7b612d57f` | Candidate paired with the crDroid 17.0 device tree; still identified as `fire`, not independently validated on `heat`. |
| Kernel source | [mt6768-dev/android_kernel_xiaomi_fire](https://github.com/mt6768-dev/android_kernel_xiaomi_fire/tree/lineage-23.2) | branch `lineage-23.2`, commit `9937de9f6e23641ffaae60b57fcaf7f5b610b202`; Makefile identifies Linux `4.19.325` | Source exists for the older `fire` stack, but it does not match the owner's reported stock Linux `6.6.58` kernel. Community ROMs may require an older firmware baseline; do not assume compatibility with current HyperOS 2. |
| Kernel candidate | [MoonLightKernel_xiaomi_heat_fire](https://github.com/1VicTim1/MoonLightKernel_xiaomi_heat_fire) | Main branch commit `8f7daa2c82e226a8c426da17cdcf1cf40660a87f`; README documents `build.sh heat` and `build.sh fire` | Explicit heat/fire target, but the Makefile is Linux `4.19.325`. Its `heat_defconfig` labels itself an archived configuration migrated to `fire_defconfig`. Repository license metadata is `Other` / `NOASSERTION`; do not adopt without license and ABI review. |
| Prebuilt kernel package | [crDroid android_device_xiaomi_fire-kernel](https://github.com/crdroidandroid/android_device_xiaomi_fire-kernel/tree/16.0) | branch `16.0`, commit `3ec6fc84a30c343821b7db3051e1cb51a8153b60` | Contains kernel, DTB, DTBO and GKI module directories, including NFC module files. This is a prebuilt package, not kernel source; exact kernel version and `heat` validation are not established. |

## Evidence from community ROM testing

- [4PDA Redmi 12 unofficial firmware thread](https://4pda.to/forum/index.php?showtopic=1081071&st=1380) includes a report from a user with model `23053RN02Y` and discussion of crDroid 12.11 / LineageOS 23.2 builds. This is useful compatibility evidence, not a reproducible source manifest or a guarantee for this owner's handset.
- The same thread's [ROM index page](https://4pda.to/forum/index.php?showtopic=1081071&st=840) warns that many builds do not support panel revisions `0c` and `0d`; the panel must be identified before selecting a device configuration.
- Community ROM database [heat page](https://romdb.tel/device/xiaomi/heat) lists an unofficial LineageOS 22.1 build and notes a firmware-baseline downgrade. Treat this as a lead, not installation guidance.
- Xiaomi's public source index and [kernel-source issue #40903](https://github.com/MiCode/Xiaomi_Kernel_OpenSource/issues/40903) indicate a mismatch between the publicly listed older `fire-t-oss` source and Android 15 / kernel 6.6.58 reports. No exact matching Xiaomi 6.6.58 source drop was verified in this research pass.

## Hardware and firmware blockers

1. **Live device identity:** model `23053RN02Y` is reported, but live `ro.product.device`, `ro.build.product`, vendor fingerprint and board properties remain unverified.
2. **Display panel:** community sources list multiple panel revisions. The owner's panel is unknown; 0c/0d support differs between ROM/kernel builds.
3. **Kernel ABI:** current stock reports 6.6.58. The explicit heat/fire kernel source candidate inspected here is 4.19.325. The newer GKI package is prebuilt and its exact kernel version has not been proven from source metadata.
4. **Vendor provenance:** the available vendor repositories identify as `fire`; their exact source firmware, NFC variant coverage and compatibility with the owner's `heat_ru` firmware need verification.
5. **Partition map:** current crDroid `fire` BoardConfig describes header v3, vendor_boot and dynamic partitions, but those values have not been confirmed against the exact handset's live partition map.
6. **Firmware baseline:** community ROM notes mention older MIUI 14 / HyperOS 1 baselines for some builds. The owner currently reports HyperOS 2.0.205.0. No downgrade or flashing is approved or recommended as part of this research.

## Decision

A credible **shared fire/heat community source ecosystem** has been found: device trees, vendor blobs, an older heat/fire kernel source, newer prebuilt GKI packages, and community reports involving model `23053RN02Y`. However, a complete, immutable, exact-`heat` source manifest matched to this owner's current firmware and panel has **not** been proven.

Keep `build_enabled=false` and `sources=[]`. Do not silently relabel `fire` as `heat`, mix the 4.19 and 6.6 kernel stacks, or treat a prebuilt kernel as verified source. No flashable ROM or kernel artifact is approved or claimed to exist.

The next missing evidence is read-only and device-specific: live product/device identifiers, panel identifier, boot/vendor_boot/DTBO partition metadata, and current vendor fingerprint. No bootloader unlock, flashing, wiping, or partition modification is part of this stage.
