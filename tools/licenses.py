"""Sincroniza os avisos selecionados e compara os bytes distribuídos, sem acesso à rede."""
import argparse
import hashlib
from pathlib import Path
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "app/src/main/assets/licenses"
PIN_10 = "cd63d04a77f62937d78f3b5bb557660bcdf992aea838a1d4a4467fdf5ec13ec0"
PIN_11 = "9ba2ad0303c6652a713aef675e431ea64b68eee0ca872fdae4d33e86a08b1e2c"


def expected():
    epil = (ROOT / "LICENSE").read_text(encoding="utf-8")
    historic = (ROOT / "docs/licencas/EPIL-1.0.txt").read_text(encoding="utf-8")
    if hashlib.sha256(historic.encode()).hexdigest() != PIN_10:
        raise ValueError("O texto histórico da EPIL-1.0 diverge da referência")
    if hashlib.sha256(epil.encode()).hexdigest() != PIN_11:
        raise ValueError("O texto da EPIL-1.1 diverge da referência do projeto")
    sections = [(ROOT / "LICENSES/NOTICES.txt").read_text(encoding="utf-8").rstrip()]
    for file in sorted((ROOT / "LICENSES").glob("*.txt")):
        if file.name != "NOTICES.txt":
            content = file.read_text(encoding="utf-8")
            if not content.strip():
                raise ValueError(f"Licença vazia: {file.name}")
            sections.append(file.name + "\n\n" + content.rstrip())
    return {"EPIL-1.0.txt": historic, "EPIL-1.1.txt": epil, "THIRD_PARTY.txt": "\n\n".join(sections) + "\n"}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    options = parser.add_mutually_exclusive_group()
    options.add_argument("--sync", action="store_true")
    options.add_argument("--apk", type=Path)
    args = parser.parse_args()
    for name, text in expected().items():
        asset = ASSETS / name
        raw = text.encode("utf-8")
        if args.sync:
            ASSETS.mkdir(parents=True, exist_ok=True)
            asset.write_bytes(raw)
        if asset.read_text(encoding="utf-8") != text:
            raise ValueError(f"Aviso divergente: {name}. Revise e use --sync.")
        if args.apk:
            entry = "assets/licenses/" + name
            with ZipFile(args.apk) as apk:
                if apk.namelist().count(entry) != 1:
                    raise ValueError(f"Aviso ausente ou duplicado: {name}")
                # Nenhum arquivo é extraído. Aceita apenas as quebras de linha locais.
                if apk.getinfo(entry).file_size > 2 * len(raw):
                    raise ValueError(f"Tamanho inesperado: {name}")
                if apk.read(entry).replace(b"\r\n", b"\n") != raw:
                    raise ValueError(f"Conteúdo divergente no APK: {name}")
        print("OK", name, hashlib.sha256(raw).hexdigest())


if __name__ == "__main__":
    main()
