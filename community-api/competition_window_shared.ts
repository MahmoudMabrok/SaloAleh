/**
 * Weekly Mohamed Lovers round close (Friday 17:00 Africa/Cairo) and the pre-close
 * score-mask window. Keep in sync with CompetitionWindowUtils.kt / ROUND_MASK_HOURS.
 */

export const CAIRO_TZ = "Africa/Cairo";
export const ROUND_CLOSE_HOUR_CAIRO = 17;
export const ROUND_MASK_HOURS = 12;

const WEEKDAYS: Record<string, number> = {
  Sun: 0,
  Mon: 1,
  Tue: 2,
  Wed: 3,
  Thu: 4,
  Fri: 5,
  Sat: 6,
};

export interface CairoParts {
  weekday: number;
  year: number;
  month: number;
  day: number;
  hour: number;
  minute: number;
}

/** Cairo wall-clock parts for [date] (DST handled by the IANA zone). */
export function cairoParts(date: Date = new Date()): CairoParts {
  const parts: Record<string, string> = {};
  for (
    const p of new Intl.DateTimeFormat("en-US", {
      timeZone: CAIRO_TZ,
      weekday: "short",
      year: "numeric",
      month: "numeric",
      day: "numeric",
      hour: "2-digit",
      minute: "2-digit",
      hourCycle: "h23",
    }).formatToParts(date)
  ) {
    parts[p.type] = p.value;
  }
  return {
    weekday: WEEKDAYS[parts.weekday],
    year: Number(parts.year),
    month: Number(parts.month),
    day: Number(parts.day),
    hour: Number(parts.hour) % 24,
    minute: Number(parts.minute),
  };
}

/** UTC instant of the next round close at Friday 17:00 Cairo after [date]. */
export function nextRoundEndUtc(date: Date = new Date()): Date {
  const now = cairoParts(date);
  let daysUntilFriday = (5 - now.weekday + 7) % 7;
  const atOrPastClose = daysUntilFriday === 0 && now.hour >= ROUND_CLOSE_HOUR_CAIRO;
  if (atOrPastClose) daysUntilFriday = 7;

  const closeLocal = new Date(Date.UTC(now.year, now.month - 1, now.day + daysUntilFriday));
  const y = closeLocal.getUTCFullYear();
  const m = closeLocal.getUTCMonth() + 1;
  const d = closeLocal.getUTCDate();
  const iso = `${y}-${String(m).padStart(2, "0")}-${String(d).padStart(2, "0")}T${
    String(ROUND_CLOSE_HOUR_CAIRO).padStart(2, "0")
  }:00:00`;
  return zonedTimeToUtc(iso, CAIRO_TZ);
}

/** Start of the score-mask window (round end minus {@link ROUND_MASK_HOURS}). */
export function roundMaskStartsUtc(roundEndUtc: Date): Date {
  return new Date(roundEndUtc.getTime() - ROUND_MASK_HOURS * 60 * 60 * 1000);
}

export function isRoundScoreMaskActive(
  date: Date,
  roundScoreMaskEnabled = true,
): boolean {
  if (!roundScoreMaskEnabled) return false;
  const end = nextRoundEndUtc(date);
  const start = roundMaskStartsUtc(end);
  const t = date.getTime();
  return t >= start.getTime() && t < end.getTime();
}

/** Round key = Cairo date (YYYY-MM-DD) of the upcoming Friday 17:00 close. */
export function cairoRoundKey(date: Date = new Date()): string {
  const end = nextRoundEndUtc(date);
  const parts = cairoParts(end);
  return `${parts.year}-${String(parts.month).padStart(2, "0")}-${String(parts.day).padStart(2, "0")}`;
}

function zonedTimeToUtc(localIso: string, timeZone: string): Date {
  const guess = new Date(localIso + "Z");
  const offset1 = zoneOffsetMinutes(guess, timeZone);
  let utc = new Date(guess.getTime() - offset1 * 60_000);
  const offset2 = zoneOffsetMinutes(utc, timeZone);
  if (offset2 !== offset1) {
    utc = new Date(guess.getTime() - offset2 * 60_000);
  }
  return utc;
}

function zoneOffsetMinutes(utc: Date, timeZone: string): number {
  const parts: Record<string, string> = {};
  for (
    const p of new Intl.DateTimeFormat("en-US", {
      timeZone,
      hour: "2-digit",
      minute: "2-digit",
      hourCycle: "h23",
      timeZoneName: "shortOffset",
    }).formatToParts(utc)
  ) {
    parts[p.type] = p.value;
  }
  const m = parts.timeZoneName?.match(/GMT([+-])(\d+)(?::(\d+))?/);
  if (!m) return 0;
  const sign = m[1] === "-" ? -1 : 1;
  const hours = Number(m[2]);
  const mins = Number(m[3] ?? "0");
  return sign * (hours * 60 + mins);
}