import { parseDayKey } from "./ramadan.ts";

export const RAJAB_WIRD_IDS = [
  "khatma_wird",
  "albaqara",
  "salawat_1000",
  "adhkar_morning",
  "adhkar_evening",
] as const;

export type RajabWirdId = (typeof RAJAB_WIRD_IDS)[number];

export function parseRajabWirdId(raw: string | null): RajabWirdId | null {
  if (!raw) return null;
  const trimmed = raw.trim();
  return (RAJAB_WIRD_IDS as readonly string[]).includes(trimmed)
    ? (trimmed as RajabWirdId)
    : null;
}

export function rajabWirdCompletionKvKey(dayKey: string, wirdId: RajabWirdId): string[] {
  return ["rajab", "wird", dayKey, wirdId];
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

export async function readRajabWirdCompletionCount(
  kv: Deno.Kv,
  dayKey: string,
  wirdId: RajabWirdId,
): Promise<number> {
  const entry = await kv.get(rajabWirdCompletionKvKey(dayKey, wirdId));
  return countFromKvValue(entry.value);
}

export async function incrementRajabWirdCompletionCount(
  kv: Deno.Kv,
  dayKey: string,
  wirdId: RajabWirdId,
): Promise<number> {
  const key = rajabWirdCompletionKvKey(dayKey, wirdId);
  await kv.atomic().sum(key, 1n).commit();
  return await readRajabWirdCompletionCount(kv, dayKey, wirdId);
}

export { parseDayKey };