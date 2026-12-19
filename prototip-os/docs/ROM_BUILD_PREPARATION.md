# Cloud ROM build preparation

Status: **prepared as a gated template; ROM build is blocked** until the exact heat source set is verified.

## Why this is not a build manifest yet
A valid Android ROM manifest must pin compatible revisions of the platform, device tree, common tree, vendor tree, kernel, proprietary blobs and firmware. We have not verified a complete device tree/vendor set for model 23053RN02Y. Inventing repository URLs or pinning the `fire` tree would create a misleading and potentially incompatible build.

## Candidate kernel
- Repository: https://github.com/1VicTim1/MoonLightKernel_xiaomi_heat_fire
- Declared target: `heat` (also has a separate `fire` target)
- Role: kernel only
- State: candidate; commit, license, ABI, panel and firmware compatibility still require review.

## Required source lock fields
The companion `sources.lock.json` intentionally contains an empty source list and `build_enabled=false`. Add a source only after recording:
1. canonical repository URL;
2. immutable commit SHA (not a moving branch);
3. license and redistribution conditions;
4. exact device target and Android base;
5. dependency relationships;
6. validation evidence on the exact hardware revision.

## Cloud build stages once unblocked
1. Validate source lock and reject moving branch names.
2. Sync pinned sources in an isolated runner.
3. Build the target using the source project's documented lunch/product target.
4. Run image metadata, partition-size, AVB and artifact checks.
5. Produce checksums and signed provenance.
6. Store artifacts as CI outputs only. No automatic flashing or device deployment.

## Current release gate
The workflow must fail closed while `build_enabled=false`. It must never fall back to a different codename, download random images, or publish a flashable artifact from an incomplete source set.
