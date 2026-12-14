#!/usr/bin/env python3
"""Google Play 출시 노트를 자동으로 만든다(iOS fastlane/release_notes.rb `app_store`와 같은 규칙).

사용: fastlane/release_notes.py <출력 폴더> [버전]
- 버전을 주지 않으면 build-logic AndroidConfig.VERSION_NAME을 읽는다.
- <출력 폴더>/whatsnew-ko-KR 파일을 만든다(upload-google-play `whatsNewDirectory` 형식).
"""
import hashlib
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CONFIG_PATH = os.path.join(ROOT, "fastlane", "release_notes.yml")
CATALOG_PATH = os.path.join(ROOT, "build-logic", "src", "main", "kotlin", "io", "festicore", "buildlogic", "Catalog.kt")
LOCALE = "ko-KR"
PLAY_LIMIT = 500


def candidates(path=CONFIG_PATH, locale=LOCALE):
    """release_notes.yml의 `|-` 블록 목록을 읽는다(PyYAML 없이 이 파일 형식만 읽는다)."""
    notes, current, in_locale = [], None, False
    for raw in open(path, encoding="utf-8").read().splitlines():
        if raw.strip().startswith("#") or not raw.strip():
            continue
        if raw == f"  {locale}:":
            in_locale = True
            continue
        if not in_locale:
            continue
        if raw.startswith("    - |-"):
            if current is not None:
                notes.append("\n".join(current))
            current = []
        elif raw.startswith("      ") and current is not None:
            current.append(raw[6:])
        else:
            break
    if current:
        notes.append("\n".join(current))
    return notes


def play_store(version, path=CONFIG_PATH):
    notes = candidates(path)
    if not notes:
        raise SystemExit("Play 출시 노트 문구가 비어 있다")
    index = int(hashlib.sha256(f"{version}:{LOCALE}".encode()).hexdigest(), 16) % len(notes)
    text = notes[index].replace("%{version}", version).strip()
    if len(text) > PLAY_LIMIT:
        raise SystemExit(f"Play 출시 노트가 {PLAY_LIMIT}자를 넘는다")
    return text


def version_name(path=CATALOG_PATH):
    match = re.search(r'VERSION_NAME\s*=\s*"([^"]+)"', open(path, encoding="utf-8").read())
    if not match:
        raise SystemExit("AndroidConfig.VERSION_NAME을 찾지 못했다")
    return match.group(1)


def main(argv):
    if len(argv) > 1 and argv[1] in ("-h", "--help"):
        print(__doc__.strip())
        return
    if len(argv) not in (2, 3):
        raise SystemExit("사용법: fastlane/release_notes.py <출력 폴더> [버전]")
    out_dir = argv[1]
    version = argv[2] if len(argv) == 3 else version_name()
    os.makedirs(out_dir, exist_ok=True)
    with open(os.path.join(out_dir, f"whatsnew-{LOCALE}"), "w", encoding="utf-8") as f:
        f.write(play_store(version))
    print(play_store(version))


if __name__ == "__main__":
    main(sys.argv)
