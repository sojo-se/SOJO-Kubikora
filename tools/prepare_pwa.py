#!/usr/bin/env python3
"""Generates precache-manifest.js and stamps sw.js for the Kubikora PWA build."""

import hashlib
import pathlib
import sys


def main() -> None:
    if len(sys.argv) != 2:
        raise SystemExit("Usage: prepare_pwa.py <pwa-dist-dir>")

    root = pathlib.Path(sys.argv[1]).resolve()
    files = sorted(
        path.relative_to(root).as_posix()
        for path in root.rglob("*")
        if path.is_file()
        and not path.name.startswith(".")
        and path.name not in {"sw.js", "precache-manifest.js"}
    )

    manifest_path = root / "precache-manifest.js"
    with manifest_path.open("w", encoding="utf-8", newline="\n") as handle:
        handle.write("self.APP_PRECACHE_URLS = [\n")
        for name in files:
            handle.write(f"  './{name}',\n")
        handle.write("];\n")

    digest = hashlib.sha256()
    for name in files:
        digest.update(name.encode("utf-8"))
        digest.update((root / name).read_bytes())

    sw_path = root / "sw.js"
    sw_bytes = sw_path.read_bytes()
    digest.update(sw_bytes)
    version = digest.hexdigest()[:12]
    sw_text = sw_bytes.decode("utf-8").replace("__CACHE_VERSION__", version)
    if "__CACHE_VERSION__" in sw_text:
        raise SystemExit("Could not stamp the service worker cache version.")

    with sw_path.open("w", encoding="utf-8", newline="\n") as handle:
        handle.write(sw_text)

    print(f"Kubikora PWA precache: {len(files)} files, cache {version}")


if __name__ == "__main__":
    main()
