/** Rajab Qurʾān khatma completion registry + daily celebration broadcast. */

export const RAJAB_KHATMA_NOTIF_TOPIC = "rajab_khatma_celebrations";
export const RAJAB_KHATMA_NOTIF_TYPE = "rajab_khatma_completion_batch";
export const RAJAB_KHATMA_NAME_CAP = 5;

export interface RajabKhatmaCompletion {
  uid: string;
  khatmaId: string;
  displayName: string;
  countryCode?: string;
  completedAt: string;
  announcedAt?: string;
}

export function rajabKhatmaRecordKey(uid: string, khatmaId: string): string[] {
  return ["rajab", "khatma", "completions", uid, khatmaId];
}

export function rajabKhatmaLastAnnounceKey(): string[] {
  return ["rajab", "khatma", "meta", "last_announce_cairo_day"];
}

function isIsoControl(char: string): boolean {
  const code = char.charCodeAt(0);
  return code <= 0x1f || (code >= 0x7f && code <= 0x9f);
}

export function parseRajabKhatmaCompletionBody(
  input: unknown,
): { ok: true; body: Omit<RajabKhatmaCompletion, "completedAt" | "announcedAt"> } | { ok: false } {
  if (!input || typeof input !== "object" || Array.isArray(input)) return { ok: false };
  const record = input as Record<string, unknown>;
  const uid = typeof record.uid === "string" ? record.uid.trim() : "";
  const khatmaId = typeof record.khatmaId === "string" ? record.khatmaId.trim() : "";
  const displayName = typeof record.displayName === "string" ? record.displayName.trim() : "";
  if (uid.length < 8 || uid.length > 64 || /[<>]/.test(uid)) return { ok: false };
  if (khatmaId.length < 4 || khatmaId.length > 120 || /[<>]/.test(khatmaId)) return { ok: false };
  if (displayName.length < 1 || displayName.length > 40) return { ok: false };
  for (const ch of displayName) {
    if (isIsoControl(ch)) return { ok: false };
  }
  let countryCode: string | undefined;
  if (typeof record.countryCode === "string") {
    const cc = record.countryCode.trim().toUpperCase();
    if (cc.length === 2 && /^[A-Z]{2}$/.test(cc)) countryCode = cc;
  }
  return { ok: true, body: { uid, khatmaId, displayName, countryCode } };
}

export async function insertRajabKhatmaCompletion(
  kv: Deno.Kv,
  entry: RajabKhatmaCompletion,
): Promise<"created" | "exists"> {
  const key = rajabKhatmaRecordKey(entry.uid, entry.khatmaId);
  const atomic = kv.atomic().check({ key, versionstamp: null }).set(key, entry);
  const result = await atomic.commit();
  return result.ok ? "created" : "exists";
}

/** Lists completions not yet announced. KV prefix scan. */
export async function listUnannouncedRajabKhatma(
  kv: Deno.Kv,
): Promise<RajabKhatmaCompletion[]> {
  const items: RajabKhatmaCompletion[] = [];
  const iter = kv.list<RajabKhatmaCompletion>({ prefix: ["rajab", "khatma", "completions"] });
  for await (const entry of iter) {
    const value = entry.value;
    if (!value || typeof value !== "object") continue;
    const row = value as RajabKhatmaCompletion;
    if (typeof row.uid !== "string" || typeof row.khatmaId !== "string") continue;
    if (row.announcedAt) continue;
    items.push(row);
  }
  return items;
}

export function dedupeRajabKhatmaByUid(
  rows: RajabKhatmaCompletion[],
): RajabKhatmaCompletion[] {
  const byUid = new Map<string, RajabKhatmaCompletion>();
  for (const row of rows) {
    const existing = byUid.get(row.uid);
    if (!existing) {
      byUid.set(row.uid, row);
      continue;
    }
    if (row.completedAt < existing.completedAt) continue;
    byUid.set(row.uid, row);
  }
  return [...byUid.values()].sort((a, b) =>
    a.displayName.localeCompare(b.displayName, "ar") || a.uid.localeCompare(b.uid)
  );
}

export function formatRajabKhatmaBatchBody(
  names: string[],
  cap: number = RAJAB_KHATMA_NAME_CAP,
): { body: string; shown: number; omitted: number } {
  const unique = [...new Set(names.map((n) => n.trim()).filter((n) => n.length > 0))];
  const shownNames = unique.slice(0, cap);
  const omitted = Math.max(0, unique.length - shownNames.length);
  let body = shownNames.join("، ");
  if (omitted > 0) {
    body = body.length > 0 ? `${body} و${omitted} آخرين` : `و${omitted} آخرين`;
  }
  return { body, shown: shownNames.length, omitted };
}

export const RAJAB_KHATMA_BATCH_TITLE =
  "بارك الله لهم — ختموا القرآن في رجب 🌙";

export async function markRajabKhatmaAnnounced(
  kv: Deno.Kv,
  rows: RajabKhatmaCompletion[],
  announcedAt: string,
): Promise<void> {
  let atomic = kv.atomic();
  for (const row of rows) {
    const key = rajabKhatmaRecordKey(row.uid, row.khatmaId);
    atomic = atomic.set(key, { ...row, announcedAt });
  }
  await atomic.commit();
}

export async function readRajabKhatmaLastAnnounceDay(kv: Deno.Kv): Promise<string | null> {
  const entry = await kv.get<string>(rajabKhatmaLastAnnounceKey());
  const value = entry.value;
  return typeof value === "string" && /^\d{4}-\d{2}-\d{2}$/.test(value) ? value : null;
}

export async function writeRajabKhatmaLastAnnounceDay(
  kv: Deno.Kv,
  cairoDay: string,
): Promise<void> {
  await kv.set(rajabKhatmaLastAnnounceKey(), cairoDay);
}