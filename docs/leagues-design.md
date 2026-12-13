# Leagues (المستويات) — design proposal

Status: **design + UI prototype** (feature flag off). League state is **plain JSON in this repo** under `leagues/` (no Firebase, no Deno).

## 1. What exists today

### Weekly round (المسابقة)

| Piece | Role |
| --- | --- |
| **Round boundary** | Friday **17:00** `Africa/Cairo` (`community-api/competition_window_shared.ts`, mirrored in app `CompetitionWindowUtils`). Round key = date of the **next** Friday in Cairo. |
| **Score source** | Client writes `mohamed_lovers/{roundKey}/players/{uid}/totalCount` (+ `todayCount`, badges, streak, etc.). Single tap/manual/extension paths all count. |
| **Global leaderboard** | Top 10 weekly + top 10 daily, server-built (`scripts/populate-leaderboard.js` → RTDB + `stats/latest.json` for community API). |
| **Public round archive** | `round-results/{roundKey}.json` + `latest.json` / `latest.md` at Friday close (`scripts/write-round-results.js` / `aggregate-all-time.yml`). |
| **Main UI** | `MohamedLoversScreen` — tap surface + rank strip. **Info sheet** (`MohamedLoversInfoSheet`): competition card (participant count, countdown), round/all-time totals, **weekly/daily leaderboard toggle**, winner card. |
| **Satellite boards** | بطل الأمس / أهل الأبطال (`HeroesSheet`, `stats` heroes), أهل الذكر (`AhlAdhikrScreen`, `public/ahl-adhikr/`), أهل الفضل (`AhlAlfadlScreen`, `ahl-alfadl/latest.json`). These are **orthogonal** stories (daily hero, streak honour, referrals). |
| **Medals & achievements** | Round-close medals from server; not per-league. |
| **Community API** | Deno Deploy: experiences, Ramadan counter (KV), **competition window + masked leaderboard** from `stats/latest.json` (GitHub read). No Auth; viewer uid is a query param for score masking only. |

### Implication for leagues

Leagues must **not** replace or duplicate the global round: medals, round-results, FCM “top 3”, and the المسابقة top-10 stay the canonical “whole community” story. Leagues are a **peer-ranked slice** of the **same** `totalCount` for the **same** round week.

---

## 2. Recommended model: leagues on top of the weekly round

```mermaid
flowchart TB
  subgraph week["Same Cairo week (one roundKey)"]
    Taps["Taps / manual / extension"]
    FC["Firebase player.totalCount"]
    GL["Global top-10 leaderboard"]
    LR["League tier divisions (1 per tier)"]
  end
  Taps --> FC
  FC --> GL
  FC --> LR
  LR --> JSON["leagues/*.json (GitHub)"]
  JSON --> App["App: league card + detail"]
  GL --> App
```

**Rules of the layer**

1. **One clock** — promotion/relegation runs at round close (Friday 17:00 Cairo), same as aggregate/round-results. No separate “league week”.
2. **One score** — league rank sorts by `totalCount` within the group only. No second currency, cap, or flush path.
3. **Global leaderboard unchanged** — still the headline in the info sheet; league card sits **above** it as “your group”, not a second global board.
4. **Round-results / medals** — still computed on global ranks; league tier is informational + matchmaking for next week.

---

## 3. League tiers and Arabic naming

Five tiers, respectful and familiar (metals, not punitive labels):

| Tier id | Arabic name | Meaning in copy |
| --- | --- | --- |
| `baraka` | **مستوى البركة** | Entry / learning pace |
| `nur` | **مستوى النور** | Steady growth |
| `fidda` | **مستوى الفضة** | Intermediate |
| `dhahab` | **مستوى الذهب** | Advanced |
| `fadaa` | **مستوى الفضاء** | Top peer group (not “elite enemy”) |

UI shows tier name + small metal accent (bronze/silver/gold palette already in `MohamedLoversPalette`). Prototype uses الفضة as the sample tier.

**Copy principle (anti-confusion):** section title **«المستوى»** on the competition sheet; where needed add **«مستواك هذا الأسبوع»** and **«لا يغيّر ترتيبك في المسابقة العامة»** near the entry card.

---

## 4. Divisions and assignment

| Parameter | Value | Rationale |
| --- | --- | --- |
| Divisions per tier | **1** | Each tier has a single division (`{tier}-0`). No splits — large tiers (200+ players) are normal. |
| Reference group size | **30** | Promotion/relegation UI and locked **5↑ / 5↓** zones apply when division size ≥ 30; smaller divisions scale movement (~⅙, min 1, max 5). |
| Division key | `{roundKey}/{tier}/{divisionId}` | `divisionId` is always `{tier}-0`. |

**Placement algorithm (new + returning users)**

