"""Validate actual APK full-text assets, including AAPT's gzip representation."""
from __future__ import annotations

import argparse
import gzip
import hashlib
import json
from pathlib import Path
import re
from zipfile import ZipFile

PREFIX = "assets/norms/fulltext/"
SOURCE = Path("app/src/main/assets/norms/fulltext/manifest.json")


def require(condition: bool, message: str) -> None:
    if not condition:
        raise ValueError(message)


def verify_apk(apk: Path, source_manifest: Path = SOURCE) -> dict:
    expected = source_manifest.read_bytes()
    manifest = json.loads(expected)
    counts = {"gzip": 0, "aapt-json": 0}
    seen_files = set()
    seen_acts = set()
    with ZipFile(apk) as archive:
        names = archive.namelist()
        manifest_path = PREFIX + "manifest.json"
        require(names.count(manifest_path) == 1, "Missing or duplicate APK full-text manifest")
        require(archive.read(manifest_path) == expected, "APK manifest differs from source")
        for chunk in manifest["chunks"]:
            file = chunk["file"]
            require(re.fullmatch(r"chunk-[0-9]+\.json\.gz", file) is not None,
                    "Unsafe chunk filename")
            original = PREFIX + file
            plain = original.removesuffix(".gz")
            require(original not in seen_files and plain not in seen_files,
                    "Duplicate manifest chunk: " + file)
            seen_files.update((original, plain))
            require(names.count(original) + names.count(plain) == 1,
                    "Missing or ambiguous APK chunk: " + file)
            if original in names:
                raw = gzip.decompress(archive.read(original))
                counts["gzip"] += 1
            else:
                raw = archive.read(plain)
                counts["aapt-json"] += 1
            require(hashlib.sha256(raw).hexdigest().upper() == chunk["contentSha256"],
                    "APK chunk hash mismatch: " + file)
            payload = json.loads(raw)
            require(payload["catalogVersion"] == manifest["catalogVersion"],
                    "APK chunk catalog mismatch: " + file)
            records = payload["records"]
            require(len(records) == chunk["recordCount"], "APK chunk count mismatch: " + file)
            for record in records:
                ident = record["actId"]
                require(ident not in seen_acts, "Duplicate APK text ID: " + ident)
                require(bool(record["text"].strip()), "Empty APK text: " + ident)
                seen_acts.add(ident)
        unexpected = [n for n in names if n.startswith(PREFIX + "chunk-") and n not in seen_files]
        require(not unexpected, "Unexpected APK full-text chunks")
    require(len(seen_acts) == manifest["recordCount"], "APK full-text count mismatch")
    return {"chunks": sum(counts.values()), "records": len(seen_acts), **counts}


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("apk", type=Path)
    args = parser.parse_args()
    print(json.dumps(verify_apk(args.apk), sort_keys=True))
