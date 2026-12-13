#!/usr/bin/env python3
"""Gathers the built jars into dist/ with one file per Minecraft release and loader, plus builds.json.

Run after `./gradlew build`. Usage: scripts/collect_release.py <mod_version>

builds.json (read by MC OS and its updater):
{"mod_version": "1.2.0",
 "builds": [{"minecraft": "1.21.1", "loader": "fabric",
             "files": [{"name": "multi-keybinds-1.2.0+1.21.1-fabric.jar", "sha512": "..."}, ...],
             "modrinth_requires": []}]}
One entry per exact Minecraft release; several entries can share the same jar contents.
"""
import hashlib
import json
import pathlib
import shutil
import sys
import tomllib

ROOT = pathlib.Path(__file__).resolve().parent.parent
MODS = ["multi-keybinds", "keybind-profiles"]


def main() -> None:
    mod_version = sys.argv[1]
    props = tomllib.loads((ROOT / "stonecutter.properties.toml").read_text())
    dist = ROOT / "dist"
    shutil.rmtree(dist, ignore_errors=True)
    dist.mkdir()
    builds = []
    for node, settings in props.items():
        if not isinstance(settings, dict) or "mod" not in settings:
            continue
        loader = settings.get("mod", {}).get("loader", "fabric")
        releases = settings["mod"]["mc_releases"]
        for release in releases:
            files = []
            for mod in MODS:
                built = ROOT / mod / "versions" / node / "build" / "libs" / f"{mod}-{mod_version}+{node}.jar"
                if not built.is_file():
                    sys.exit(f"missing {built}")
                name = f"{mod}-{mod_version}+{release}-{loader}.jar"
                shutil.copyfile(built, dist / name)
                files.append({"name": name, "sha512": hashlib.sha512(built.read_bytes()).hexdigest()})
            builds.append({"minecraft": release, "loader": loader, "files": files, "modrinth_requires": []})
    (dist / "builds.json").write_text(json.dumps({"mod_version": mod_version, "builds": builds}, indent=2) + "\n")
    print(f"{len(builds)} Minecraft releases, {len(list(dist.glob('*.jar')))} jars in {dist}")


if __name__ == "__main__":
    main()
