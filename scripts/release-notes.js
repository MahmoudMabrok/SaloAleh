// Builds the GitHub Release body for the deploy workflow.
//
// The previous release is the most recent non-draft production release whose
// tag commit is a strict ancestor of the commit being released
// (`git merge-base --is-ancestor`). "Most recent" is the tagged commit's
// committer date, then the release's published_at (or created_at). Version
// numbers are not the order: v4.10.2 is numerically above v4.7.1 and is an
// ancestor of v5.0.0, but it was committed in September, so v5.0.0's base is
// v4.7.1. published_at alone is also wrong for v4.7.0: that release object
// still says August 2026 after the tag was moved onto the December bump, so
// the commit date is what puts it ahead of v4.6.1 for v4.7.1.
//
// A tag counts when it is vMAJOR.MINOR, vMAJOR.MINOR.PATCH, or those plus a
// fourth numeric part. Two numeric parts are included because this repo
// shipped v4.8. Anything else (vtesyuuu, vtest3, v333, vr.t.y) is ignored.
// Production means the body says the build was published to the production
// Play track.
//
// If a tag for this version already exists and points at a different commit
// than the one being released, the step fails. The tag is not moved or
// deleted. Notes that were edited by hand are left alone when the tag does
// point at this commit. Empty notes, the old status-only body, and a body
// this script still recognizes as its own are safe to replace.

const { execFileSync } = require('node:child_process');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');

const AUTO_MARKER_LINE = '<!-- saloaleh-release-notes:auto -->';

const STATUS_LINE = [
  /^## v\S+$/,
  /^- \*\*Version name:\*\* \S+$/,
  /^- \*\*Version code:\*\* \d+$/,
  /^- ✅ Android published to Google Play \([^()\n]+\)$/,
  /^- ❌ Android deploy failed$/,
  /^- ✅ iOS published to App Store Connect$/,
  /^- ❌ iOS deploy failed$/,
  /^- ℹ️ iOS: \S+$/,
];

const CHANGELOG_LINE = [
  /^<!-- saloaleh-release-notes:auto -->$/,
  /^## What's Changed$/,
  /^\* .+ in https:\/\/github\.com\/[A-Za-z0-9_.-]+\/[A-Za-z0-9_.-]+\/(pull\/\d+|commit\/[0-9a-f]{7,40})$/,
  /^\*\*Full Changelog\*\*: https:\/\/github\.com\/\S+$/,
  /^_No previous release tag to compare against\._$/,
  /^_No commits in this range\._$/,
  /^_The commit list could not be loaded\._$/,
  /^_Showing \d+ of \d+ commits\. The full changelog lists the rest\._$/,
];

function releaseTag(version) {
  if (typeof version !== 'string' || !/^[0-9A-Za-z][0-9A-Za-z._+-]*$/.test(version)) {
    throw new Error(`Invalid version name '${version}'`);
  }
  return `v${version}`;
}

function assertRepo(repo) {
  if (typeof repo !== 'string' || !/^[A-Za-z0-9_.-]+\/[A-Za-z0-9_.-]+$/.test(repo)) {
    throw new Error(`Unexpected repository '${repo}'`);
  }
}

const PRODUCTION_BODY = /Android published to Google Play \(production\)/;

// 2, 3, or 4 numeric components. v4.8 is a real production tag; v4.6.5.1 is
// the internal build that must not outrank v4.6.1 on a production deploy.
function parseVersionTag(tag) {
  if (typeof tag !== 'string') return null;
  const match = /^v(\d+(?:\.\d+){1,3})$/.exec(tag);
  if (!match) return null;
  return match[1].split('.').map((part) => Number(part));
}

function isProductionRelease(release) {
  if (!release) return false;
  if (release.production === true) return true;
  return PRODUCTION_BODY.test(String(release.body || ''));
}

function releaseTime(release) {
  const published = Date.parse(release && release.publishedAt);
  if (Number.isFinite(published)) return published;
  const created = Date.parse(release && release.createdAt);
  return Number.isFinite(created) ? created : NaN;
}

function releaseCommitSha(release) {
  if (!release) return '';
  const sha = release.commitSha || release.sha || '';
  return String(sha).trim().toLowerCase();
}

