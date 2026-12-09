/**
 * Validation for friend groups. Keep limits aligned with
 * app/src/commonMain/kotlin/tools/mo3ta/salo/domain/GroupLimits.kt.
 */

export const GROUP_NAME_MAX = 32;
export const GROUP_DISPLAY_NAME_MAX = 40;
export const MAX_GROUPS_PER_USER = 5;
export const MAX_MEMBERS_PER_GROUP = 40;
export const INVITE_CODE_LENGTH = 8;

const UID_RE = /^[0-9a-f]{64}$/;
const RAW_HTML = /[<>]/;
const LINKISH = /(?:https?:\/\/|www\.|\.com\b|\.net\b|\.org\b|t\.me\b|telegram\.)/i;

const INVITE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

export type GroupRejectReason =
  | "bad_json"
  | "bad_uid"
  | "bad_name"
  | "name_too_long"
  | "unsafe_name"
  | "link_in_name"
  | "bad_code"
  | "bad_counts"
  | "bad_day_key"
  | "bad_round_key";

function hasUnsafeText(value: string): boolean {
  if (RAW_HTML.test(value)) return true;
  for (const char of value) {
    const code = char.charCodeAt(0);
    if (code <= 0x1f || (code >= 0x7f && code <= 0x9f)) return true;
  }
  return false;
}

export function parseUid(raw: unknown): string | null {
  if (typeof raw !== "string") return null;
  const trimmed = raw.trim().toLowerCase();
  if (!UID_RE.test(trimmed)) return null;
  return trimmed;
}

export function parseGroupName(raw: unknown): { ok: true; name: string } | { ok: false; reason: GroupRejectReason } {
  if (typeof raw !== "string") return { ok: false, reason: "bad_name" };
  const name = raw.trim().replace(/\s+/g, " ");
  if (name.length === 0) return { ok: false, reason: "bad_name" };
  if (name.length > GROUP_NAME_MAX) return { ok: false, reason: "name_too_long" };
  if (hasUnsafeText(name)) return { ok: false, reason: "unsafe_name" };
  if (LINKISH.test(name)) return { ok: false, reason: "link_in_name" };
  return { ok: true, name };
}

export function parseDisplayName(raw: unknown): string {
  if (typeof raw !== "string") return "محب";
  const name = raw.trim().replace(/\s+/g, " ");
  if (name.length === 0 || hasUnsafeText(name) || LINKISH.test(name)) return "محب";
  return name.slice(0, GROUP_DISPLAY_NAME_MAX);
}

export function parseInviteCode(raw: unknown): string | null {
  if (typeof raw !== "string") return null;
  const code = raw.trim().toUpperCase().replace(/\s+/g, "");
  if (code.length !== INVITE_CODE_LENGTH) return null;
  for (const char of code) {
    if (!INVITE_ALPHABET.includes(char)) return null;
  }
  return code;
}

const DAY_KEY_RE = /^\d{4}-\d{2}-\d{2}$/;
const ROUND_KEY_RE = /^\d{4}-\d{2}-\d{2}$/;

export function parseStatsDayKey(raw: unknown): string | null {
  if (typeof raw !== "string") return null;
  const trimmed = raw.trim();
  if (!DAY_KEY_RE.test(trimmed)) return null;
  return trimmed;
}

export function parseRoundKey(raw: unknown): string | null {
  if (typeof raw !== "string") return null;
  const trimmed = raw.trim();
  if (!ROUND_KEY_RE.test(trimmed)) return null;
  return trimmed;
}

export function parseNonNegativeInt(raw: unknown, max: number): number | null {
  if (typeof raw !== "number" || !Number.isFinite(raw)) return null;
  const n = Math.floor(raw);
  if (n < 0 || n > max) return null;
  return n;
}

export function newInviteCode(randomBytes?: Uint8Array): string {
  const bytes = randomBytes ?? crypto.getRandomValues(new Uint8Array(INVITE_CODE_LENGTH));
  if (bytes.length !== INVITE_CODE_LENGTH) throw new Error("invite_bytes");
  let out = "";
  for (let i = 0; i < INVITE_CODE_LENGTH; i++) {
    out += INVITE_ALPHABET[bytes[i]! % INVITE_ALPHABET.length];
  }
  return out;
}

export function newGroupId(randomBytes?: Uint8Array): string {
  const bytes = randomBytes ?? crypto.getRandomValues(new Uint8Array(8));
  return [...bytes].map((b) => b.toString(16).padStart(2, "0")).join("");
}