"""Navigate the default APKSim phone in SaloAleh's fresh-install Arabic UI."""
from pathlib import Path
import subprocess
import time

from PIL import Image

OUT = Path("out")
FRAME = OUT / "last.png"


def sim(*args):
    subprocess.run(["android", "apksim", "--", *map(str, args)], check=True, timeout=10)


def capture():
    sim("screenshot", "ci", FRAME)
    with Image.open(FRAME) as image:
        return image.convert("RGB")


def selected_tab(image):
    # The five RTL items start at the right. Only the active icon and label
    # use MohamedLoversPalette.GoldHighlight on the bottom navigation bar.
    width, height = image.size
    active = []
    for index in range(5):
        left = width * (4 - index) // 5
        bar = image.crop((left, height - height // 12, left + width // 5, height))
        gold = sum(n for n, (r, g, b) in bar.getcolors(bar.width * bar.height)
                   if abs(r - 245) < 9 and abs(g - 217) < 9 and abs(b - 122) < 9)
        if gold > 80:
            active.append(index)
    return active[0] if len(active) == 1 else None


def verify(name, index):
    for _ in range(5):
        time.sleep(0.8)
        image = capture()
        if selected_tab(image) == index:
            image.save(OUT / f"{name}.png")
            print(f"Verified {name}", flush=True)
            return
    raise RuntimeError(f"Expected {name}, see last.png")


def dismiss_target(frame):
    w, h = frame.size
    # Find the wide gold OK button at the bottom of the daily hadith card.
    def gold(x, y):
        r, g, b = frame.getpixel((x, y))
        return r > 190 and 140 < g < 210 and b < 95

    rows = [y for y in range(h // 2, h * 4 // 5)
            if gold(w // 4, y) and gold(w * 3 // 4, y)]
    if len(rows) > h // 50:
        return w // 2, rows[len(rows) // 2]
    # Streak and Experiences have different primary buttons. Tap the
    # secondary dismissal below each, so neither opens an unrelated screen.
    for color in ((245, 217, 122), (255, 246, 210)):
        rows = [y for y in range(h // 2, h * 7 // 10)
                if all(frame.getpixel((x, y)) == color for x in (w // 4, w * 3 // 4))]
        if len(rows) > h // 50:
            return w // 2, rows[len(rows) // 2] + h * 6 // 100
    # Nickname card's disabled Save button above Later.
    r, g, b = frame.getpixel((w // 3, h * 56 // 100))
    if 40 < r < 65 and 40 < g < 65 and 60 < b < 90:
        return w // 2, h * 62 // 100
    # Skip on the light coach panel above the Challenges tab.
    if min(frame.getpixel((w // 4, h * 82 // 100))) > 130:
        return w * 55 // 100, h * 84 // 100
    return None


def main():
    first = capture()
    first.save(OUT / "01-onboarding.png")
    w, h = first.size
    sim("input", "ci", "tap", w // 8, h // 12)  # Skip
    time.sleep(1.5)
    # First-run dialogs stack over the seasonal Rajab coach. Recheck after
    # each tap because the daily hadith can appear before or after nickname.
    for _ in range(9):
        frame = capture()
        if selected_tab(frame) == 0:
            break
        tap = dismiss_target(frame)
        if tap is None:
            time.sleep(0.6)
            continue
        sim("input", "ci", "tap", *tap)
        time.sleep(1)
    verify("02-home", 0)
    for name, index in [("03-challenges", 1), ("04-settings", 4)]:
        sim("input", "ci", "tap", w * (9 - 2 * index) // 10, h - h // 24)
        verify(name, index)
    FRAME.unlink()


if __name__ == "__main__":
    main()
