"""Stage R5 then apply immutable, hash-checked R6 delta in disposable lab only."""
import base64
import hashlib
import io
import json
import zipfile
from pathlib import Path
from stage_legal_r5_for_android_lab import stage, FIXTURE, ASSETS

OVERLAY = Path(__file__).parent / "fixtures" / "legal-r6-overlay"
ZIP_SHA = '1021acfdf7225afcf92c885e84557c564bb475b6beb2083054984e1f01f2db98'
NAMES = ['infraction_norm_links.json', 'mbft/infractions.json', 'relations/relations.json']
EXPECTED = {'infraction_norm_links.json': 'e5be7d003fe951644564bd8dda4ce5419178fc567143376fe93ded2b9e2ed113', 'ctb/articles.json': 'bad933844fd16d8bbbeb9e1fe958fa579983f3459e167540f38260e1f6fbfbee', 'norms/acts.json': '6c8fb17da84080c0c104c8aed286f23211858083d63099616903d232f76b9d8a', 'relations/relations.json': '4f05f2117bfd9f080dc0d405962a0b0208abe424b4cb2dc8633ebc29fb17b3ed', 'mbft/infractions.json': 'b23e8e1dffb39b4ee609af89b5b3a6ce966b7114e9024f0217d75b44c946d153', 'norms/fulltext/chunk-00.json.gz': '7dc92e5d13ced4b2defea1fc38b3f4cf97be7da2e9e8193958b948a4ff19b884', 'norms/fulltext/chunk-02.json.gz': '446c6bc4f88f684fe33e404b0428d418292b9c7ac939f5bdc14d203115fe5d64', 'norms/fulltext/chunk-10.json.gz': 'ba6d64bf642bcaccc6f278f85d980595cc1b30c9e5fa274ee48f7f522eb6db95', 'norms/fulltext/chunk-03.json.gz': '2ba0db6d5c3bb73652ca8638d9e73efae2c1e25bb2688aabedeb4107ed75a374', 'norms/fulltext/chunk-13.json.gz': '5a94118b591ad880d2a1b0237e5694bea32faa8eaf9f4d8ae9b96ddb34645c07', 'norms/fulltext/chunk-06.json.gz': '0a44bcad461c9a6050997afc70c8faa51afdd6d28b6e1e461a5d9797bfe7a532', 'norms/fulltext/chunk-09.json.gz': 'dca3d0c5fdae2bfdabfca78bf0a4bb5f39ca3aa2f76541a0c1de00922d163959', 'norms/fulltext/chunk-07.json.gz': '7c0652f3cc88ce34abed95482ab1e1545444d0ee5b18192625166db7b21d3479', 'norms/fulltext/chunk-05.json.gz': 'd5b826e26c8fdb39d70cffe165400f27fea998b4901f0b9027943b4593252e27', 'norms/fulltext/chunk-08.json.gz': '22b0062b0e110284d8605055bf381c9b120c06e4436dcdc74f5a29514488d1b5', 'norms/fulltext/manifest.json': 'b00bed422a1fa5bbb9c2de351dd782afc100ad123fda488c9bd6050b7b6d1d31', 'norms/fulltext/chunk-11.json.gz': 'a2de716a6708df7a95954e776329625a51a0f1cf1cdbde17ffa352e4e8f04b3b', 'norms/fulltext/chunk-12.json.gz': '8fd1a3f4bff7e33781c36515addbde97703d652a5e2ccbaeeec8c7470cd4138b', 'norms/fulltext/chunk-01.json.gz': '763ccb7c3594d431470bbbd76da0a83f3a28172eb8c1df74dba6aefd6385ed57', 'norms/fulltext/chunk-04.json.gz': '4a3417c3ed5d6810ffdca886a119b3e3906e4600fca131722f96640977f65e79'}

def main():
    stage(FIXTURE, ASSETS)
    parts = sorted(OVERLAY.glob("part-*.b64"))
    data = base64.b64decode("".join(p.read_text(encoding="ascii") for p in parts), validate=True)
    if hashlib.sha256(data).hexdigest() != ZIP_SHA:
        raise ValueError("R6 overlay hash mismatch")
    with zipfile.ZipFile(io.BytesIO(data)) as z:
        if sorted(z.namelist()) != NAMES or any(i.file_size > 12_000_000 for i in z.infolist()):
            raise ValueError("Unexpected R6 overlay entries")
        for name in NAMES:
            payload = z.read(name)
            if hashlib.sha256(payload).hexdigest() != EXPECTED[name]:
                raise ValueError("R6 asset hash mismatch")
            (ASSETS / name).write_bytes(payload)
    for name, digest in EXPECTED.items():
        if hashlib.sha256((ASSETS / name).read_bytes()).hexdigest() != digest:
            raise ValueError("R6 final asset mismatch " + name)
    print("R6 LAB ONLY: exact asset hashes verified, 3290 texts / 415 MBFT / 1606 relations / 1234 links")
if __name__ == "__main__":
    main()