// Previous release = latest production ancestor of targetCommit.
// isAncestor(ancestorSha, descendantSha) is git merge-base --is-ancestor.
// commitDate(sha) is that commit's committer time. Without either, callers
// that only have publish times (older unit tests) rank by published_at.
function selectPreviousRelease(releases, currentTag, options) {
  const opts = options || {};
  const targetCommit = opts.targetCommit ? String(opts.targetCommit).trim().toLowerCase() : '';
  const isAncestor = typeof opts.isAncestor === 'function' ? opts.isAncestor : null;
  const commitDate = typeof opts.commitDate === 'function' ? opts.commitDate : null;

  const candidates = (releases || []).filter((release) => {
    if (!release || release.isDraft) return false;
    if (release.tagName === currentTag) return false;
    if (!parseVersionTag(release.tagName)) return false;
    if (!isProductionRelease(release)) return false;
    const sha = releaseCommitSha(release);
    if (isAncestor) {
      if (!targetCommit || !sha) return false;
      if (sameCommit(sha, targetCommit)) return false;
      if (!isAncestor(sha, targetCommit)) return false;
    }
    return true;
  });

  const ranked = candidates.map((release) => {
    const sha = releaseCommitSha(release);
    let rank = NaN;
    if (commitDate && sha) {
      const at = commitDate(sha);
      if (Number.isFinite(at)) rank = at;
    }
    if (!Number.isFinite(rank)) rank = releaseTime(release);
    return { release, rank };
  });
  ranked.sort((a, b) => {
    const aOk = Number.isFinite(a.rank);
    const bOk = Number.isFinite(b.rank);
    if (aOk && bOk && a.rank !== b.rank) return b.rank - a.rank;
    if (aOk !== bOk) return aOk ? -1 : 1;
    const aTime = releaseTime(a.release);
    const bTime = releaseTime(b.release);
    if (Number.isFinite(aTime) && Number.isFinite(bTime) && aTime !== bTime) return bTime - aTime;
    if (a.release.tagName === b.release.tagName) return 0;
    return a.release.tagName < b.release.tagName ? 1 : -1;
  });
  return ranked.length > 0 ? ranked[0].release.tagName : null;
}

function sameCommit(left, right) {
  const a = String(left || '').trim().toLowerCase();
  const b = String(right || '').trim().toLowerCase();
  if (!a || !b) return false;
  if (a === b) return true;
  if (!/^[0-9a-f]{7,40}$/.test(a) || !/^[0-9a-f]{7,40}$/.test(b)) return false;
  const [shorter, longer] = a.length <= b.length ? [a, b] : [b, a];
  return longer.startsWith(shorter);
}

// Null when the existing tag is the commit being released, or when the caller
// did not supply either sha (unit tests of note generation). A release that
// already exists must pass both shas from main(); a missing sha then refuses.
function releaseCommitConflict({ exists, tag, tagCommit, targetCommit }) {
  if (!exists) return null;
  // targetCommit is also the ancestry head. Only compare when the caller
  // resolved the existing tag; a missing tag sha ('' ) still refuses.
  if (tagCommit == null) return null;
  if (sameCommit(tagCommit, targetCommit)) return null;
  const at = tagCommit || 'unknown';
  const want = targetCommit || 'unknown';
  return `Tag ${tag} already exists and points at ${at}, but this release is commit ${want}. `
    + 'Refusing to edit that release. The tag was not moved or deleted.';
}

function isAutoLine(line) {
  return STATUS_LINE.some((pattern) => pattern.test(line))
    || CHANGELOG_LINE.some((pattern) => pattern.test(line));
}

function isReplaceableNotes(body) {
  if (body == null) return true;
  const lines = String(body)
    .split(/\r?\n/)
    .map((line) => line.trim())
    .filter((line) => line.length > 0);
  if (lines.length === 0) return true;
  return lines.every(isAutoLine);
}

function buildStatusSection({ version, versionCode, androidResult, iosResult, track }) {
  releaseTag(version);
  const lines = [
    AUTO_MARKER_LINE,
    `## v${version}`,
    `- **Version name:** ${version}`,
  ];
  const code = versionCode == null ? '' : String(versionCode).trim();
  if (code.length > 0) {
    if (!/^[0-9]+$/.test(code)) throw new Error(`Invalid version code '${versionCode}'`);
    lines.push(`- **Version code:** ${code}`);
  }
  if (androidResult === 'success') {
    const safeTrack = String(track || '').trim();
    if (!/^[A-Za-z0-9_.-]+$/.test(safeTrack)) throw new Error(`Invalid Play track '${track}'`);
    lines.push(`- ✅ Android published to Google Play (${safeTrack})`);
  } else {
    lines.push('- ❌ Android deploy failed');
  }
  if (iosResult === 'success') {
    lines.push('- ✅ iOS published to App Store Connect');
  } else {
    const status = String(iosResult || '').trim() || 'skipped';
    if (!/^[A-Za-z0-9_.-]+$/.test(status)) throw new Error(`Invalid iOS result '${iosResult}'`);
    lines.push(`- ℹ️ iOS: ${status}`);
  }
  return lines.join('\n');
}

