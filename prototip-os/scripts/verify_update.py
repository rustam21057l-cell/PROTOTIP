#!/usr/bin/env python3
"""Verify a signed PROTOTIP APK release manifest and its artifact.

The detached signature is checked over the exact manifest bytes before JSON is parsed.
Requires OpenSSL 3-compatible pkeyutl and an Ed25519 public key in PEM format.
"""
import argparse
import hashlib
import json
import subprocess
import sys
from pathlib import Path


def fail(message: str) -> int:
    print(f"VERIFY FAILED: {message}", file=sys.stderr)
    return 1


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--manifest", required=True, type=Path)
    parser.add_argument("--signature", required=True, type=Path)
    parser.add_argument("--public-key", required=True, type=Path)
    parser.add_argument("--artifact", required=True, type=Path)
    parser.add_argument("--expected-package", default="com.rustam.prototip")
    args = parser.parse_args()

    for item in (args.manifest, args.signature, args.public_key, args.artifact):
        if not item.is_file():
            return fail(f"missing file: {item}")

    raw = args.manifest.read_bytes()
    try:
        result = subprocess.run(
            ["openssl", "pkeyutl", "-verify", "-pubin", "-inkey", str(args.public_key),
             "-rawin", "-in", str(args.manifest), "-sigfile", str(args.signature)],
            check=False, capture_output=True, text=True,
        )
    except FileNotFoundError:
        return fail("OpenSSL is not installed")
    if result.returncode != 0:
        return fail("manifest signature is invalid")

    try:
        manifest = json.loads(raw)
    except (UnicodeDecodeError, json.JSONDecodeError):
        return fail("manifest is not valid UTF-8 JSON")

    required = {"schema_version", "package_name", "version_code", "artifact", "size_bytes", "sha256"}
    if not required.issubset(manifest):
        return fail("manifest is missing required fields")
    if manifest["schema_version"] != 1:
        return fail("unsupported manifest schema")
    if manifest["package_name"] != args.expected_package:
        return fail("package name does not match expected application")
    if not isinstance(manifest["version_code"], int) or manifest["version_code"] < 1:
        return fail("invalid version_code")
    if not isinstance(manifest["size_bytes"], int) or manifest["size_bytes"] < 1:
        return fail("invalid size_bytes")
    expected = manifest["sha256"]
    if not isinstance(expected, str) or len(expected) != 64 or any(c not in "0123456789abcdef" for c in expected.lower()):
        return fail("invalid SHA-256 value")

    data = args.artifact.read_bytes()
    if len(data) != manifest["size_bytes"]:
        return fail("artifact byte length mismatch")
    actual = hashlib.sha256(data).hexdigest()
    if actual.lower() != expected.lower():
        return fail("artifact SHA-256 mismatch")

    print(f"VERIFIED: {manifest['package_name']} versionCode={manifest['version_code']}")
    print(f"SHA-256: {actual}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
