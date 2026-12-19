#!/usr/bin/env python3
"""Validate pinned research candidates without treating them as build-approved sources."""
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
data = json.loads((ROOT / "device/candidate_sources.json").read_text())
lock = json.loads((ROOT / "device/sources.lock.json").read_text())
target = json.loads((ROOT / "device/target.json").read_text())

assert data["status"] == "research_only_not_build_approved"
assert data["target"]["model"] == target["exact_model_number_reported"] == lock["device"]["model"]
assert data["policy"]["build_enabled"] is False
assert data["policy"]["sources_lock_must_remain_empty"] is True
assert data["policy"]["flashable_artifacts_available"] is False
assert lock["build_enabled"] is False and lock["sources"] == []
assert len(data["candidates"]) >= 3
roles = set()
for item in data["candidates"]:
    assert item["role"] not in roles, f"duplicate candidate role: {item['role']}"
    roles.add(item["role"])
    assert re.fullmatch(r"[0-9a-f]{40}", item["commit"]), item["repository"]
    assert item["repository"].count("/") == 1
    assert item["ref"] and item["target_evidence"] and item["limitations"]
assert len(data["unresolved_gates"]) >= 5
print(f"Candidate inventory: PASS ({len(data['candidates'])} immutable research pins; build gate remains closed)")
