#!/usr/bin/env python3
"""ADB UI helpers for release-smoke on CI (no instrumentation / run-as on release APK)."""
from __future__ import annotations

import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path

DUMP_REMOTE = "/sdcard/uidump.xml"
DUMP_LOCAL = Path("/tmp/uidump.xml")


def run_adb(*args: str, check: bool = True) -> subprocess.CompletedProcess[str]:
    return subprocess.run(
        ["adb", *args],
        check=check,
        text=True,
        capture_output=True,
    )


def ui_dump_text() -> str:
    run_adb("shell", "uiautomator", "dump", DUMP_REMOTE, check=False)
    run_adb("pull", DUMP_REMOTE, str(DUMP_LOCAL), check=False)
    if not DUMP_LOCAL.is_file():
        return ""
    return DUMP_LOCAL.read_text(encoding="utf-8", errors="replace")


def _nodes_from_dump(dump: str) -> list[ET.Element]:
    try:
        root = ET.fromstring(dump)
    except ET.ParseError:
        return []
    return list(root.iter("node"))


def find_tap_center(
    dump: str,
    *,
    text: str | None = None,
    desc: str | None = None,
    contains: bool = True,
) -> tuple[int, int] | None:
    target = text or desc or ""
    for node in _nodes_from_dump(dump):
        node_text = node.attrib.get("text", "")
        node_desc = node.attrib.get("content-desc", "")
        haystack = node_text if text is not None else node_desc
        if contains:
            if target not in haystack:
                continue
        else:
            if haystack != target:
                continue
        bounds = node.attrib.get("bounds", "")
        m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds)
        if not m:
            continue
        x1, y1, x2, y2 = (int(m.group(i)) for i in range(1, 5))
        return (x1 + x2) // 2, (y1 + y2) // 2
    return None


def tap_center(x: int, y: int) -> None:
    run_adb("shell", "input", "tap", str(x), str(y))


def screen_wh() -> tuple[int, int]:
    proc = run_adb("shell", "wm", "size", check=False)
    w, h = 1080, 2340
    for line in (proc.stdout or "").splitlines():
        if "x" in line:
            parts = line.split()[-1].split("x")
            if len(parts) == 2 and parts[0].isdigit() and parts[1].isdigit():
                w, h = int(parts[0]), int(parts[1])
    return w, h


def dismiss_system_anr() -> None:
    """Best-effort dismiss Pixel Launcher / system ANR overlays on CI emulators."""
    w, h = screen_wh()
    # Dialog buttons are usually mid-screen on Pixel emulators.
    tap_center(w // 2, h * 58 // 100)
    time.sleep(0.2)
    for label in ("Wait", "انتظر", "Close app", "إغلاق التطبيق"):
        dump = ui_dump_text()
        center = find_tap_center(dump, text=label, contains=True)
        if center:
            tap_center(*center)
            time.sleep(0.35)


def fallback_onboarding_tap() -> None:
    w, h = screen_wh()
    # Skip is `Arrangement.End` (physical left in RTL). Try both corners.
    tap_center(w * 14 // 100, h * 9 // 100)
    time.sleep(0.2)
    tap_center(w * 86 // 100, h * 9 // 100)
    time.sleep(0.2)
    tap_center(w // 2, h * 91 // 100)
    time.sleep(0.35)


def tap_first(
    *labels: str,
    use_desc: bool = False,
    settle_s: float = 0.45,
) -> bool:
    dump = ui_dump_text()
    for label in labels:
        center = find_tap_center(
            dump,
            text=None if use_desc else label,
            desc=label if use_desc else None,
            contains=True,
        )
        if center:
            tap_center(*center)
            time.sleep(settle_s)
            return True
    return False


def is_onboarding_dump(dump: str) -> bool:
    if "تخطي" in dump or "تخطّي" in dump:
        return True
    if "أهلًا بك" in dump:
        return True
    if "Skip" in dump and "onboarding" in dump.lower():
        return True
    # Compose often omits Arabic `text` but keeps the bottom primary CTA.
    _, h = screen_wh()
    bottom_min = h * 70 // 100
    for node in _nodes_from_dump(dump):
        node_text = node.attrib.get("text", "")
        if node_text not in ("التالي", "ابدأ الآن ✨", "ابدأ الآن", "Skip", "Next"):
            continue
        bounds = node.attrib.get("bounds", "")
        m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds)
        if m and int(m.group(2)) >= bottom_min:
            return True
    return False


def coordinate_onboarding_burst(cycles: int = 20) -> None:
    w, h = screen_wh()
    for _ in range(cycles):
        run_adb(
            "shell",
            "am",
            "start",
            "-n",
            "tools.mo3ta.salo/.MainActivity",
            check=False,
        )
        dismiss_system_anr()
        for y_frac in (0.07, 0.09, 0.11):
            tap_center(w * 14 // 100, int(h * y_frac))
            time.sleep(0.08)
            tap_center(w * 86 // 100, int(h * y_frac))
            time.sleep(0.08)
        tap_center(w // 2, h * 91 // 100)
        time.sleep(0.35)


def complete_onboarding(max_rounds: int = 24) -> None:
    """Onboarding skip calls onDone() — coordinate burst avoids slow uiautomator dumps."""
    coordinate_onboarding_burst(cycles=18)
    for _ in range(max_rounds):
        dump = ui_dump_text()
        if not is_onboarding_dump(dump):
            return
        coordinate_onboarding_burst(cycles=2)


def dismiss_startup_overlays(max_rounds: int = 16) -> None:
    dismiss_system_anr()
    buttons = (
        "تخطّي",
        "تخطي",
        "Skip",
        "التالي",
        "ابدأ الآن ✨",
        "لاحقاً",
        "متابعة",
        "فهمت",
        "تم",
        "Wait",
    )
    for _ in range(max_rounds):
        if not tap_first(*buttons):
            if not tap_first("Navigate up", "رجوع", use_desc=True):
                break


def assert_not_onboarding() -> None:
    dump = ui_dump_text()
    if is_onboarding_dump(dump):
        print(
            "::error::UI dump still looks like onboarding (تخطي/تخطّي/التالي) — not on home",
            file=sys.stderr,
        )
        sys.exit(1)


def screencap(out_path: str) -> None:
    path = Path(out_path)
    path.parent.mkdir(parents=True, exist_ok=True)
    proc = subprocess.run(
        ["adb", "exec-out", "screencap", "-p"],
        check=True,
        stdout=subprocess.PIPE,
    )
    path.write_bytes(proc.stdout)


def cmd_screencap(argv: list[str]) -> None:
    screencap(argv[0])


def main(argv: list[str]) -> int:
    if len(argv) < 2:
        print("usage: release-smoke-ui-adb.py <command> [args…]", file=sys.stderr)
        return 2
    cmd = argv[1]
    args = argv[2:]
    if cmd == "complete-onboarding":
        complete_onboarding()
        return 0
    if cmd == "dismiss-overlays":
        dismiss_startup_overlays()
        return 0
    if cmd == "assert-not-onboarding":
        assert_not_onboarding()
        return 0
    if cmd == "tap-desc" and args:
        if not tap_first(args[0], use_desc=True):
            print(f"::warning::tap-desc missed: {args[0]}", file=sys.stderr)
        return 0
    if cmd == "tap-text" and args:
        if not tap_first(args[0]):
            print(f"::warning::tap-text missed: {args[0]}", file=sys.stderr)
        return 0
    if cmd == "screencap" and args:
        cmd_screencap(args)
        return 0
    print(f"unknown command: {cmd}", file=sys.stderr)
    return 2


if __name__ == "__main__":
    raise SystemExit(main(sys.argv))