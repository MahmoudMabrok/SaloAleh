# Leagues (الدوريات) — design proposal

Status: **design + UI prototype** (feature flag off). No Firebase schema changes; league state is planned for `community-api/` (Deno KV + optional GitHub snapshots).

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
    LR["League groups (~30)"]
  end
  Taps --> FC
  FC --> GL
  FC --> LR
  LR --> Deno["League assignment + ranks (Deno KV)"]
  Deno --> App["App: league card + detail"]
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
| `baraka` | **دوري البركة** | Entry / learning pace |
| `nur` | **دوري النور** | Steady growth |
| `fidda` | **دوري الفضة** | Intermediate |
| `dhahab` | **دوري الذهب** | Advanced |
| `fadaa` | **دوري الفضاء** | Top peer group (not “elite enemy”) |

UI shows tier name + small metal accent (bronze/silver/gold palette already in `MohamedLoversPalette`). Prototype uses الفضة as the sample tier.

**Copy principle (anti-confusion):** always say **«دوريك هذا الأسبوع»** and **«لا يغيّر ترتيبك في المسابقة العامة»** near the entry card.

---

## 4. Group sizing and assignment

| Parameter | Value | Rationale |
| --- | --- | --- |
| Target group size | **30** | Enough density for “near me” rivalry; small enough to load in one screen. |
| Min group size | **12** | Below this, merge with adjacent tier or widen bin (see edge cases). |
| Max group size | **36** | Hard cap before split into `groupId` suffix (`fidda-7a`, `fidda-7b`). |
| Group key | `{roundKey}/{tier}/{groupId}` | `groupId` stable hash bucket (see placement). |

**Placement algorithm (new + returning users)**

1. **Returning:** `tierNext` from last round’s outcome (promote / stay / relegate), default `baraka` for first-time league participants.
2. **New user mid-round:** join **current** `roundKey` at `tierNext` (or `baraka` if null); assign to the **least-filled** open group in that tier; if all groups ≥36, create new `groupId`.
3. **Inactive last round** (see §7): keep tier but may be placed in a **regrouped** bucket so active players are not stuck with ghosts.

Stable sort within group: `totalCount` desc, then `updatedAt` asc (earlier tie-break favours consistency with Firebase ordering), then `uid` lexicographic.

---

## 5. Promotion and relegation

Evaluated **once** per round at close, **before** next round’s first assignment.

| Zone | Rows (of 30) | Outcome |
| --- | --- | --- |
| Promotion | Ranks **1–3** | `tierNext = tier + 1` (cap at `fadaa`) |
| Safe | **4–27** | `tierNext = tier` |
| Relegation | **28–30** | `tierNext = tier - 1` (floor at `baraka`) |

**Ties at zone boundary:** all tied uids share the **same** outcome (all promote or all relegate). If tie spans promotion and safe, **benefit of doubt → promote**. If tie spans safe and relegation, **relegate none of the tied set** (expand safe zone downward). Documented in API for audit.

**Inactive in group:** rank by score at close; if `totalCount == 0` for the whole round, treat as **inactive** (§7) — no promotion, possible demotion after repeated inactivity.

---

## 6. What users see where

| Surface | Content |
| --- | --- |
| **Main tap screen** | Unchanged. Optional future: tiny league tier chip on rank strip — **not in v1** (avoid noise). |
| **Info sheet (المسابقة)** | Order: competition card → **league summary card** (flag on) → totals → share → **global** leaderboard. |
| **League detail** | Full list (~30), promotion/relegation shading, your row pinned, countdown to round end (reuse Cairo window). |
| **Round end / recap** | v1: one line in recap — «ارتقيت إلى دوري الفضة» / «ستبقى في دوريك». No separate league results site (keeps round-results.md simple). |
| **أهل الذكر / الفضل / Heroes** | No league pills; cross-link only in help text if needed. |
| **Notifications** | v2; see §9. |

Single entry point: **only** the league card on the competition sheet (no second nav tab).

---

## 7. Inactive users

| Situation | Behaviour |
| --- | --- |
| 0 salawat for the round | Stay in tier for **one** round; second consecutive zero → drop one tier (floor `baraka`). |
| Account pruned by `delete-inactive-users.js` | League row disappears at next job; reassignment N/A. |
| Mid-round return | Same group; score catches up on existing `totalCount`. |

League job reads the same activity signal as round-results (player `totalCount` in closed round).

---

## 8. Edge cases

| Case | Mitigation |
| --- | --- |
| **Time zone** | All boundaries: `Africa/Cairo` only; countdown uses same `roundEndsAt` as competition API. |
| **Mid-week join** | Placed immediately; can still climb group; promotion judged at close on full-week score (fairness trade-off — disclosed in copy). |
| **Small tier population** | If tier has &lt;12 active players, merge into one group; disable relegation **to** a deserted tier. |
| **Score mask (Friday last 12h)** | League detail shows **own** score always; others follow same mask rules as weekly leaderboard (premium / self). |
| **Daily vs weekly toggle** | League card always **weekly** `totalCount`; daily toggle affects global board only — subtitle on league card states that. |
| **Account restore** | Tier/group come from Deno state keyed by uid; restore does not reset league (like medals). |
| **Abnormal / cap** | League uses published `totalCount`; client cap already limits Firebase — no extra league cap. |

