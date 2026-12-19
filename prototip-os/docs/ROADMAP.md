# PROTOTIP OS roadmap

## Phase 0 — foundation (current)

- [x] Create isolated development branch
- [x] Record known device and OS details
- [x] Add safety and verification requirements
- [ ] Verify live model number and device identifiers on the phone (read-only checklist added: `docs/DEVICE_VERIFICATION.md`)
- [x] Add a read-only launcher-app inventory with user-selected CSV export
- [x] Start source audit: confirm `heat` target mapping and identify kernel/device-tree/vendor gaps; full ROM compatibility remains unverified
- [x] Define Google Play, app compatibility, and data migration requirements

## Phase 1 — desktop/cloud prototype

- [x] Design and add an app migration inventory flow before any device modification
- [ ] Build and test the inventory screen on a real Android device
- Investigate GMS compatibility for the exact target; do not bundle unverified Google packages

- Create PROTOTIP visual identity, boot animation concept, launcher mockup, and settings design
- Build and test UI components without modifying the phone
- Define update channels and signed release metadata

## Phase 2 — device support research

- Identify a compatible device tree, kernel source, vendor blobs, and firmware baseline
- Verify partition layout and boot/recovery procedure
- Prepare a stock restore plan and backup checklist

## Phase 3 — reproducible ROM build

- Set up a Linux-based cloud build environment if hardware and source requirements permit
- Build a test image for the exact target
- Run static checks and verify checksums
- Do not install until recovery and compatibility checks pass

## Phase 4 — controlled device testing

- Only with owner approval, full backup, verified stock restore package, and exact matching images
- Test boot and core hardware functions
- Keep a documented rollback path

## Updates and chat history

App, launcher, and content updates can be delivered separately from the OS. Core firmware updates are more sensitive and may require reboot/recovery. Chat history should remain in the existing PROTOTIP backend or another backed-up account-based service; a ROM alone cannot guarantee preservation of conversations.