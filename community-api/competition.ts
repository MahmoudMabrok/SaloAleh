import type { GitHubContents } from "./github.ts";
import {
  cairoRoundKey,
  isRoundScoreMaskActive,
  nextRoundEndUtc,
  roundMaskStartsUtc,
} from "./competition_window_shared.ts";

export const COMPETITION_CONFIG_PATH = "community/competition_config.json";
export const STATS_LATEST_PATH = "stats/latest.json";
export const COMPETITION_CACHE_SECONDS = 60;

export interface CompetitionConfig {
  roundScoreMaskEnabled: boolean;
}

export const DEFAULT_COMPETITION_CONFIG: CompetitionConfig = {
  roundScoreMaskEnabled: true,
};

export interface LeaderboardEntry {
  uid: string;
  rank: number;
  countryCode?: string;
  nickname?: string;
  score: number | null;
  rankChange?: string;
  roundStreak?: number;
  dailyBadge?: string;
  goldMedals?: number;
  silverMedals?: number;
  bronzeMedals?: number;
  scoreMasked?: boolean;
}

export interface CompetitionStatsPayload {
  roundKey?: string;
  leaderboard?: Array<Record<string, unknown>>;
  dailyLeaderboard?: Array<Record<string, unknown>>;
  topStreaks?: Array<Record<string, unknown>>;
  topScore?: number | null;
  [key: string]: unknown;
}

export function parseCompetitionConfig(text: string): CompetitionConfig {
  let parsed: unknown;
  try {
    parsed = JSON.parse(text);
  } catch {
    return { ...DEFAULT_COMPETITION_CONFIG };
  }
  if (!parsed || typeof parsed !== "object" || Array.isArray(parsed)) {
    return { ...DEFAULT_COMPETITION_CONFIG };
  }
  const record = parsed as Record<string, unknown>;
  const enabled = record.roundScoreMaskEnabled !== false;
  return { roundScoreMaskEnabled: enabled };
}

export async function readCompetitionConfig(
  github: GitHubContents,
  tokenPresent: boolean,
): Promise<CompetitionConfig> {
  if (!tokenPresent) return { ...DEFAULT_COMPETITION_CONFIG };
  try {
    const file = await github.getFile(COMPETITION_CONFIG_PATH);
    if (file.sha == null && file.text === "[]") {
      return { ...DEFAULT_COMPETITION_CONFIG };
    }
    return parseCompetitionConfig(file.text);
  } catch {
    return { ...DEFAULT_COMPETITION_CONFIG };
  }
}

export function maskLeaderboardRows<T extends { uid?: string; score?: unknown }>(
  rows: T[],
  opts: { maskActive: boolean; viewerUid?: string | null },
): Array<T & { score: number | null; scoreMasked?: boolean }> {
  return rows.map((row) => {
    const uid = typeof row.uid === "string" ? row.uid : "";
    const scoreNum = typeof row.score === "number" ? row.score : null;
    const hide = opts.maskActive && uid.length > 0 && uid !== opts.viewerUid;
    if (hide) {
      return { ...row, score: null, scoreMasked: true };
    }
    return { ...row, score: scoreNum, scoreMasked: false };
  });
}

export function competitionWindowBody(
  now: Date,
  config: CompetitionConfig,
): {
  roundScoreMaskEnabled: boolean;
  roundScoreMaskActive: boolean;
  roundKey: string;
  maskStartsAt: string;
  roundEndsAt: string;
} {
  const roundEndsAt = nextRoundEndUtc(now);
  const maskStartsAt = roundMaskStartsUtc(roundEndsAt);
  return {
    roundScoreMaskEnabled: config.roundScoreMaskEnabled,
    roundScoreMaskActive: isRoundScoreMaskActive(now, config.roundScoreMaskEnabled),
    roundKey: cairoRoundKey(now),
    maskStartsAt: maskStartsAt.toISOString(),
    roundEndsAt: roundEndsAt.toISOString(),
  };
}

export async function readLatestStats(
  github: GitHubContents,
): Promise<CompetitionStatsPayload> {
  const file = await github.getFile(STATS_LATEST_PATH);
  if (file.sha == null && file.text === "[]") {
    return { leaderboard: [], dailyLeaderboard: [] };
  }
  let parsed: unknown;
  try {
    parsed = JSON.parse(file.text);
  } catch {
    throw new Error("stats_json");
  }
  if (!parsed || typeof parsed !== "object" || Array.isArray(parsed)) {
    throw new Error("stats_shape");
  }
  return parsed as CompetitionStatsPayload;
}

export function applyStatsMasking(
  stats: CompetitionStatsPayload,
  opts: { maskActive: boolean; viewerUid?: string | null },
): CompetitionStatsPayload {
  const leaderboard = Array.isArray(stats.leaderboard)
    ? maskLeaderboardRows(
      stats.leaderboard as unknown as LeaderboardEntry[],
      opts,
    ) as unknown as Array<Record<string, unknown>>
    : [];
  const dailyLeaderboard = Array.isArray(stats.dailyLeaderboard)
    ? maskLeaderboardRows(
      stats.dailyLeaderboard as unknown as LeaderboardEntry[],
      opts,
    ) as unknown as Array<Record<string, unknown>>
    : undefined;
  const topStreaks = Array.isArray(stats.topStreaks)
    ? maskLeaderboardRows(
      stats.topStreaks as unknown as LeaderboardEntry[],
      opts,
    ) as unknown as Array<Record<string, unknown>>
    : undefined;
  return {
    ...stats,
    topScore: opts.maskActive ? null : stats.topScore ?? null,
    leaderboard,
    ...(dailyLeaderboard ? { dailyLeaderboard } : {}),
    ...(topStreaks ? { topStreaks } : {}),
  };
}