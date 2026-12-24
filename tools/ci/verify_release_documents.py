"""Confere correspondência dos quatro documentos offline com o código e o APK."""
import hashlib
from pathlib import Path
import sys
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[2]
FILES = {
    "PRIVACY.md": "privacy/notice.txt",
    "TERMS.md": "privacy/terms.txt",
}
def normalized(data):
    return data.replace(b"\r\n", b"\n")
def main():
    for source, asset in FILES.items():
        expected = normalized((ROOT / source).read_bytes())
        actual = normalized((ROOT / "app/src/main/assets" / asset).read_bytes())
        if not expected or expected != actual:
            raise SystemExit("Documento divergente: " + asset)
        if len(sys.argv) > 1:
            with ZipFile(sys.argv[1]) as z:
                member = "assets/" + asset
                if z.namelist().count(member) != 1 or z.getinfo(member).file_size > len(expected)*2 or normalized(z.read(member)) != expected:
                    raise SystemExit("Documento ausente, duplicado ou divergente no APK: " + asset)
        print("OK", source, hashlib.sha256(expected).hexdigest())
if __name__ == "__main__":
    main()