1. **Returning:** `tierNext` from last round’s outcome (promote / stay / relegate), written into `leagues/state.json` at Friday close.
2. **Not yet in league state** (brand-new install or first league week for that uid): join **current** `roundKey` at **`baraka`** (`baraka-0`), regardless of global rank.
3. **Inactive last round** (see §7): tier may drop one step at close; still a single division within that tier.
4. **Legacy state:** jobs idempotently merge multiple divisions in one tier onto `{tier}-0` on the next mid-round or close run.

Stable sort within group: `totalCount` desc, then `updatedAt` asc (earlier tie-break favours consistency with Firebase ordering), then `uid` lexicographic.

---

## 5. Promotion and relegation

Evaluated **once** per round at close, **before** next round’s first assignment.

| Zone | Rows (of 30) | Outcome |
| --- | --- | --- |
| Promotion | Ranks **1–5** | `tierNext = tier + 1` (cap at `fadaa`) |
| Safe | **6–25** | `tierNext = tier` |
| Relegation | **26–30** | `tierNext = tier - 1` (floor at `baraka`) |

**Ties at zone boundary:** all tied uids share the **same** outcome (all promote or all relegate). If tie spans promotion and safe, **benefit of doubt → promote**. If tie spans safe and relegation, **relegate none of the tied set** (expand safe zone downward). Documented in API for audit.

**Inactive in group:** rank by score at close; if `totalCount == 0` for the whole round, apply §7 (one-tier drop, no promotion).

**Mid-week join:** no minimum activity; if the user finishes in ranks 1–5 at close, they **promote like everyone else** (locked §14).

---

## 6. What users see where

| Surface | Content |
| --- | --- |
| **Main tap screen** | Unchanged. Optional future: tiny league tier chip on rank strip — **not in v1** (avoid noise). |
| **Info sheet (المسابقة)** | Order: competition card → **league summary card** (flag on) → totals → share → **global** leaderboard. |
| **League detail** | Full list (collapsible zones; viewer’s zone expanded by default), promotion/relegation shading, countdown to round end (reuse Cairo window). |
| **Round end / recap** | v1: one line in recap — «ارتقيت إلى مستوى الفضة» / «ستبقى في مستواك». No separate league results site (keeps round-results.md simple). |
| **أهل الذكر / الفضل / Heroes** | No league pills; cross-link only in help text if needed. |
| **Notifications** | Not in v1; see §15 (future work). |

Single entry point: **only** the league card on the competition sheet (no second nav tab).

---

## 7. Inactive users

| Situation | Behaviour |
| --- | --- |
| 0 salawat for the round | Drop **one tier** at close (floor `baraka`); no promotion that week. |
| Account pruned by `delete-inactive-users.js` | League row disappears at next job; reassignment N/A. |
| Mid-round return | Same group; score catches up on existing `totalCount`. |

League job reads the same activity signal as round-results (player `totalCount` in closed round).

---

## 8. Edge cases

| Case | Mitigation |
| --- | --- |
| **Time zone** | All boundaries: `Africa/Cairo` only; countdown uses same `roundEndsAt` as competition API. |
| **Mid-week join** | Placed immediately; promotion/relegation at close uses the same ranks 1–5 / 26–30 rules with **no** minimum activity. |
| **Large division** | One division per tier; list UI uses collapsible zones so only the viewer’s section is fully expanded by default. |
| **Score mask (Friday last 12h)** | League detail shows **own** score always; others follow same mask rules as weekly leaderboard (premium / self). |
| **Daily vs weekly toggle** | League card always **weekly** `totalCount`; daily toggle affects global board only — subtitle on league card states that. |
| **Account restore** | Tier/division come from `leagues/state.json` keyed by uid; restore does not reset league (like medals). |
| **Abnormal / cap** | League uses published `totalCount`; client cap already limits Firebase — no extra league cap. |

---

## 9. Notifications

**Out of v1** (locked §14). See §15 for the backlog.

---

## 10. UX risks and mitigations

| Risk | Mitigation |
| --- | --- |
| Two leaderboards confuse (“which rank matters?”) | Global stays titled **«لوحة المتصدرين»**; league section **«المستوى»**; fixed order; explicit subtitle that global rank is unchanged. |
| Beginners feel punished by relegation | Copy frames tiers as **مستويات** not failure; `baraka` named warmly; one zero week drops one tier (§7), not instant expulsion from leagues. |
| Demotivation in low tier | Show **distance to promotion** (places + points), not only rank. |
| Mid-week join perceived unfairness | Detail copy states promotion at close applies to mid-week joiners with no minimum score (§14). |
| Sheet scroll fatigue | League card is compact; detail is separate screen. |
| Clash with score masking | Reuse masking helper from `competition.ts` for league endpoints. |
| Medals vs league | Medals stay on global board only; league row has no medal pills in v1. |
| Performance | One GET per sheet open; cache 60s; seed groups at round start incrementally. |

---

## 11. Alternatives considered

### A. Separate league season (different reset day)

**Pros:** Simpler mental model for promotion only.  
**Cons:** Two clocks; desync from round-results and medals; users must track Friday global vs another reset → **rejected**.

