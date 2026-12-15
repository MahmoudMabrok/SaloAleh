## Agent skills

### ChaosEngine

Load the canonical ChaosEngine skill at the start of every task:
`.chaos-engine/skills/chaos-engine/SKILL.md`

This is the provider-neutral operating contract for research, planning, implementation, verification, and delivery.

### Issue tracker

Issues live in GitHub Issues (`MahmoudMabrok/SaloAleh`). See `docs/agents/issue-tracker.md`.

### Triage labels

Default canonical label strings — no overrides. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context repo — one `CONTEXT.md` + `docs/adr/` at root. See `docs/agents/domain.md`.

### Challenge leaderboard

Reusable Firebase leaderboard pattern for daily count challenges. See `docs/agents/challenge-leaderboard-skill.md`.

### UI change verification — send screenshots

Every change that affects visible UI (layouts, dialogs, navigation, screens) must be verified with fresh screenshots before delivery, and the screenshots must be shared with the user in the final reply.

- Preferred: Robolectric screenshot tests for the impacted screen(s) (`app/src/test/java/.../*ScreenshotTest.kt` → `docs/screenshots/`), plus the DroidSim smoke flow on a real APK build (`android apksim` + `scripts/droidsim-flow.py`, see `.github/workflows/droidsim-release.yml`) when the screen is reachable through the main app flow.
- Do not report a UI change as done based on compilation or non-visual unit tests alone.
- Include the actual screenshot images in the final message, or clearly state why capturing was impossible.

### Workflows and CI scripts

Every workflow job must set `timeout-minutes`, except a job whose body is only a reusable-workflow `uses: ./.github/workflows/...` call (GitHub forbids `timeout-minutes` there — set it on the called workflow’s jobs). Every Node script run by CI that opens Firebase (`firebase-admin`), sockets, timers or DB connections must close them (`app.delete()` / `goOffline()`), call `process.exit(0)` on success and `process.exit(1)` on failure, and arm a hard safety timeout — use `scripts/ci-script-lifecycle.js` (`runCiScript`) with an explicit `hardExitMs` from `scripts/ci-script-timeouts.js` (job timeout − 2 minutes; never rely on the 8‑minute default for heavy crons). Policy is enforced by `scripts/check-ci-scripts.js` (see `.cursor/rules/workflows-and-scripts.mdc`).
