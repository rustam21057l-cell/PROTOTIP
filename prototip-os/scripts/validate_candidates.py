#!/usr/bin/env python3
"""Validate research pins and enforce every PROTOTIP OS release safety gate."""
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
data = json.loads((ROOT / "device/candidate_sources.json").read_text())
lock = json.loads((ROOT / "device/sources.lock.json").read_text())
target = json.loads((ROOT / "device/target.json").read_text())

# Device identity must remain explicitly provisional where it has not been
# observed directly from the handset.
assert target["project"] == "PROTOTIP OS"
assert target["exact_model_number_reported"] == "23053RN02Y"
assert target["device_codename_verified_on_device"] is False
assert lock["device"]["codename_verified_on_device"] is False
assert data["target"]["model"] == target["exact_model_number_reported"] == lock["device"]["model"]

# Candidate repositories are immutable research references, never an approved
# source lock. Every role must be unique and point to a full commit SHA.
assert data["status"] == "research_only_not_build_approved"
assert data["policy"]["build_enabled"] is False
assert data["policy"]["sources_lock_must_remain_empty"] is True
assert data["policy"]["flashable_artifacts_available"] is False
assert data["policy"]["destructive_device_actions_performed"] is False
assert lock["build_enabled"] is False and lock["sources"] == []
assert target["flashable_artifacts_available"] is False
assert len(data["candidates"]) == 5
roles = set()
for item in data["candidates"]:
    assert item["role"] not in roles, f"duplicate candidate role: {item['role']}"
    roles.add(item["role"])
    assert re.fullmatch(r"[0-9a-f]{40}", item["commit"]), item["repository"]
    assert item["repository"].count("/") == 1
    assert item["ref"] and item["target_evidence"] and item["limitations"]
assert roles == {
    "android16_device_tree",
    "prebuilt_kernel_dtbo_modules",
    "vendor_blobs",
    "historical_model_y_device_tree",
    "historical_model_y_vendor",
}

# Six independent gates must be explicitly represented in both the lock and
# the audit inventory. This prevents a docs-only change from silently
# converting unknown hardware facts into a build approval.
required_gates = lock["required_before_enable"]
assert len(required_gates) == 6
assert len(data["unresolved_gates"]) == 6
for gate in required_gates:
    assert isinstance(gate, str) and len(gate) > 20
for gate in data["unresolved_gates"]:
    assert isinstance(gate, str) and len(gate) > 20

# Stock package checksums are evidence references only; their unverified state
# must remain visible and must never be treated as a tested recovery route.
stock = data["stock_firmware_evidence"]
assert stock["package_codename"] == "fire_ru_global"
assert stock["version"].endswith(target["hyperos_build_reported"])
assert re.fullmatch(r"[0-9a-f]{32}", stock["recovery_package_md5"])
assert re.fullmatch(r"[0-9a-f]{32}", stock["fastboot_package_md5"])
assert "neither package was downloaded" in stock["caveat"].lower()
assert "6.6.58" in stock["kernel_release"]

# No redistribution rights are inferred from the source tree's existence.
licenses = data["license_audit"]
assert licenses["result"].startswith("incomplete")
assert "license established" in licenses["prebuilt_kernel_package"]
assert "not established" in licenses["vendor_blobs"]

print(
    f"Candidate inventory: PASS ({len(data['candidates'])} immutable research pins; "
    "six gates explicitly open; no build or flashable release approved)"
)