### B. League tiers from global rank bands (top 10% gold, etc.)

**Pros:** No sharding; easy to explain.  
**Cons:** Beginners never see a win; top band is as harsh as global top-10; volatile with population growth → **rejected** for primary model; could be a **seasonal variant** later.

### **Chosen: C. Same round, fixed-size groups within tier** (§2–5)

**Pros:** Aligns with Firebase week, round-results, and community API window; fair peer groups; global story intact.  
**Cons:** Requires assignment job + storage; tie and inactive rules need careful copy.

---

## 12. Published JSON (`leagues/` in repo, no Firebase)

### Layout

| Path | Purpose |
| --- | --- |
| `leagues/state.json` | Server-side assignment ledger (`uid → { tier, divisionId }`); committed by jobs; app does not fetch this file. |
| `leagues/latest.json` | Small index: `roundId`, `updatedAt`, `closed`, `promoteCount` / `relegateCount`, and `userIndex` map (`uid → { tier, divisionId }`) so the client can find its division without downloading every group. |
| `leagues/<roundId>.json` | Closed-round summary: `promotions[]`, `demotions[]`, `closedAt` (idempotent; skip if already `closed`). |
| `leagues/divisions/<roundId>/<divisionId>.json` | One tier division (all members in that tier): `{ uid, name, flag, score, rank, zone }`. |

Members carry **uid** (needed for self lookup); display names match round-results hygiene (`cleanName`, country flag when present).

### Generation (GitHub Actions)

| When | Script | Commits |
| --- | --- | --- |
| ~Every 3h in-round (external dispatch) | `leagues-update.js` → `writeLiveStandings` | `leagues/` via `leagues-update.yml` (`workflow_dispatch` only) |
| Friday close | `aggregate-all-time.js` → `processLeagueRoundClose` | `leagues/` + `round-results/` via `aggregate-all-time.yml` |

`leaderboard-populate.yml` no longer touches `leagues/`. All three league-related workflows share concurrency group `saloaleh-leagues-json` so populate, leagues-update, and aggregate do not overlap commits.

Logic lives in `scripts/leagues-utils.js` (five tiers, **one division per tier**, top **5** / bottom **5** when division size ≥ 30 or ~⅙ when smaller, zero-score week drops one tier, mid-week joiners eligible for promotion). **First run only:** seed from the last closed round’s global ranks (30 per band: `fadaa`, `dhahab`, `fidda`, `nur`, then `baraka`; upper bands fill first when &lt;120 players). Unit tests: `node --test scripts/leagues.test.js`.

Scores are read from Firebase player nodes in those same scripts — leagues never write to RTDB.

### App integration

- `LeagueRemoteDataSource` fetches `https://mahmoudmabrok.github.io/SaloAleh/leagues/latest.json`, then the viewer’s `leagues/divisions/<roundId>/<divisionId>.json` (same hosting pattern as `round-results/`).
- `LeagueCache` (settings) stores the last good division snapshot offline.
- App + CI scripts share Firebase Remote Config **`leagues_enabled`** (boolean, default **false**). Offline or missing ⇒ leagues off.

---

## 13. Prototype scope (this PR)

- Remote Config `leagues_enabled` default false
- Seeded `LeagueSeedRepository` + UI: `LeagueSummaryCard`, `LeagueDetailScreen` (`LeagueRules`: 5↑ / 5↓)
- Robolectric screenshots on shared `pr-media` branch (`pr-<PR#>/`, raw.githubusercontent.com links)
- JSON generation in `scripts/leagues-utils.js` + app remote reader (`LeagueRepository`); flag still off

---

## 14. Product decisions (locked)

| # | Topic | Decision |
| --- | --- | --- |
| 1 | Tiers | **Five** tiers with the Arabic names in §3 (`baraka` … `fadaa`). |
| 2 | Zones | **Top 5** promote, **bottom 5** relegate; safe zone is ranks 6–25 in a group of 30. |
| 3 | Mid-week join | Eligible for promotion with **no** minimum activity if rank 1–5 at close. |
| 4 | Inactivity | **One** zero-score round → drop one tier (floor `baraka`); no promotion that week. |
| 5 | Notifications | **Later** — not in v1 (§15). |
| 6 | Round close copy | User-facing: **Friday 17:00 Cairo (٥ العصر)**; aligned with `ROUND_BOUNDARY_HOUR = 17` / `competition_window_shared.ts`. |

---

## 15. Future work

### League notifications (post-v1)

| Event | Suggested copy | Channel |
| --- | --- | --- |
| Promoted | «بارك الله فيك — صعدت إلى {tier}» | FCM opt-in (leaderboard prefs) |
| Relegated (gentle) | «مستواك القادم: {tier} — فرصة للعودة بقوة» | Same |
| Zone warning (48h before close) | «أنت قريب من منطقة الصعود / الهبوط» | Optional, once per round |

Do not duplicate global top-10 notification logic for leagues.