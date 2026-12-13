import { assertEquals } from "jsr:@std/assert";
import type { GitHubContents } from "./github.ts";
import { handleCommunityRequest, type CommunityDeps } from "./server.ts";

class UnusedGitHub implements GitHubContents {
  async getFile(): Promise<{ text: string; sha: string | null }> {
    return { text: "[]", sha: null };
  }
  async putFile(): Promise<"ok" | "conflict"> {
    throw new Error("not used");
  }
}

function rajabDeps(extra: Partial<CommunityDeps> = {}): CommunityDeps {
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

Deno.test("GET and POST /rajab/wird/completion", async () => {
  const community = rajabDeps();
  const get0 = await handleCommunityRequest(
    new Request(
      "https://community.test/rajab/wird/completion?dayKey=2026-12-13&wirdId=albaqara",
    ),
    community,
  );
  assertEquals(get0.status, 200);
  assertEquals(await get0.json(), {
    enabled: true,
    count: 0,
    dayKey: "2026-12-13",
    wirdId: "albaqara",
  });

  const post = await handleCommunityRequest(
    new Request("https://community.test/rajab/wird/completion", {
      method: "POST",
      body: JSON.stringify({ dayKey: "2026-12-13", wirdId: "albaqara" }),
    }),
    community,
  );
  assertEquals(post.status, 200);
  assertEquals(await post.json(), {
    enabled: true,
    count: 1,
    dayKey: "2026-12-13",
    wirdId: "albaqara",
  });

  const get1 = await handleCommunityRequest(
    new Request(
      "https://community.test/rajab/wird/completion?dayKey=2026-12-13&wirdId=albaqara",
    ),
    community,
  );
  assertEquals(get1.status, 200);
  assertEquals((await get1.json()).count, 1);
});