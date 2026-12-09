from pathlib import Path
import hashlib
import json
import re
import shutil
import zipfile

ROOT = Path(__file__).resolve().parents[1]
VERSION = re.search(r"^version = '([^']+)'", (ROOT / "build.gradle").read_text(), re.M)[1]
NAME = f"MCSplit-{VERSION}-fabric-1.20.1"
OUT = ROOT / "release"
DIST = OUT / NAME
MOD = ROOT / "build" / "libs" / f"mcsplit-mc1.20.1-{VERSION}.jar"
SOURCES = ROOT / "build" / "libs" / f"mcsplit-mc1.20.1-{VERSION}-sources.jar"

with zipfile.ZipFile(MOD) as jar:
    metadata = json.loads(jar.read("fabric.mod.json"))
    assert metadata["version"] == VERSION
    assert metadata["depends"]["minecraft"] == "1.20.1"
    assert metadata["depends"]["java"] == ">=17"
    assert metadata["authors"] == ["O_O"]
    assert jar.read(metadata["icon"]) == (ROOT / "icon.png").read_bytes()
    assert not any(any(test in p for test in ("SmokeTest", "EquipmentTest", "TrinketsTest", "CuriosTest", "PlayerManagerAccessor")) for p in jar.namelist())
    assert b"method_20543" in jar.read("dev/mcsplit/mixin/GameMenuScreenMixin.class")
    assert b"method_1466" in jar.read("dev/mcsplit/mixin/KeyboardMixin.class")
    assert int.from_bytes(jar.read("dev/mcsplit/MCSplit.class")[6:8], "big") == 61

(DIST / "mods").mkdir(parents=True, exist_ok=True)
shutil.copy2(MOD, DIST / "mods" / MOD.name)
for name in ["README.md", "README.de.md", "LICENSE", "RELEASE_NOTES.md", "VERSIONING.md", "AGENTS.md", "icon.png"]:
    shutil.copy2(ROOT / name, DIST / name)

distribution = OUT / f"{NAME}.zip"
with zipfile.ZipFile(distribution, "w", zipfile.ZIP_DEFLATED) as archive:
    for path in sorted(DIST.rglob("*")):
        if path.is_file():
            archive.write(path, path.relative_to(OUT))

source_archive = OUT / f"MCSplit-{VERSION}-mc1.20.1-source.zip"
source_files = []
for folder in ["src", "gradle", "scripts", ".github"]:
    source_files.extend(p for p in (ROOT / folder).rglob("*") if p.is_file() and "__pycache__" not in p.parts)
source_files.extend(ROOT / name for name in [
    ".gitignore", ".gitattributes", "build.gradle", "settings.gradle", "gradle.properties",
    "gradlew", "gradlew.bat", "build.ps1", "README.md", "README.de.md", "LICENSE", "RELEASE_NOTES.md", "VERSIONING.md", "AGENTS.md", "icon.png",
])
with zipfile.ZipFile(source_archive, "w", zipfile.ZIP_DEFLATED) as archive:
    for path in sorted(source_files):
        archive.write(path, Path(f"MCSplit-{VERSION}-mc1.20.1") / path.relative_to(ROOT))

shutil.copy2(MOD, OUT / MOD.name)
shutil.copy2(SOURCES, OUT / SOURCES.name)
assets = [OUT / MOD.name, OUT / SOURCES.name, distribution, source_archive]
checksums = OUT / f"MCSplit-{VERSION}-mc1.20.1-SHA256SUMS.txt"
checksums.write_text("".join(hashlib.sha256(p.read_bytes()).hexdigest() + "  " + p.name + "\n" for p in assets), encoding="utf-8")
for path in [distribution, source_archive]:
    with zipfile.ZipFile(path) as archive:
        assert archive.testzip() is None
for path in [*assets, checksums]:
    print(path)
