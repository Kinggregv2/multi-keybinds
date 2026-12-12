#!/usr/bin/env python3
"""Gathers the built jars into dist/ with one file per Minecraft release and loader, plus builds.json.

Run after `./gradlew build` and `(cd legacy && ./gradlew build)`. Usage: scripts/collect_release.py <mod_version>

builds.json (read by MC OS and its updater):
{"mod_version": "1.2.0",
 "builds": [{"minecraft": "1.21.1", "loader": "fabric",
             "files": [{"name": "multi-keybinds-1.2.0+1.21.1-fabric.jar", "sha512": "..."}, ...],
             "modrinth_requires": []}]}
One entry per exact Minecraft release; several entries can share the same jar contents.
Loader "fabric" is Fabric Loader (1.14 and newer); "ornithe" is Fabric Loader with Ornithe's
intermediary mappings (the legacy/ build, versions before 1.14).
"""
import hashlib
import json
import pathlib
import shutil
import sys
import tomllib

ROOT = pathlib.Path(__file__).resolve().parent.parent
# (build directory, loader)
BUILDS = [(ROOT, "fabric"), (ROOT / "legacy", "ornithe")]
MODS = ["multi-keybinds", "keybind-profiles"]


def main() -> None:
    mod_version = sys.argv[1]
    dist = ROOT / "dist"
    shutil.rmtree(dist, ignore_errors=True)
    dist.mkdir()
    builds = []
    for build_dir, loader in BUILDS:
        builds += collect(build_dir, loader, mod_version, dist)
    (dist / "builds.json").write_text(json.dumps({"mod_version": mod_version, "builds": builds}, indent=2) + "\n")
    print(f"{len(builds)} Minecraft releases, {len(list(dist.glob('*.jar')))} jars in {dist}")


def collect(build_dir: pathlib.Path, loader: str, mod_version: str, dist: pathlib.Path) -> list:
    props = tomllib.loads((build_dir / "stonecutter.properties.toml").read_text())
    builds = []
    for node, settings in props.items():
        if not isinstance(settings, dict) or "mod" not in settings:
            continue
        releases = settings["mod"]["mc_releases"]
        for release in releases:
            files = []
            for mod in MODS:
                built = build_dir / mod / "versions" / node / "build" / "libs" / f"{mod}-{mod_version}+{node}.jar"
                if not built.is_file():
                    sys.exit(f"missing {built}")
                name = f"{mod}-{mod_version}+{release}-{loader}.jar"
                shutil.copyfile(built, dist / name)
                files.append({"name": name, "sha512": hashlib.sha512(built.read_bytes()).hexdigest()})
            builds.append({"minecraft": release, "loader": loader, "files": files, "modrinth_requires": []})
    return builds


if __name__ == "__main__":
    main()
