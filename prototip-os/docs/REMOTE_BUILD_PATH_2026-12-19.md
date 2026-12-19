# Remote build feasibility — 2026-12-19

## Goal

Build PROTOTIP OS without using the owner's Redmi 12 or requiring a personal laptop as the build host.

## What the official AOSP requirements imply

The current AOSP build requirements page specifies a 64-bit x86 Linux host, at least 400 GB free disk space, and at least 64 GB RAM. This is the baseline for a full Android platform checkout and build, not a guarantee that a device-specific ROM will compile.

Source: https://source.android.com/docs/setup/start/requirements

## GitHub Actions runner comparison

GitHub's standard hosted Linux runner provides 14 GB SSD and 16 GB RAM. That is far below the AOSP baseline and cannot host a full checkout/build.

Source: https://docs.github.com/en/actions/reference/runners/github-hosted-runners

GitHub documents larger Ubuntu runners, including:
- 8 vCPU / 32 GB RAM / 300 GB SSD — still below the AOSP baseline.
- 16 vCPU / 64 GB RAM / 600 GB SSD — meets the published baseline.
- Larger sizes also exist.

Larger runners are a possible no-laptop route only if this repository/account can access and pay for the required runner class. Availability, billing authorization, and runner-group configuration have not been verified. No paid runner has been started or purchased.

Source: https://docs.github.com/en/actions/reference/runners/larger-runners

## Other remote-host route

A dedicated remote Linux VM with at least 64 GB RAM and 400 GB free SSD can host the build. It requires an authorized account, a configured remote runner or secure build session, and enough persistent storage for source, output, and caches. No cloud account, billing permission, or VM credentials are available in this repository context, so a VM cannot be provisioned from this task.

## Device-specific gates remain independent

A remote build host solves only the lack of a local computer. It does not solve the unresolved Redmi 12 23053RN02Y compatibility questions:
- physical board and panel revision;
- candidate kernel binary/KMI, module ABI, DTB and DTBO match;
- provenance and compatibility of firmware/vendor blobs with OS2.0.205.0.VMXRUXM;
- live partition metadata;
- verified stock recovery route;
- redistribution rights for kernel and proprietary vendor payloads.

The current candidate source lock therefore remains closed. A successful generic CI run must never be represented as a successful device ROM build.

## Decision

The technically valid no-personal-laptop route is a sufficiently large remote Linux build host. The standard GitHub-hosted runner is not sufficient. A 16-vCPU / 64-GB / 600-GB GitHub larger runner or an equivalent remote Linux VM could meet the published host baseline, subject to access and billing. Until a suitable host is actually available and device gates are resolved, no flashable PROTOTIP OS image can honestly be produced.

No bootloader, partition, recovery, or device state has been changed.
