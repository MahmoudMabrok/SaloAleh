import type { GitHubContents } from "./github.ts";

export const RAMADAN_CONFIG_PATH = "community/ramadan_config.json";
export const RAMADAN_CONFIG_CACHE_SECONDS = 300;

export type RamadanWindowMode = "off" | "manual";

export interface RamadanConfig {
  windowMode: RamadanWindowMode;
  communityCounterEnabled: boolean;
  manualStart?: string;
  manualEnd?: string;
}

export const DEFAULT_RAMADAN_CONFIG: RamadanConfig = {
  windowMode: "off",
  communityCounterEnabled: false,
};

const DAY_KEY_RE = /^\d{4}-\d{2}-\d{2}$/;

export function parseDayKey(raw: string | null): string | null {
  if (!raw) return null;
  const trimmed = raw.trim();
  if (!DAY_KEY_RE.test(trimmed)) return null;
  return trimmed;
}

export function parseRamadanConfig(text: string): RamadanConfig {
  let parsed: unknown;
  try {
    parsed = JSON.parse(text);
  } catch {
    return { ...DEFAULT_RAMADAN_CONFIG };
  }
  if (!parsed || typeof parsed !== "object" || Array.isArray(parsed)) {
    return { ...DEFAULT_RAMADAN_CONFIG };
  }
  const record = parsed as Record<string, unknown>;
  const windowMode = record.windowMode === "manual" ? "manual" : "off";
  const communityCounterEnabled = record.communityCounterEnabled === true;
  const config: RamadanConfig = { windowMode, communityCounterEnabled };
  if (typeof record.manualStart === "string" && record.manualStart.length > 0) {
    config.manualStart = record.manualStart;
  }
  if (typeof record.manualEnd === "string" && record.manualEnd.length > 0) {
    config.manualEnd = record.manualEnd;
  }
  return config;
}

/**
 * Read Ramadan config from GitHub. Missing file, unreadable token, or bad JSON
 * fall back to {@link DEFAULT_RAMADAN_CONFIG} so the app can still boot.
 */
export async function readRamadanConfig(
  github: GitHubContents,
  tokenPresent: boolean,
): Promise<RamadanConfig> {
  if (!tokenPresent) return { ...DEFAULT_RAMADAN_CONFIG };
  try {
    const file = await github.getFile(RAMADAN_CONFIG_PATH);
    if (file.sha == null) return { ...DEFAULT_RAMADAN_CONFIG };
    return parseRamadanConfig(file.text);
  } catch {
    return { ...DEFAULT_RAMADAN_CONFIG };
  }
}

export function communityCounterKvKey(dayKey: string): string[] {
  return ["ramadan", "community", dayKey];
}

function countFromKvValue(value: unknown): number {
  if (value == null) return 0;
  let raw: unknown = value;
  if (typeof value === "object" && "value" in value) {
    raw = (value as { value: unknown }).value;
  }
  let n: number;
  if (typeof raw === "number") n = raw;
  else if (typeof raw === "bigint") n = Number(raw);
  else return 0;
  if (!Number.isFinite(n) || n < 0) return 0;
  return Math.floor(n);
}

export async function readCommunityCount(
  kv: Deno.Kv,
  dayKey: string,
): Promise<number> {
  const entry = await kv.get(communityCounterKvKey(dayKey));
  return countFromKvValue(entry.value);
}

export async function incrementCommunityCount(
  kv: Deno.Kv,
  dayKey: string,
): Promise<number> {
  const key = communityCounterKvKey(dayKey);
  await kv.atomic().sum(key, 1n).commit();
  return await readCommunityCount(kv, dayKey);
}