import { sendFcmBroadcast } from "./fcm_broadcast.ts";
import {
  dedupeRajabKhatmaByUid,
  formatRajabKhatmaBatchBody,
  listUnannouncedRajabKhatma,
  markRajabKhatmaAnnounced,
  RAJAB_KHATMA_BATCH_TITLE,
  RAJAB_KHATMA_NOTIF_TOPIC,
  RAJAB_KHATMA_NOTIF_TYPE,
  readRajabKhatmaLastAnnounceDay,
  writeRajabKhatmaLastAnnounceDay,
} from "./rajab_khatma.ts";

export interface AnnounceResult {
  sent: boolean;
  skippedReason?: "already_sent_today" | "nobody_to_announce" | "fcm_unconfigured";
  count?: number;
  cairoDay: string;
  messageId?: string | null;
}

export function cairoDayKey(date: Date = new Date()): string {
  const parts: Record<string, string> = {};
  for (
    const p of new Intl.DateTimeFormat("en-CA", {
      timeZone: "Africa/Cairo",
      year: "numeric",
      month: "2-digit",
      day: "2-digit",
    }).formatToParts(date)
  ) {
    parts[p.type] = p.value;
  }
  return `${parts.year}-${parts.month}-${parts.day}`;
}

/** Daily batch: dedupe by uid, cap names, FCM topic, mark announced, idempotent per Cairo day. */
export async function announceRajabKhatmaCompletions(
  kv: Deno.Kv,
  opts: { now?: Date; sendFcm?: typeof sendFcmBroadcast } = {},
): Promise<AnnounceResult> {
  const now = opts.now ?? new Date();
  const cairoDay = cairoDayKey(now);
  const last = await readRajabKhatmaLastAnnounceDay(kv);
  if (last === cairoDay) {
    return { sent: false, skippedReason: "already_sent_today", cairoDay };
  }

  const pending = dedupeRajabKhatmaByUid(await listUnannouncedRajabKhatma(kv));
  if (pending.length === 0) {
    return { sent: false, skippedReason: "nobody_to_announce", cairoDay };
  }

  const names = pending.map((row) => row.displayName);
  const { body } = formatRajabKhatmaBatchBody(names);
  const title = RAJAB_KHATMA_BATCH_TITLE;
  const send = opts.sendFcm ?? sendFcmBroadcast;
  const messageId = await send({
    topic: RAJAB_KHATMA_NOTIF_TOPIC,
    notification: { title, body },
    data: {
      title,
      body,
      notification_type: RAJAB_KHATMA_NOTIF_TYPE,
      notification_action: "open_ramadan_prep_rajab",
    },
    androidTag: `rajab_khatma_${cairoDay}`,
  });

  if (messageId === null) {
    return { sent: false, skippedReason: "fcm_unconfigured", cairoDay, count: pending.length };
  }

  const announcedAt = now.toISOString();
  await markRajabKhatmaAnnounced(kv, pending, announcedAt);
  await writeRajabKhatmaLastAnnounceDay(kv, cairoDay);

  return { sent: true, cairoDay, count: pending.length, messageId };
}