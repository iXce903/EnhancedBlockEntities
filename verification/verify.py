"""Check the shipped Fabric jars against both isolated client runs."""
from pathlib import Path
import hashlib
import json
import zipfile

here = Path(__file__).resolve().parent
root = here.parent
libs = root / "build/libs"
version = next(line.split("=", 1)[1] for line in (root / "gradle.properties").read_text().splitlines()
               if line.startswith("mod_version="))
for props in sorted((root / "versions").glob("*/gradle.properties")):
    mc = props.parent.name
    release = f"{version}+{mc}"
    jar = libs / f"enhancedblockentities-{release}.jar"
    digest = hashlib.sha256(jar.read_bytes()).hexdigest()
    with zipfile.ZipFile(jar) as archive:
        assert archive.testzip() is None
        metadata = json.loads(archive.read("fabric.mod.json"))
        assert metadata["version"] == release and metadata["depends"]["minecraft"] == mc
        assert metadata["environment"] == "client" and "matlib" not in metadata["depends"]
        assert metadata["accessWidener"] in archive.namelist()
        assert metadata["icon"] in archive.namelist()
        for config in metadata["mixins"]:
            data = json.loads(archive.read(config))
            for mixin in data["client"]:
                assert (data["package"]+"."+mixin).replace(".", "/")+".class" in archive.namelist()
    with zipfile.ZipFile(libs / f"{jar.stem}-sources.jar") as sources:
        assert any(name.endswith("/EnhancedBlockEntities.java") for name in sources.namelist())
    for suffix in ("", "-sodium"):
        label = release + suffix
        assert (here / f"{label}.result").read_text().split() == [label, "PASS", digest], label
        log = (here / f"{label}.log").read_bytes()
        assert b"PROBE DONE" in log and b"PROBE FAIL" not in log, label
        assert not any(w in log for w in (b"Missing texture references", b"Duplicate sprite", b"Mixin apply failed")), label
    print(mc, "PASS", digest)
