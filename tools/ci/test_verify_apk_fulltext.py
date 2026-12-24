import gzip
import hashlib
import json
from pathlib import Path
import tempfile
import unittest
from zipfile import ZipFile

from tools.ci.verify_apk_fulltext import PREFIX, verify_apk


class ApkFullTextTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.root = Path(self.tmp.name)
        self.manifest = self.root / "manifest.json"
        self.apk = self.root / "app.apk"
        self.name = "chunk-00.json.gz"
        self.raw = json.dumps({"catalogVersion": "fixture", "records": [
            {"actId": "act-1", "text": "Texto oficial de teste"}
        ]}).encode()
        self.manifest.write_text(json.dumps({
            "catalogVersion": "fixture", "recordCount": 1, "chunks": [{
                "file": self.name, "recordCount": 1,
                "contentSha256": hashlib.sha256(self.raw).hexdigest().upper()
            }]
        }), encoding="utf-8")

    def build(self, entries, manifest=None):
        with ZipFile(self.apk, "w") as archive:
            archive.writestr(PREFIX + "manifest.json",
                             self.manifest.read_bytes() if manifest is None else manifest)
            for name, raw in entries:
                archive.writestr(PREFIX + name, raw)

    def test_gzip_and_aapt_json(self):
        for name, data, kind in [
            (self.name, gzip.compress(self.raw), "gzip"),
            (self.name.removesuffix(".gz"), self.raw, "aapt-json"),
        ]:
            with self.subTest(kind=kind):
                self.build([(name, data)])
                result = verify_apk(self.apk, self.manifest)
                self.assertEqual(1, result[kind])
                self.assertEqual(1, result["records"])

    def test_missing_or_ambiguous_chunk(self):
        for entries in ([], [(self.name, gzip.compress(self.raw)),
                              (self.name.removesuffix(".gz"), self.raw)]):
            self.build(entries)
            with self.assertRaisesRegex(ValueError, "Missing or ambiguous"):
                verify_apk(self.apk, self.manifest)

    def test_hash_mismatch(self):
        self.build([(self.name.removesuffix(".gz"), self.raw + b" ")])
        with self.assertRaisesRegex(ValueError, "hash mismatch"):
            verify_apk(self.apk, self.manifest)

    def test_corrupt_gzip(self):
        self.build([(self.name, self.raw)])
        with self.assertRaises(gzip.BadGzipFile):
            verify_apk(self.apk, self.manifest)

    def test_altered_manifest(self):
        self.build([(self.name, gzip.compress(self.raw))], manifest=b"{}")
        with self.assertRaisesRegex(ValueError, "manifest differs"):
            verify_apk(self.apk, self.manifest)

    def test_extra_chunk(self):
        self.build([(self.name, gzip.compress(self.raw)), ("chunk-99.json", self.raw)])
        with self.assertRaisesRegex(ValueError, "Unexpected"):
            verify_apk(self.apk, self.manifest)


if __name__ == "__main__":
    unittest.main()
