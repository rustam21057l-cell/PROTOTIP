#!/usr/bin/env python3
"""Fail-closed checks for the current PROTOTIP OS research stage."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
lock = json.loads((ROOT / "device/sources.lock.json").read_text())
target = json.loads((ROOT / "device/target.json").read_text())

assert lock["device"]["model"] == target["exact_model_number_reported"]
assert lock["device"]["codename"] == target["codename_provisional"] == "heat"
assert lock["device"]["codename_verified_on_device"] is False
assert target["device_codename_verified_on_device"] is False
assert lock["build_enabled"] is False
assert lock["sources"] == []
assert target["flashable_artifacts_available"] is False

required = set(lock.get("required_before_enable", []))
assert len(required) >= 5, "Source lock must retain explicit build prerequisites"
print("PROTOTIP OS gate: PASS (research-only; ROM build remains disabled)")
