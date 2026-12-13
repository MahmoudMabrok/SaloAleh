# PR screenshots (`pr-media`)

- **Branch:** `pr-media` only (do not use the legacy `screenshots` branch or per-PR branches).
- **Path:** `pr-<PR number>/` at the repo root on that branch (e.g. `pr-344/rajab-works-section.png`).
- **PR links:** `https://raw.githubusercontent.com/MahmoudMabrok/SaloAleh/pr-media/pr-<n>/<file>.png`
- **Generate locally:** Robolectric tests write to `docs/screenshots/pr-<n>/` when `PR_MEDIA_PR=<n>` is set; copy PNGs into a `pr-media` checkout and commit there.