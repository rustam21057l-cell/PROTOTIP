# Source audit: Redmi 12 NFC (heat)

Research snapshot: 2026-12-19.

## Confirmed target

The owner's model is `23053RN02Y`, reported as Redmi 12 NFC / codename `heat`. The current reported build is HyperOS `2.0.205.0.VMXRUXM`, Android 15, MediaTek Helio G88.

## Useful public source found

### MoonLightKernel (heat/fire)

Repository: https://github.com/1VicTim1/MoonLightKernel_xiaomi_heat_fire

The repository describes a MediaTek arm64 kernel tree for Redmi 12 `fire/heat`, with separate build targets for `fire` and `heat`. It is a kernel source project, not a complete Android ROM, device tree, or ready-to-install PROTOTIP OS image.

Treat this as a candidate kernel source only. Before relying on it, maintainers/source revision, license, exact kernel version compatibility, display panel support, and build reproducibility must be reviewed.

## ROM/device-tree research

- A public ROM database lists an unofficial LineageOS 22.1 Android 15 build for Redmi 12 heat/fire, but its description says the codenames are used interchangeably and mentions firmware prerequisites. This is not sufficient proof that a package supports this exact device revision and panel.
- Community reports describe multiple display panel revisions on Redmi 12 and warn that incorrect panel support can cause serious boot/display problems.
- A public Xiaomi kernel-source issue reports a mismatch between the shipping Android 15 kernel 6.6.58 and published source availability for a related heat/fire build. Exact matching source availability remains unresolved.
- The available Xiaomi open-source index includes an older `fire-t-oss` kernel source release, not a verified matching source drop for the owner's current Android 15 / 6.6.58 build.

References:
- Kernel project (separate fire/heat kernel targets; kernel only): https://github.com/1VicTim1/MoonLightKernel_xiaomi_heat_fire
- crDroid device tree found for `fire` only (not the NFC `heat` target): https://github.com/crdroidandroid/android_device_xiaomi_fire
- Model mapping: https://github.com/KHwang9883/MobileModels/blob/master/brands/xiaomi_en.md
- ROM database (informational only): https://romdb.tel/device/xiaomi/heat
- Xiaomi kernel-source issue: https://github.com/MiCode/Xiaomi_Kernel_OpenSource/issues/40903
- Xiaomi kernel source index: https://github.com/MiCode/Xiaomi_Kernel_OpenSource
- Community device discussion: https://4pda.to/forum/index.php?showtopic=1081071

## Current conclusion

We have located a candidate kernel source, but have **not** verified a complete, maintainable device tree + vendor tree + kernel combination for this exact `heat` model and current firmware.

Therefore:
- No flashable build should be produced yet.
- Do not unlock the bootloader, downgrade firmware, or flash a ROM/kernel based on these findings.
- Next engineering work should be non-destructive: inspect the candidate kernel source and its build metadata, identify exact display panel revision and device identifiers, and determine whether a complete Android device configuration exists for `heat`.

## Status

`research_in_progress`; `flashable_artifacts_available` remains false.
