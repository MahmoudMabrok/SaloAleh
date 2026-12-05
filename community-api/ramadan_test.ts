import { assertEquals } from "jsr:@std/assert";
import type { GitHubContents, GitHubFile } from "./github.ts";
import {
  DEFAULT_RAMADAN_CONFIG,
  parseRamadanConfig,
  RAMADAN_CONFIG_PATH,
  readRamadanConfig,
} from "./ramadan.ts";
import { handleCommunityRequest, type CommunityDeps } from "./server.ts";
class ConfigGitHub implements GitHubContents {
  constructor(private readonly text: string | null) {}

  async getFile(path: string): Promise<GitHubFile> {
    if (path !== RAMADAN_CONFIG_PATH) throw new Error("unexpected path " + path);
    if (this.text == null) return { text: "[]", sha: null };
    return { text: this.text, sha: "cfg" };
  }

  async putFile(): Promise<"ok" | "conflict"> {
    throw new Error("not used");
  }
}

function ramadanDeps(
  github: GitHubContents,
  extra: Partial<CommunityDeps> = {},
): CommunityDeps {
  let kv: Deno.Kv | null = null;
  const base: CommunityDeps = {
    github,
    tokenPresent: true,
    rateLimit: () => true,
    openKv: async () => {
      if (!kv) kv = await Deno.openKv(":memory:");
      return kv;
    },
  };
  return { ...base, ...extra };
}

Deno.test("parseRamadanConfig merges defaults and optional manual window", () => {
  assertEquals(parseRamadanConfig("{}"), DEFAULT_RAMADAN_CONFIG);
  assertEquals(
    parseRamadanConfig(
      '{"windowMode":"manual","manualStart":"2026-02-28","manualEnd":"2026-03-29","communityCounterEnabled":true}',
    ),
    {
      windowMode: "manual",
      communityCounterEnabled: true,
      manualStart: "2026-02-28",
      manualEnd: "2026-03-29",
    },
  );
  assertEquals(parseRamadanConfig("{"), DEFAULT_RAMADAN_CONFIG);
});

Deno.test("readRamadanConfig falls back without token or missing file", async () => {
  const missing = await readRamadanConfig(new ConfigGitHub(null), true);
  assertEquals(missing, DEFAULT_RAMADAN_CONFIG);
  const noToken = await readRamadanConfig(
    new ConfigGitHub('{"communityCounterEnabled":true}'),
    false,
  );
  assertEquals(noToken, DEFAULT_RAMADAN_CONFIG);
});

Deno.test("GET /ramadan/config serves GitHub file with cache", async () => {
  const body = '{"windowMode":"manual","communityCounterEnabled":false}';
  const response = await handleCommunityRequest(
    new Request("https://community.test/ramadan/config"),
    ramadanDeps(new ConfigGitHub(body)),
  );
  assertEquals(response.status, 200);
  assertEquals(response.headers.get("cache-control"), "public, max-age=300");
  assertEquals(await response.json(), {
    windowMode: "manual",
    communityCounterEnabled: false,
  });
});

Deno.test("GET /ramadan/community/today when counter disabled", async () => {
  const response = await handleCommunityRequest(
    new Request("https://community.test/ramadan/community/today?dayKey=2026-03-01"),
    ramadanDeps(new ConfigGitHub(JSON.stringify(DEFAULT_RAMADAN_CONFIG))),
  );
  assertEquals(response.status, 200);
  assertEquals(await response.json(), { enabled: false });
});

Deno.test("GET /ramadan/community/today validates dayKey", async () => {
  const enabled = '{"communityCounterEnabled":true}';
  const bad = await handleCommunityRequest(
    new Request("https://community.test/ramadan/community/today?dayKey=bad"),
    ramadanDeps(new ConfigGitHub(enabled)),
  );
  assertEquals(bad.status, 400);
});

Deno.test("GET and POST community counter when enabled", async () => {
  const enabled = '{"communityCounterEnabled":true}';
  let kv: Deno.Kv | undefined;
  const deps = ramadanDeps(new ConfigGitHub(enabled), {
    openKv: async () => {
      kv ??= await Deno.openKv(":memory:");
      return kv;
    },
  });
  const dayKey = "2026-03-15";

  try {
  const empty = await handleCommunityRequest(
    new Request(`https://community.test/ramadan/community/today?dayKey=${dayKey}`),
    deps,
  );
  assertEquals(empty.status, 200);
  assertEquals(await empty.json(), { enabled: true, count: 0, dayKey });

  const post = await handleCommunityRequest(
    new Request("https://community.test/ramadan/community/today", {
      method: "POST",
      headers: { "content-type": "application/json" },
      body: JSON.stringify({ dayKey }),
    }),
    deps,
  );
  assertEquals(post.status, 200);
  assertEquals(await post.json(), { enabled: true, count: 1, dayKey });

  const again = await handleCommunityRequest(
    new Request(`https://community.test/ramadan/community/today?dayKey=${dayKey}`),
    deps,
  );
  assertEquals((await again.json()).count, 1);
  } finally {
    if (kv) await kv.close();
  }
});

Deno.test("POST /ramadan/community/today 404 when counter disabled", async () => {
  const response = await handleCommunityRequest(
    new Request("https://community.test/ramadan/community/today", {
      method: "POST",
      headers: { "content-type": "application/json" },
      body: JSON.stringify({ dayKey: "2026-03-01" }),
    }),
    ramadanDeps(new ConfigGitHub(JSON.stringify(DEFAULT_RAMADAN_CONFIG))),
  );
  assertEquals(response.status, 404);
});

Deno.test("POST community counter rate limits before increment", async () => {
  const enabled = '{"communityCounterEnabled":true}';
  const deps = ramadanDeps(new ConfigGitHub(enabled), {
    rateLimit: () => false,
  });
  const response = await handleCommunityRequest(
    new Request("https://community.test/ramadan/community/today", {
      method: "POST",
      headers: {
        "content-type": "application/json",
        "x-forwarded-for": "198.51.100.33",
      },
      body: JSON.stringify({ dayKey: "2026-03-01" }),
    }),
    deps,
  );
  assertEquals(response.status, 429);
});