---

## 9. Notifications (planned, not in prototype)

| Event | Suggested copy | Channel |
| --- | --- | --- |
| Promoted | «بارك الله فيك — صعدت إلى {tier}» | FCM opt-in (leaderboard prefs) |
| Relegated (gentle) | «دوريك القادم: {tier} — فرصة للعودة بقوة» | Same |
| Zone warning (48h before close) | «أنت قريب من منطقة الصعود / الهبوط» | Optional, once per round |

No notification on global top-10 changes duplicated for league.

---

## 10. UX risks and mitigations

| Risk | Mitigation |
| --- | --- |
| Two leaderboards confuse (“which rank matters?”) | Global stays titled **«لوحة المتصدرين»**; league **«دوريك»**; fixed order; explicit subtitle that global rank is unchanged. |
| Beginners feel punished by relegation | Copy frames tiers as **مستويات** not failure; `baraka` named warmly; relegation after 0 activity only after 2 rounds. |
| Demotivation in low tier | Show **distance to promotion** (places + points), not only rank. |
| Mid-week join unfairness | Short tooltip: «انضممت متأخراً — الصعود من الأسبوع القادم». |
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

## 12. Backend plan (Deno `community-api/`, no new Firebase)

### Data model (Deno KV)

Keys (prefix `league/`):

| Key | Value |
| --- | --- |
| `league/meta/{roundKey}` | `{ closed: boolean, processedAt }` |
| `league/user/{uid}` | `{ tier, tierNext, groupId, roundKey }` |
| `league/group/{roundKey}/{tier}/{groupId}` | ordered snapshot `{ entries: [{ uid, score, rank, nickname?, countryCode? }] }` |
| `league/pending/{roundKey}` | scratch during rollover job |

**No** RTDB/Firestore writes for leagues. Reads for scoring use existing published data:

1. **Primary score feed:** GitHub `stats/latest.json` during the live round (already refreshed by populate-leaderboard).
2. **Close feed:** `round-results/{roundKey}.json` (full player list with scores) for final promotion job.

### HTTP API (add to `server.ts`)

| Method | Path | Response |
| --- | --- | --- |
| GET | `/competition/league?uid=` | Viewer’s `{ tier, tierNameKey, groupId, rank, zone, roundKey, roundEndsAt, promoteCount, relegateCount, groupSize }` + masked neighbours summary |
| GET | `/competition/league/group?uid=` | Full group list (masked scores per competition rules) |

`Cache-Control: public, max-age=60`. Rate-limit like experiences. CORS same as `/competition/*`.

Optional public artifact: `community/leagues/{roundKey}/summary.json` for debugging (no PII beyond what's already in round-results).

### Weekly job

**Trigger:** chained after `aggregate-all-time.yml` / round close (Friday ~19:10 Cairo deno-scheduler) or a new workflow `league-rollover.yml`.

**Steps:**

1. Load closed `roundKey` players from `round-results/{roundKey}.json` (or admin Firebase read if file delayed).
2. For each known `league/user/{uid}`, compute final group ranks and `tierNext` (§5–7).
3. Write snapshots to KV + optional GitHub snapshot.
4. For `roundKey+1`, assign groups (§4); set `league/user` rows.
5. Mark `league/meta/{roundKey}` closed.

**Incremental during the week:** lightweight cron (every 30m with populate-leaderboard) recomputes **rank order** inside existing groups from `stats/latest.json` without changing `groupId`.

### App integration (post-prototype)

- New `LeagueRemoteDataSource` → `{base}/competition/league` (same Remote Config base as experiences).
- Feature flag `FeatureFlags.LEAGUES_ENABLED` (currently `false`).
- No new Firebase rules.

---

## 13. Prototype scope (this PR)

- `FeatureFlags.LEAGUES_ENABLED = false`
- Seeded `LeagueSeedRepository` + UI: `LeagueSummaryCard`, `LeagueDetailScreen`
- Robolectric screenshots on `screenshots` branch
- No Deno endpoints or jobs implemented yet (specified above)

---

## 14. Decisions for Mahmoud

1. **Tier count and names** — five tiers above OK, or prefer four / different Arabic?
2. **Promotion zone size** — 3 up / 3 down vs 5 up / 5 down for motivation?
3. **Mid-week join** — promote on first partial week if top 3, or require min activity (e.g. 100 salawat)?
4. **Relegation on one zero round** — immediate drop one tier vs two-strike rule in §7?
5. **Notifications** — ship with backend v1 or wait?
6. **Round close time in user-facing copy** — unify messaging on **17:00 Cairo** (code) vs any legacy **19:00** strings elsewhere?