function subjectOf(message) {
  const first = String(message || '').split(/\r?\n/)[0] || '';
  return first.trim();
}

function pullRequestFromMessage(message) {
  const lines = String(message || '').split(/\r?\n/);
  const subject = (lines[0] || '').trim();
  const merge = subject.match(/^Merge pull request #(\d+)\b/);
  if (merge) {
    const rest = lines.slice(1).map((line) => line.trim()).filter((line) => line.length > 0);
    const title = (rest[0] || `Pull request #${merge[1]}`).replace(/\s+/g, ' ').trim();
    return { pr: merge[1], title };
  }
  // Squash merges end in (#123). Keep the last marker when an earlier
  // parenthetical is part of the title, and still recognize it when a few
  // stray characters were left after the marker.
  const matches = [...subject.matchAll(/\(#(\d+)\)/g)];
  if (matches.length > 0) {
    const last = matches[matches.length - 1];
    const title = `${subject.slice(0, last.index)}${subject.slice(last.index + last[0].length)}`
      .replace(/\s+/g, ' ')
      .trim();
    return { pr: last[1], title: title || `Pull request #${last[1]}` };
  }
  return null;
}

function validLogin(login) {
  if (typeof login !== 'string') return '';
  const trimmed = login.trim();
  if (!/^[A-Za-z0-9][A-Za-z0-9-]*(\[bot\])?$/.test(trimmed)) return '';
  return trimmed;
}

function compareUrl(repo, previousTag, tag) {
  return `https://github.com/${repo}/compare/${encodeURIComponent(previousTag)}...${encodeURIComponent(tag)}`;
}

function changelogBullet({ title, login, url }) {
  const safeTitle = String(title || '').replace(/\s+/g, ' ').trim();
  const who = login ? ` by @${login}` : '';
  return `* ${safeTitle}${who} in ${url}`;
}

function notesFromCompare({ commits, totalCommits, total_commits, repo, previousTag, tag }) {
  assertRepo(repo);
  const rows = Array.isArray(commits) ? commits : [];
  const seenPr = new Set();
  const seenSha = new Set();
  const bullets = [];

  for (const commit of rows) {
    if (!commit) continue;
    const sha = String(commit.sha || '').toLowerCase();
    if (!/^[0-9a-f]{7,40}$/.test(sha) || seenSha.has(sha)) continue;
    seenSha.add(sha);
    const login = validLogin(commit.login);
    const pull = pullRequestFromMessage(commit.message);
    if (pull) {
      if (seenPr.has(pull.pr)) continue;
      seenPr.add(pull.pr);
      bullets.push(changelogBullet({
        title: pull.title,
        login,
        url: `https://github.com/${repo}/pull/${pull.pr}`,
      }));
      continue;
    }
    const title = subjectOf(commit.message).replace(/\s+/g, ' ').trim() || `Commit ${sha.slice(0, 7)}`;
    bullets.push(changelogBullet({
      title,
      login,
      url: `https://github.com/${repo}/commit/${sha}`,
    }));
  }

  const lines = ["## What's Changed"];
  if (bullets.length === 0) {
    lines.push('_No commits in this range._');
  } else {
    lines.push(...bullets);
  }

  const total = Number.isFinite(totalCommits) ? totalCommits : Number(total_commits);
  if (Number.isFinite(total) && rows.length > 0 && total > rows.length) {
    lines.push(`_Showing ${rows.length} of ${total} commits. The full changelog lists the rest._`);
  }
  lines.push('');
  lines.push(`**Full Changelog**: ${compareUrl(repo, previousTag, tag)}`);
  return lines.join('\n');
}

function noPreviousReleaseChangelog() {
  return "## What's Changed\n_No previous release tag to compare against._";
}

function unavailableChangelog(repo, previousTag, tag) {
  return [
    "## What's Changed",
    '_The commit list could not be loaded._',
    '',
    `**Full Changelog**: ${compareUrl(repo, previousTag, tag)}`,
  ].join('\n');
}

function composeReleaseNotes({ status, changelog }) {
  return `${status.trim()}\n\n${changelog.trim()}\n`;
}

function planRelease({
  version,
  versionCode,
  androidResult,
  iosResult,
  track,
  repo,
  releases,
  existing,
  compare,
  compareError,
  tagCommit,
  targetCommit,
  isAncestor,
  commitDate,
}) {
  assertRepo(repo);
  const tag = releaseTag(version);
  const previous = selectPreviousRelease(releases, tag, {
    track,
    targetCommit,
    isAncestor,
    commitDate,
  });
  const exists = Boolean(existing && existing.exists);
  const conflict = releaseCommitConflict({ exists, tag, tagCommit, targetCommit });
  if (conflict) {
    const base = previous ? ` The changelog base would have been ${previous}.` : '';
    return { action: 'refuse', tag, previous, notes: null, reason: `${conflict}${base}` };
  }
  if (exists && !isReplaceableNotes(existing.body)) {
    return { action: 'keep', tag, previous, notes: null };
  }
  let changelog;
  if (!previous) {
    changelog = noPreviousReleaseChangelog();
  } else if (compareError) {
    changelog = unavailableChangelog(repo, previous, tag);
  } else {
    changelog = notesFromCompare({
      commits: compare && compare.commits,
      totalCommits: compare && (compare.totalCommits ?? compare.total_commits),
      repo,
      previousTag: previous,
      tag,
    });
  }
  const notes = composeReleaseNotes({
    status: buildStatusSection({ version, versionCode, androidResult, iosResult, track }),
    changelog,
  });
  if (!isReplaceableNotes(notes)) {
    throw new Error('Generated release notes do not match the auto-notes allowlist.');
  }
  return { action: exists ? 'update' : 'create', tag, previous, notes };
}

function parseReleaseList(ndjson) {
  const releases = [];
  for (const line of String(ndjson || '').split(/\r?\n/)) {
    const trimmed = line.trim();
    if (!trimmed) continue;
    const row = JSON.parse(trimmed);
    releases.push({
      tagName: typeof row.tagName === 'string' ? row.tagName : '',
      publishedAt: row.publishedAt || null,
      isDraft: Boolean(row.isDraft),
      production: row.production === true || PRODUCTION_BODY.test(String(row.body || '')),
    });
  }
  return releases;
}

function errorText(err) {
  const stderr = err && err.stderr ? err.stderr.toString() : '';
  const stdout = err && err.stdout ? err.stdout.toString() : '';
  return `${stderr}\n${stdout}`.trim();
}

function runGh(args) {
  try {
    return execFileSync('gh', args, {
      encoding: 'utf8',
      maxBuffer: 32 * 1024 * 1024,
      env: process.env,
    });
  } catch (err) {
    const detail = errorText(err) || (err && err.message) || 'unknown error';
    const wrapped = new Error(`gh ${args[0]} failed: ${detail}`);
    wrapped.stderr = detail;
    throw wrapped;
  }
}

function fetchReleaseList(repo) {
  const raw = runGh([
    'api',
    '--paginate',
    `repos/${repo}/releases?per_page=100`,
    '--jq',
    '.[] | {tagName:.tag_name, publishedAt:.published_at, isDraft:.draft, production:((.body // "") | test("Android published to Google Play \\\\(production\\\\)"))}',
  ]);
  return parseReleaseList(raw);
}

function fetchCompare(repo, base, head) {
  const raw = runGh([
    'api',
    `repos/${repo}/compare/${encodeURIComponent(base)}...${encodeURIComponent(head)}`,
    '--jq',
    '{total_commits:.total_commits, commits:[.commits[]? | {sha:.sha, login:(.author.login // ""), message:(.commit.message // "")}]}',
  ]);
  return JSON.parse(raw);
}

function readExistingRelease(tag) {
  try {
    const raw = runGh(['release', 'view', tag, '--json', 'body', '--jq', '.body']);
    const body = raw.replace(/\n$/, '');
    return { exists: true, body: body === 'null' ? '' : body };
  } catch (err) {
    if (/release not found/i.test(`${err.stderr || ''}\n${err.message || ''}`)) {
      return { exists: false, body: '' };
    }
    throw err;
  }
}

function runGhVisible(args) {
  try {
    execFileSync('gh', args, { stdio: 'inherit', env: process.env });
  } catch (err) {
    const detail = errorText(err) || (err && err.message) || 'unknown error';
    throw new Error(`gh ${args[0]} failed: ${detail}`);
  }
}

function fetchCommitSha(repo, ref) {
  const raw = runGh([
    'api',
    `repos/${repo}/commits/${encodeURIComponent(ref)}`,
    '--jq',
    '.sha',
  ]);
  const sha = raw.trim().toLowerCase();
  if (!/^[0-9a-f]{40}$/.test(sha)) {
    throw new Error(`Could not resolve a commit for '${ref}'.`);
  }
  return sha;
}

function gitOutput(args) {
  try {
    return execFileSync('git', args, {
      encoding: 'utf8',
      stdio: ['ignore', 'pipe', 'ignore'],
    }).trim();
  } catch (err) {
    return '';
  }
}

// The deploy job commits the version bump and pushes it before this script
// runs, on the branch named by RELEASE_TARGET. That local HEAD is the commit
// being released. A branch name that is not the checkout falls back to the
// GitHub commit API (a dry-run from another branch).
function gitIsAncestor(ancestor, descendant) {
  const older = String(ancestor || '').trim();
  const newer = String(descendant || '').trim();
  if (!/^[0-9a-f]{7,40}$/i.test(older) || !/^[0-9a-f]{7,40}$/i.test(newer)) return false;
  try {
    execFileSync('git', ['merge-base', '--is-ancestor', older, newer], {
      stdio: 'ignore',
    });
    return true;
  } catch (err) {
    // exit 1: not an ancestor. exit 128: the object is not in this clone.
    return false;
  }
}

function gitCommitDate(sha) {
  const id = String(sha || '').trim();
  if (!/^[0-9a-f]{7,40}$/i.test(id)) return NaN;
  try {
    const raw = execFileSync('git', ['log', '-1', '--format=%cI', id], {
      encoding: 'utf8',
      stdio: ['ignore', 'pipe', 'ignore'],
    }).trim();
    const at = Date.parse(raw);
    return Number.isFinite(at) ? at : NaN;
  } catch (err) {
    return NaN;
  }
}

function ensureAncestorHistory() {
  const shallow = gitOutput(['rev-parse', '--is-shallow-repository']);
  if (shallow !== 'true') return;
  execFileSync('git', ['fetch', '--no-tags', '--unshallow', 'origin'], {
    stdio: 'inherit',
  });
}

// Remote tag SHAs, not the local refs. A local tag can still point at an old
// commit after the remote tag was moved (v4.7.0).
function fetchRemoteTagCommits() {
  let raw = '';
  try {
    raw = execFileSync('git', ['ls-remote', 'origin', 'refs/tags/*'], {
      encoding: 'utf8',
      maxBuffer: 8 * 1024 * 1024,
      stdio: ['ignore', 'pipe', 'pipe'],
    });
  } catch (err) {
    console.error(err && err.message ? err.message : err);
    return new Map();
  }
  const commits = new Map();
  const peeled = new Map();
  for (const line of raw.split(/\r?\n/)) {
    const match = /^([0-9a-f]{40})\s+refs\/tags\/(.+)$/i.exec(line.trim());
    if (!match) continue;
    const sha = match[1].toLowerCase();
    const name = match[2];
    if (name.endsWith('^{}')) peeled.set(name.slice(0, -3), sha);
    else commits.set(name, sha);
  }
  for (const [name, sha] of peeled) commits.set(name, sha);
  return commits;
}

function resolveReleaseCommit(repo, target) {
  const requested = String(target || '').trim();
  if (/^[0-9a-f]{7,40}$/i.test(requested)) return requested.toLowerCase();
  const head = gitOutput(['rev-parse', 'HEAD']);
  const branch = gitOutput(['rev-parse', '--abbrev-ref', 'HEAD']);
  const headSha = /^[0-9a-f]{40}$/i.test(head) ? head.toLowerCase() : '';
  if (headSha && requested && requested === branch) return headSha;
  if (!requested || requested === 'HEAD') {
    if (headSha) return headSha;
    throw new Error('Could not resolve the commit being released.');
  }
  return fetchCommitSha(repo, requested);
}

function readCommitSha(repo, ref) {
  try {
    return fetchCommitSha(repo, ref);
  } catch (err) {
    console.error(err && err.message ? err.message : err);
    return '';
  }
}

function writeRelease({ tag, notes, exists, target }) {
  const notesFile = path.join(process.env.RUNNER_TEMP || os.tmpdir(), `release-notes-${tag}.md`);
  fs.writeFileSync(notesFile, notes.endsWith('\n') ? notes : `${notes}\n`);
  if (exists) {
    runGhVisible(['release', 'edit', tag, '--notes-file', notesFile]);
    return;
  }
  const args = ['release', 'create', tag, '--title', tag, '--notes-file', notesFile];
  if (target) args.push('--target', target);
  runGhVisible(args);
}

function main() {
  const dryRun = process.argv.includes('--dry-run');
  const version = process.env.RELEASE_VERSION || '';
  if (!version) {
    throw new Error('RELEASE_VERSION is required (the version name, e.g. 4.2.3).');
  }
  const repo = process.env.RELEASE_REPO || process.env.GITHUB_REPOSITORY || '';
  assertRepo(repo);
  const tag = releaseTag(version);
  const track = process.env.RELEASE_TRACK || '';
  const releases = fetchReleaseList(repo);
  const tagCommits = fetchRemoteTagCommits();
  for (const release of releases) {
    const sha = tagCommits.get(release.tagName);
    if (sha) release.commitSha = sha;
  }
  try {
    ensureAncestorHistory();
  } catch (err) {
    console.error(err && err.message ? err.message : err);
  }
  const existing = readExistingRelease(tag);
  const target = process.env.RELEASE_TARGET || process.env.GITHUB_REF_NAME || 'HEAD';
  let targetCommit = null;
  try {
    targetCommit = resolveReleaseCommit(repo, target);
  } catch (err) {
    console.error(err && err.message ? err.message : err);
    targetCommit = '';
  }
  const previous = selectPreviousRelease(releases, tag, {
    track,
    targetCommit,
    isAncestor: gitIsAncestor,
    commitDate: gitCommitDate,
  });
  console.log(previous
    ? `Previous release tag: ${previous}`
    : 'No previous release tag (first release).');

  let tagCommit = null;
  if (existing.exists) {
    tagCommit = tagCommits.get(tag) || readCommitSha(repo, tag);
    console.log(`Existing tag ${tag} points at ${tagCommit || 'unknown'}; release commit is ${targetCommit || 'unknown'}.`);
  }
  const conflict = releaseCommitConflict({
    exists: existing.exists,
    tag,
    tagCommit,
    targetCommit,
  });

  let compare = null;
  let compareError = false;
  if (!conflict && previous && !(existing.exists && !isReplaceableNotes(existing.body))) {
    const head = existing.exists
      ? tag
      : (process.env.RELEASE_TARGET || process.env.GITHUB_REF_NAME || 'HEAD');
    console.log(`Changelog range: ${previous}...${head}`);
    try {
      compare = fetchCompare(repo, previous, head);
    } catch (err) {
      // Still publish the release. A missed commit list can be regenerated;
      // a failed release step cannot be retried without another Play upload.
      compareError = true;
      console.error(err && err.message ? err.message : err);
    }
  }

  const plan = planRelease({
    version,
    versionCode: process.env.RELEASE_VERSION_CODE || '',
    androidResult: process.env.RELEASE_ANDROID_RESULT || '',
    iosResult: process.env.RELEASE_IOS_RESULT || '',
    track,
    repo,
    releases,
    existing,
    compare,
    compareError,
    tagCommit,
    targetCommit,
    isAncestor: gitIsAncestor,
    commitDate: gitCommitDate,
  });

  if (plan.action === 'refuse') {
    throw new Error(plan.reason);
  }
  if (plan.action === 'keep') {
    console.log(`Release ${tag} already has notes that were not generated by this workflow; leaving them unchanged.`);
    return;
  }
  if (dryRun) {
    console.log(plan.action === 'update' ? `Would update ${tag}` : `Would create ${tag}`);
    console.log('-----');
    process.stdout.write(plan.notes);
    return;
  }
  writeRelease({
    tag,
    notes: plan.notes,
    exists: existing.exists,
    target: process.env.RELEASE_TARGET || process.env.GITHUB_REF_NAME || '',
  });
  console.log(plan.action === 'update' ? `Updated ${tag}` : `Created ${tag}`);
}

module.exports = {
  AUTO_MARKER_LINE,
  releaseTag,
  selectPreviousRelease,
  gitIsAncestor,
  gitCommitDate,
  releaseCommitConflict,
  isReplaceableNotes,
  buildStatusSection,
  pullRequestFromMessage,
  notesFromCompare,
  composeReleaseNotes,
  planRelease,
  parseReleaseList,
};

if (require.main === module) {
  try {
    main();
  } catch (err) {
    console.error(err && err.message ? err.message : err);
    process.exit(1);
  }
}
