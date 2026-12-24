"""Materialize the immutable R5 staging snapshot only in a disposable lab checkout.

Never use as a production publication/promotion step.
"""
from __future__ import annotations
import hashlib
import io
import json
from pathlib import Path
import stat
import zipfile

ROOT = Path(__file__).resolve().parents[2]
FIXTURE = ROOT / "tools" / "ci" / "fixtures" / "legal-r5"
ASSETS = ROOT / "app" / "src" / "main" / "assets"
ZIP_SHA256 = "aa67a2434de73ca631d81db7601bece6410afe74291076a7f59860c9f3fac51e"
NAMES = {
    "ctb/articles.json", "mbft/infractions.json", "relations/relations.json",
    "norms/acts.json", "norms/fulltext/manifest.json", "infraction_norm_links.json",
    *(f"norms/fulltext/chunk-{i:02d}.json.gz" for i in range(14)),
}

def stage(fixture: Path, assets: Path) -> None:
    parts = [fixture / f"part-{i:02d}.bin" for i in range(10)]
    expected_sizes = [480000] * 9 + [93015]
    for path, size in zip(parts, expected_sizes):
        if path.stat().st_size != size:
            raise ValueError(f"Unexpected fixture part size: {path.name}")
    data = b"".join(p.read_bytes() for p in parts)
    if hashlib.sha256(data).hexdigest() != ZIP_SHA256:
        raise ValueError("R5 snapshot hash mismatch")
    with zipfile.ZipFile(io.BytesIO(data)) as z:
        infos = z.infolist()
        if len(infos) != len(NAMES) or {i.filename for i in infos} != NAMES:
            raise ValueError("R5 exact asset allowlist mismatch")
        if any(i.file_size > 12_000_000 or stat.S_ISLNK(i.external_attr >> 16) for i in infos):
            raise ValueError("Unexpected size or symlink in R5 snapshot")
        payloads = {i.filename: z.read(i) for i in infos}
    c = json.loads(payloads["norms/acts.json"])
    mb = json.loads(payloads["mbft/infractions.json"])
    rel = json.loads(payloads["relations/relations.json"])
    links = json.loads(payloads["infraction_norm_links.json"])
    m = json.loads(payloads["norms/fulltext/manifest.json"])
    codes = {r["code"] for r in mb["records"]}
    acts = {r["id"] for r in c["records"]}
    if not (len(acts) == c["recordCount"] == m["recordCount"] == 3290
            and len(codes) == 415 and rel["recordCount"] == 1606
            and links["recordCount"] == 1233
            and rel["mbftVersion"] == mb["version"] == links["mbftVersion"]
            and links["catalogVersion"] == c["version"] == m["catalogVersion"]):
        raise ValueError("Unexpected R5 dataset count/version")
    for name, payload in payloads.items():
        dest = assets / name
        dest.parent.mkdir(parents=True, exist_ok=True)
        dest.write_bytes(payload)
        if hashlib.sha256(dest.read_bytes()).digest() != hashlib.sha256(payload).digest():
            raise IOError(f"R5 output verification failed: {name}")
    for stale in (assets / "norms" / "fulltext").glob("chunk-*.json.gz"):
        if stale.relative_to(assets).as_posix() not in NAMES:
            stale.unlink()
    print("R5 LAB ONLY: 3290 normative texts / 415 MBFT / 1606 relations / 1233 links")

if __name__ == "__main__":
    stage(FIXTURE, ASSETS)
