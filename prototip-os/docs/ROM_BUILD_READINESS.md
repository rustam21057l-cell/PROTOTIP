# ROM build readiness matrix

This is an evidence ledger, not a claim that the device is supported. A row is complete only when a source, revision, exact target match, and validation evidence are recorded.

| Requirement | Current status | Evidence required to close |
|---|---|---|
| Exact model | Reported: `23053RN02Y` | Read-only live property output from the phone |
| Device codename | Provisional: `heat` | Live `ro.product.device`, `ro.build.product`, vendor device properties |
| SoC | Reported: MediaTek Helio G88 | Live hardware properties and matching device configuration |
| Display panel | Unknown | Exact panel identifier and matching panel driver/config |
| Android base | Reported Android 15 / HyperOS 2.0.205.0.VMXRUXM | Exact compatible ROM base and firmware requirements |
| Kernel | Reported 6.6.58 Android 15 | Matching source revision, config, toolchain, ABI and boot image format |
| Device tree | Not verified | Complete maintained tree explicitly supporting this heat variant |
| Vendor blobs | Not verified | Matching proprietary files and documented extraction/source method |
| Partition map | Not verified | Read-only partition inventory and matching image/slot layout |
| Recovery path | Not verified | Official stock package, exact restore procedure and independently checked files |
| GMS / Play | Not verified | Supported licensing/certification route for the chosen base |
| Build pipeline | Not created for ROM | Pinned manifest, toolchain, reproducible build instructions and CI artifact checks |

## Current decision

**ROM build is blocked.** The current repository does not yet have enough verified inputs to produce a safe, device-specific image. Do not substitute files from the non-NFC `fire` variant, infer panel compatibility, or treat a ROM database listing as proof of support.

## Work that can happen without the phone

- Audit candidate kernel repositories for target names, branches, licenses, build scripts and declared kernel versions.
- Search for complete `heat` device trees and vendor repositories.
- Compare candidate source manifests and firmware prerequisites.
- Prepare a pinned build manifest only after a coherent source set is identified.
- Keep all work in a cloud/desktop build environment; do not unlock, flash, wipe or alter phone partitions.

## Evidence needed from the owner later

Use the read-only commands in `DEVICE_VERIFICATION.md`. Share only model/product/device/build/kernel values and redact serials, IMEI, account identifiers and other unique data. No bootloader unlock or destructive command is needed for this first verification.
