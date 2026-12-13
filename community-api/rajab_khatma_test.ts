import { assertEquals } from "jsr:@std/assert";
import type { GitHubContents } from "./github.ts";
import { handleCommunityRequest, type CommunityDeps } from "./server.ts";
import {
  dedupeRajabKhatmaByUid,
  formatRajabKhatmaBatchBody,
  insertRajabKhatmaCompletion,
  listUnannouncedRajabKhatma,
  parseRajabKhatmaCompletionBody,
  RAJAB_KHATMA_NAME_CAP,
} from "./rajab_khatma.ts";
import { announceRajabKhatmaCompletions } from "./rajab_khatma_announce.ts";

class UnusedGitHub implements GitHubContents {
  async getFile(): Promise<{ text: string; sha: string | null }> {
    return { text: "[]", sha: null };
  }
  async putFile(): Promise<"ok" | "conflict"> {
    throw new Error("not used");
  }
}

function deps(extra: Partial<CommunityDeps> = {}): CommunityDeps {
  let kv: Deno.Kv | null = null;
  return {
    github: new UnusedGitHub(),
    tokenPresent: true,
    rateLimit: () => true,
    openKv: async () => {
      if (!kv) kv = await Deno.openKv(":memory:");
      return kv;
    },
    ...extra,
  };
}

Deno.test("parseRajabKhatmaCompletionBody validates uid and names", () => {
  assertEquals(
    parseRajabKhatmaCompletionBody({
      uid: "abc",
      khatmaId: "1:2026-01-01:2026-02-01",
      displayName: "فلان",
    }).ok,
    false,
  );
  const ok = parseRajabKhatmaCompletionBody({
    uid: "12345678-1234-1234-1234-123456789abc",
    khatmaId: "1:2026-01-01:2026-02-01",
    displayName: "فلان",
    countryCode: "eg",
  });
  assertEquals(ok.ok, true);
  if (ok.ok) {
    assertEquals(ok.body.countryCode, "EG");
  }
});

Deno.test("insertRajabKhatmaCompletion is idempotent by uid+khatmaId", async () => {
  const kv = await Deno.openKv(":memory:");
  const row = {
    uid: "user-aaaa-bbbb-cccc-dddddddddddd",
    khatmaId: "3:2026-11-01:2026-12-10",
    displayName: "أحمد",
    completedAt: "2026-12-05T10:00:00.000Z",
  };
  assertEquals(await insertRajabKhatmaCompletion(kv, row), "created");
  assertEquals(await insertRajabKhatmaCompletion(kv, row), "exists");
  const pending = await listUnannouncedRajabKhatma(kv);
  assertEquals(pending.length, 1);
});

Deno.test("formatRajabKhatmaBatchBody caps names and adds وN آخرين", () => {
  const names = ["أ", "ب", "ج", "د", "ه", "و", "ز"];
  const { body, omitted } = formatRajabKhatmaBatchBody(names, RAJAB_KHATMA_NAME_CAP);
  assertEquals(omitted, 2);
  assertEquals(body.includes("و2 آخرين"), true);
  assertEquals(body.split("،").length, 5);
});

Deno.test("dedupeRajabKhatmaByUid keeps one row per uid", () => {
  const rows = dedupeRajabKhatmaByUid([
    {
      uid: "u1",
      khatmaId: "a",
      displayName: "سامي",
      completedAt: "2026-12-01T00:00:00Z",
    },
    {
      uid: "u1",
      khatmaId: "b",
      displayName: "سامي",
      completedAt: "2026-12-02T00:00:00Z",
    },
    {
      uid: "u2",
      khatmaId: "c",
      displayName: "ليلى",
      completedAt: "2026-12-02T00:00:00Z",
    },
  ]);
  assertEquals(rows.length, 2);
});

Deno.test("announceRajabKhatmaCompletions skips second run same cairo day", async () => {
  const kv = await Deno.openKv(":memory:");
  const fixed = new Date("2026-12-13T18:00:00.000Z");
  await insertRajabKhatmaCompletion(kv, {
    uid: "user-aaaa-bbbb-cccc-dddddddddddd",
    khatmaId: "1:2026-10-01:2026-12-13",
    displayName: "خالد",
    completedAt: fixed.toISOString(),
  });
  const sendCalls: string[] = [];
  const first = await announceRajabKhatmaCompletions(kv, {
    now: fixed,
    sendFcm: async () => {
      sendCalls.push("send");
      return "msg-1";
    },
  });
  assertEquals(first.sent, true);
  assertEquals(sendCalls.length, 1);
  const pending = await listUnannouncedRajabKhatma(kv);
  assertEquals(pending.length, 0);

  const second = await announceRajabKhatmaCompletions(kv, {
    now: fixed,
    sendFcm: async () => {
      sendCalls.push("send2");
      return "msg-2";
    },
  });
  assertEquals(second.sent, false);
  assertEquals(second.skippedReason, "already_sent_today");
  assertEquals(sendCalls.length, 1);
});

Deno.test("POST /rajab/khatma/completion returns created then exists", async () => {
  const community = deps();
  const body = {
    uid: "12345678-1234-1234-1234-123456789abc",
    khatmaId: "2:2026-10-01:2026-12-13",
    displayName: "مريم",
  };
  const first = await handleCommunityRequest(
    new Request("https://c.test/rajab/khatma/completion", {
      method: "POST",
      body: JSON.stringify(body),
    }),
    community,
  );
  assertEquals(first.status, 200);
  assertEquals((await first.json()).status, "created");

  const second = await handleCommunityRequest(
    new Request("https://c.test/rajab/khatma/completion", {
      method: "POST",
      body: JSON.stringify(body),
    }),
    community,
  );
  assertEquals((await second.json()).status, "exists");
});