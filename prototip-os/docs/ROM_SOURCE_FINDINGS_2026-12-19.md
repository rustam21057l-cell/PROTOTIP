# ROM source findings — 2026-12-19

Target: Redmi 12 NFC, model `23053RN02Y`, provisionally `heat`.

## Verified public leads

| Component | Public evidence | What it proves | What it does not prove |
|---|---|---|---|
| Kernel candidate | [MoonLightKernel_xiaomi_heat_fire](https://github.com/1VicTim1/MoonLightKernel_xiaomi_heat_fire) | Repository describes separate `heat` and `fire` kernel build targets and an AnyKernel3 kernel package. | It is not a full ROM, device tree, vendor tree, or recovery. Repository metadata reports license `Other` / SPDX `NOASSERTION`; reuse rights need clarification. |
| crDroid device tree | [android_device_xiaomi_fire](https://github.com/crdroidandroid/android_device_xiaomi_fire) | A Redmi 12 device tree exists for codename `fire`. | It is not evidence of support for NFC `heat`. |
| Kernel source gap | [Xiaomi kernel-source issue #40903](https://github.com/MiCode/Xiaomi_Kernel_OpenSource/issues/40903) | A public report describes an Android 15 / 6.6.58 source mismatch for Redmi 12 `heat/fire`. | An issue report is not an official confirmation of the owner's exact build or a source drop. |
| Exact model mapping | [23053RN02Y device record](https://specdeviceinfo.com/devices/xiaomi/23053rn02y-126487/) | Public device data maps this model to product `heat_ru`, Android 15 and kernel 6.6.58. | It does not replace live on-device property verification or establish ROM compatibility. |

## Missing inputs

- A complete device tree explicitly supporting this exact `heat` variant.
- Matching proprietary vendor blobs and a pinned extraction/source procedure.
- A kernel source revision and license status suitable for reproducible use with the target Android base.
- Exact display-panel identifier and matching driver/configuration.
- Verified partition layout, firmware baseline, and a tested stock restore path.
- A coherent ROM manifest pinning every dependency to immutable revisions.

## Decision

`build_enabled=false` remains mandatory. The available kernel project is a lead only; the `fire` device tree must not be silently relabeled as `heat`. No flashable ROM or kernel artifact is approved or claimed to exist.

Next work is source discovery and read-only device identity verification. No bootloader unlock, flashing, wiping, or partition modification is part of this stage.
