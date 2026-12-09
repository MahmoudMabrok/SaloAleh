import { GitHubContentsClient } from "./github.ts";
import { createRateLimiter } from "./rate_limit.ts";
import { handleCommunityRequest, type CommunityDeps } from "./server.ts";

const HOUR_MS = 60 * 60 * 1000;

let liveKv: Deno.Kv | null = null;

export function liveDeps(): CommunityDeps {
  const token = Deno.env.get("GITHUB_TOKEN") ?? "";
  const repo = Deno.env.get("GITHUB_REPO") ?? "MahmoudMabrok/SaloAleh";
  const branch = Deno.env.get("GITHUB_BRANCH") ?? "main";
  const perIp = createRateLimiter({ limit: 5, windowMs: HOUR_MS });
  const globalLimit = createRateLimiter({ limit: 60, windowMs: HOUR_MS });
  const groupMutatePerIp = createRateLimiter({ limit: 20, windowMs: HOUR_MS });
  const groupMutatePerUid = createRateLimiter({ limit: 30, windowMs: HOUR_MS });
  return {
    github: new GitHubContentsClient({ token, repo, branch }),
    tokenPresent: token.length > 0,
    rateLimit: (ip) => perIp(ip) && globalLimit("global"),
    groupMutateRateLimit: (ip) => groupMutatePerIp(ip) && globalLimit("global-groups"),
    groupUidRateLimit: (uid) => groupMutatePerUid(uid),
    openKv: async () => {
      if (!liveKv) liveKv = await Deno.openKv();
      return liveKv;
    },
  };
}

if (import.meta.main) {
  const deps = liveDeps();
  Deno.serve((request) => handleCommunityRequest(request, deps));
}
