"""Verify the M5 JAR, its target artifacts and v4 payload regression."""
from collections import Counter
from hashlib import sha256
from pathlib import Path
from zipfile import ZipFile
import json
import re
import sys
import tomllib

from PIL import Image
from catalog import NS, read, vanilla_archive

root = Path(__file__).resolve().parents[2]
mods = Path(sys.argv[1])
version = re.search(r"^mod_version=(.+)$", (root / "gradle.properties").read_text(), re.M)[1]
manifest = (root / "build/tmp/createMinecraftArtifacts/nfrt_artifact_manifest.properties").read_text()
assert set(re.findall(r"net.neoforged\\:neoforge\\:([^\\]+)", manifest)) == {"21.1.219"}
assert vanilla_archive(root).name.startswith("neoforge-21.1.219-")
libs = root / "build/libs"
path = libs / f"{NS}-1.21.1-{version}.jar"
metadata = "META-INF/neoforge.mods.toml"
with ZipFile(path) as jar, ZipFile(libs / f"{NS}-1.21.1-20261214v4.jar") as previous:
    assert jar.testzip() is None
    names = jar.namelist()
    assert all(n in names for n in previous.namelist() if n.endswith(".png"))
    assert len(names) == len(set(names))
    differences = [name for name in previous.namelist() if name.endswith(".png") and jar.read(name) != previous.read(name)]
    assert not differences, differences
    meta = tomllib.loads(jar.read(metadata).decode())
    assert meta["mods"][0]["version"] == version
    deps = {d["modId"]: d for d in meta["dependencies"][NS]}
    assert deps["minecraft"]["versionRange"] == "[1.21.1]"
    assert deps["neoforge"]["versionRange"] == "[21.1.219,21.2)"
    assert deps["patchouli"]["type"] == "optional"
    for namespace in ("flavor_immersed_daily", "flavor_immersed_daily_argo"):
        upstream, = mods.glob(f"{namespace}-1.21.1-*.jar")
        with ZipFile(upstream) as dependency:
            declaration = tomllib.loads(dependency.read(metadata).decode())
        assert any(d["modId"] == "neoforge" and d["versionRange"] == "[21.1.219,)"
                   for group in declaration["dependencies"].values() for d in group)
        assert deps[namespace]["type"] == "required"
        print(upstream.name, sha256(upstream.read_bytes()).hexdigest())
    output = Counter()
    for name in names:
        if name.endswith(".json"):
            json.loads(jar.read(name))
        if name.endswith(".png"):
            with jar.open(name) as stream:
                Image.open(stream).verify()
        if name.endswith(".class"):
            assert int.from_bytes(jar.read(name)[6:8], "big") == 65
        if not name.endswith("/") and name.startswith(("assets/", "data/")):
            output[name.split("/")[2]] += 1
    def contains(kind, id):
        domain, name = id.split(":") if ":" in id else (NS, id)
        return f"assets/{domain}/{kind}/{name}.json" in names
    registry = read(root / "content/shore_registry.json")
    assert len(registry["blocks"]) == 21
    for id in registry["blocks"]:
        assert contains("blockstates", id)
        assert contains("models/item", id)
    matrix = read(root / "SHOAL_SPECIES_MATRIX.json")
    assert len({row["entity"] for row in matrix}) == 55
    assert output["coastal_species"] == 55
    assert len(read(root / "BURROW_SPECIES_MAPPING.json")["species"]) == 8
    assert len(read(root / "REEF_STRUCTURE_MANIFEST.json")["structures"]) == 12
print("Verified retained artwork against v4.")
print(dict(sorted(output.items())))
print(path.name, sha256(path.read_bytes()).hexdigest())
