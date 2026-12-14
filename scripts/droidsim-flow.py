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


def main():
    first = capture()
    first.save(OUT / "01-onboarding.png")
    w, h = first.size
    sim("input", "ci", "tap", w // 8, h // 12)  # Skip
    time.sleep(1.5)
    if selected_tab(capture()) != 0:
        sim("input", "ci", "key", "BACK")  # Dismiss nickname without saving.
    verify("02-home", 0)
    for name, index in [("03-challenges", 1), ("04-settings", 4)]:
        sim("input", "ci", "tap", w * (9 - 2 * index) // 10, h - h // 24)
        verify(name, index)
    FRAME.unlink()


if __name__ == "__main__":
    main()
