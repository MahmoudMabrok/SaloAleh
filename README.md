# PR screenshot hosting

This orphan branch holds PNG screenshots for pull request descriptions only. It contains no application code.

## Layout

Each open (or recent) PR has a folder:

```
pr-<number>/
  <screenshot>.png
```

## Referencing in PR descriptions

GitHub does not render images that use relative repo paths on the PR branch. Use **raw** URLs on this branch instead:

```markdown
![Alt text](https://raw.githubusercontent.com/MahmoudMabrok/SaloAleh/screenshots/pr-<number>/<file>.png)
```

Example for PR #299:

```markdown
![Khatma presets](https://raw.githubusercontent.com/MahmoudMabrok/SaloAleh/screenshots/pr-299/presets.png)
```

When adding screenshots for a new PR, copy committed PNGs from the PR branch into `pr-<number>/`, push to `screenshots`, then update the PR body with the URLs above.