const { describe, it } = require('node:test');
const assert = require('node:assert/strict');
const {
  gitCommitDate,
  gitIsAncestor,
  isReplaceableNotes,
  notesFromCompare,
  parseReleaseList,
  planRelease,
  pullRequestFromMessage,
  releaseCommitConflict,
  releaseTag,
  selectPreviousRelease,
} = require('./release-notes');

const REPO = 'MahmoudMabrok/SaloAleh';

// GitHub releases with the remote tag commit (v4.7.0 is 503f83b, the December
// bump; its published_at is still the August release object).
const REAL_RELEASES = require('./release-notes.releases.json');

// Commit order is the history. v4.12.1 is on that line and numerically above
// v4.2.2, but it was committed earlier.
const HISTORY = [
  { tagName: 'vytu', publishedAt: '2026-08-10T17:52:38Z', isDraft: false, production: false, commitSha: 'h0' },
  { tagName: 'v4.12.1', publishedAt: '2026-10-23T19:37:17Z', isDraft: false, production: true, commitSha: 'h1' },
  { tagName: 'v4.1.8', publishedAt: '2026-10-31T16:48:30Z', isDraft: false, production: true, commitSha: 'h2' },
  { tagName: 'v4.2.0', publishedAt: '2026-11-06T09:44:05Z', isDraft: false, production: true, commitSha: 'h3' },
  { tagName: 'v4.2.1', publishedAt: '2026-11-06T16:07:45Z', isDraft: false, production: true, commitSha: 'h4' },
  { tagName: 'v4.2.2', publishedAt: '2026-11-08T19:24:24Z', isDraft: false, production: true, commitSha: 'h5' },
];
const HISTORY_HEAD = 'h6';

function ancestryOf(order) {
  const index = new Map(order.map((sha, i) => [sha, i]));
  return {
    isAncestor(ancestor, descendant) {
      const older = index.get(String(ancestor));
      const newer = index.get(String(descendant));
      return Number.isInteger(older) && Number.isInteger(newer) && older < newer;
    },
    commitDate(sha) {
      const at = index.get(String(sha));
      return Number.isInteger(at) ? Date.UTC(2026, 0, 1) + at * 86400000 : NaN;
    },
  };
}

const HISTORY_GRAPH = ancestryOf([...HISTORY.map((release) => release.commitSha), HISTORY_HEAD]);

function release(overrides) {
  return planRelease({
    version: '4.2.3',
    versionCode: '172',
    androidResult: 'success',
    iosResult: '',
    track: 'production',
    repo: REPO,
    releases: HISTORY,
    existing: { exists: false, body: '' },
    compare: { commits: [], total_commits: 0 },
    targetCommit: HISTORY_HEAD,
    isAncestor: HISTORY_GRAPH.isAncestor,
    commitDate: HISTORY_GRAPH.commitDate,
    ...overrides,
  });
}

describe('releaseTag', () => {
  it('prefixes the version name the way the deploy workflow always has', () => {
    assert.equal(releaseTag('4.2.2'), 'v4.2.2');
    assert.equal(releaseTag('4.1.2.1'), 'v4.1.2.1');
  });

  it('rejects a version that cannot be a single git tag', () => {
    assert.throws(() => releaseTag('4.2.2/hotfix'), /Invalid version name/);
    assert.throws(() => releaseTag('4.2.2 hotfix'), /Invalid version name/);
    assert.throws(() => releaseTag(''), /Invalid version name/);
  });
});

function choose(releases, tag, targetCommit, graph) {
  return selectPreviousRelease(releases, tag, {
    targetCommit,
    isAncestor: graph.isAncestor,
    commitDate: graph.commitDate,
  });
}

describe('selectPreviousRelease', () => {
  it('uses the latest production ancestor when the new tag does not exist yet', () => {
    assert.equal(choose(HISTORY, 'v4.2.3', HISTORY_HEAD, HISTORY_GRAPH), 'v4.2.2');
  });

  it('does not pick a higher semver that was committed earlier', () => {
    assert.equal(choose(HISTORY, 'v4.13.0', HISTORY_HEAD, HISTORY_GRAPH), 'v4.2.2');
  });

  it('ignores the current tag and uses the previous ancestor', () => {
    assert.equal(choose(HISTORY, 'v4.2.2', 'h5', HISTORY_GRAPH), 'v4.2.1');
    assert.equal(choose(HISTORY, 'v4.2.0', 'h3', HISTORY_GRAPH), 'v4.1.8');
  });

  it('does not use a descendant as the base of an older commit', () => {
    assert.equal(choose(HISTORY, 'v4.1.8', 'h2', HISTORY_GRAPH), 'v4.12.1');
  });

  it('ignores junk tags, drafts, and internal builds', () => {
    const releases = [
      { tagName: 'vtesyuuu', publishedAt: '2026-12-08T00:00:00Z', isDraft: false, production: false, commitSha: 'j1' },
      { tagName: 'v4.6.5.1', publishedAt: '2026-11-28T16:35:53Z', isDraft: false, production: false, commitSha: 'j2' },
      { tagName: 'v4.6.1', publishedAt: '2026-12-07T16:25:08Z', isDraft: false, production: true, commitSha: 'j3' },
      { tagName: 'v9.9.9', publishedAt: '2026-12-08T00:00:00Z', isDraft: true, production: true, commitSha: 'j4' },
      { tagName: 'v333', publishedAt: '2026-11-15T05:50:52Z', isDraft: false, production: true, commitSha: 'j0' },
    ];
    const graph = ancestryOf(['j0', 'j1', 'j2', 'j3', 'j4', 'j5']);
    assert.equal(choose(releases, 'v4.7.0', 'j5', graph), 'v4.6.1');
    assert.equal(choose([...releases].reverse(), 'v4.7.0', 'j5', graph), 'v4.6.1');
  });

  it('returns null when no production ancestor exists', () => {
    const releases = [
      { tagName: 'v1.2.0', publishedAt: '2026-05-01T00:00:00Z', isDraft: false, production: false, commitSha: 'k0' },
      { tagName: 'v1.1.0', publishedAt: '2026-06-01T00:00:00Z', isDraft: false, production: false, commitSha: 'k1' },
    ];
    const graph = ancestryOf(['k0', 'k1', 'k2']);
    assert.equal(choose(releases, 'v1.3.0', 'k2', graph), null);
    assert.equal(selectPreviousRelease([], 'v1.0.0'), null);
    assert.equal(choose(HISTORY, 'vytu', 'h0', HISTORY_GRAPH), null);
  });

  it('counts a two-part tag and a fourth numeric part, and skips the internal one', () => {
    const releases = [
      { tagName: 'v4.6.5', publishedAt: '2026-11-01T00:00:00Z', isDraft: false, production: true, commitSha: 'p0' },
      { tagName: 'v4.6.5.1', publishedAt: '2026-11-28T00:00:00Z', isDraft: false, production: false, commitSha: 'p1' },
      { tagName: 'v4.8', publishedAt: '2026-09-14T09:33:53Z', isDraft: false, production: true, commitSha: 'p2' },
    ];
    const graph = ancestryOf(['p0', 'p1', 'p2', 'p3']);
    assert.equal(choose(releases, 'v4.8.1', 'p3', graph), 'v4.8');
    assert.equal(choose(releases, 'v4.6.6', 'p1', graph), 'v4.6.5');
  });

  it('breaks a tie on the same commit by publish time, then by tag name', () => {
    const releases = [
      { tagName: 'v1.0', publishedAt: '2026-01-01T00:00:00Z', isDraft: false, production: true, commitSha: 'same' },
      { tagName: 'v1.0.0', publishedAt: '2026-01-01T00:00:00Z', isDraft: false, production: true, commitSha: 'same' },
    ];
    const graph = ancestryOf(['same', 'head']);
    assert.equal(choose(releases, 'v2.0.0', 'head', graph), 'v1.0.0');
    const later = [
      { tagName: 'v1.0.0', publishedAt: '2026-01-01T00:00:00Z', isDraft: false, production: true, commitSha: 'same' },
      { tagName: 'v1.0', publishedAt: '2026-06-01T00:00:00Z', isDraft: false, production: true, commitSha: 'same' },
    ];
    assert.equal(choose(later, 'v2.0.0', 'head', graph), 'v1.0');
  });
});

describe('major version jumps', () => {
  // Older 4.8–4.10 tags stay on the line with higher numbers. The December
  // v4.7.0 tag kept its August published_at after the tag moved.
  const LINE = ['c4102', 'c461', 'c470', 'c471', 'c500', 'c501', 'c502', 'c600'];
  const graph = ancestryOf(LINE);
  const releases = [
    { tagName: 'v4.10.2', publishedAt: '2026-09-19T17:41:01Z', isDraft: false, production: true, commitSha: 'c4102' },
    { tagName: 'v4.6.1', publishedAt: '2026-12-07T16:25:08Z', isDraft: false, production: true, commitSha: 'c461' },
    { tagName: 'v4.7.0', publishedAt: '2026-08-07T22:31:22Z', isDraft: false, production: true, commitSha: 'c470' },
    { tagName: 'v4.7.1', publishedAt: '2026-12-09T05:47:11Z', isDraft: false, production: true, commitSha: 'c471' },
    { tagName: 'v5.0.0', publishedAt: '2026-12-09T17:07:45Z', isDraft: false, production: true, commitSha: 'c500' },
    { tagName: 'v5.0.1', publishedAt: '2026-12-10T07:14:08Z', isDraft: false, production: true, commitSha: 'c501' },
    { tagName: 'v5.0.2', publishedAt: '2026-12-10T13:07:03Z', isDraft: false, production: true, commitSha: 'c502' },
    { tagName: 'vtesyuuu', publishedAt: '2026-12-11T00:00:00Z', isDraft: false, production: false, commitSha: 'c471' },
    { tagName: 'v4.99.0', publishedAt: '2026-12-12T00:00:00Z', isDraft: false, production: true, commitSha: 'side' },
  ];

  it('uses v4.7.1 as the base of 5.0.0, not v4.10.2', () => {
    assert.equal(choose(releases, 'v5.0.0', 'c500', graph), 'v4.7.1');
  });

  it('uses v5.0.0 as the base of 5.0.1', () => {
    assert.equal(choose(releases, 'v5.0.1', 'c501', graph), 'v5.0.0');
  });

  it('uses the latest 5.x ancestor as the base of 6.0.0', () => {
    assert.equal(choose(releases, 'v6.0.0', 'c600', graph), 'v5.0.2');
  });

  it('uses v4.7.0 as the base of v4.7.1 even though its published_at is older', () => {
    assert.equal(choose(releases, 'v4.7.1', 'c471', graph), 'v4.7.0');
  });

  it('ignores a newer production tag that is not an ancestor', () => {
    assert.equal(choose(releases, 'v5.0.0', 'c500', graph), 'v4.7.1');
    assert.notEqual(choose(releases, 'v6.0.0', 'c600', graph), 'v4.99.0');
  });
});

describe('selectPreviousRelease against real history', () => {
  const REAL_HEADS = {
    'v4.7.0': '503f83bb3bb6dcdb46ed41e1bf242efb256896da',
    'v4.7.1': '7ca03f0c2d135646b8159571a8b67de78da5a3f2',
    'v5.0.0': '9af784f457d0bb9e0b665a967f223c95fa72ab90',
    'v5.0.1': 'b8744868f7555ee5560652ce0c137739d396c636',
    'v5.0.2': '43991a034e3313538301e6bcc73947ff2984a081',
  };

  function fromHistory(tag) {
    return selectPreviousRelease(REAL_RELEASES, tag, {
      targetCommit: REAL_HEADS[tag],
      isAncestor: gitIsAncestor,
      commitDate: gitCommitDate,
    });
  }

  it('v4.7.1 is based on v4.7.0', () => {
    assert.equal(fromHistory('v4.7.1'), 'v4.7.0');
  });

  it('v5.0.0 is based on v4.7.1', () => {
    assert.equal(fromHistory('v5.0.0'), 'v4.7.1');
  });

  it('v5.0.1 is based on v5.0.0', () => {
    assert.equal(fromHistory('v5.0.1'), 'v5.0.0');
  });

  it('v5.0.2 is based on v5.0.1', () => {
    assert.equal(fromHistory('v5.0.2'), 'v5.0.1');
  });

  it('keeps the stale-tag guard and still names v4.6.1 as the December 4.7.0 base', () => {
    const august = 'a6982dfbd24ad48f631bbfcd63dd08ae65c316d6';
    const bump = REAL_HEADS['v4.7.0'];
    const plan = planRelease({
      version: '4.7.0',
      versionCode: '208',
      androidResult: 'success',
      iosResult: '',
      track: 'production',
      repo: REPO,
      releases: REAL_RELEASES,
      existing: { exists: true, body: '## v4.7.0\n\nWritten by hand.\n' },
      compare: null,
      tagCommit: august,
      targetCommit: bump,
      isAncestor: gitIsAncestor,
      commitDate: gitCommitDate,
    });
    assert.equal(plan.action, 'refuse');
    assert.equal(plan.notes, null);
    assert.equal(plan.previous, 'v4.6.1');
    assert.match(plan.reason, /not moved or deleted/);
    assert.match(plan.reason, /v4\.6\.1/);
  });
});

describe('pullRequestFromMessage', () => {
  it('reads a squash-merge subject and keeps an earlier parenthetical', () => {
    const pull = pullRequestFromMessage(
      'Revert idempotent flush token (#212): weekly total falls behind daily count (#227)\n\nbody',
    );
    assert.equal(pull.pr, '227');
    assert.equal(pull.title, 'Revert idempotent flush token (#212): weekly total falls behind daily count');
  });

  it('reads a merge commit and uses the title under the subject', () => {
    const pull = pullRequestFromMessage('Merge pull request #226 from MahmoudMabrok/rules\n\nDeploy database rules\n');
    assert.equal(pull.pr, '226');
    assert.equal(pull.title, 'Deploy database rules');
  });

  it('returns null for a direct commit', () => {
    assert.equal(pullRequestFromMessage('chore: bump version to 4.2.2 [skip ci]\n'), null);
  });

  it('still reads the pull number when stray characters follow it', () => {
    const pull = pullRequestFromMessage(
      'Add required schemaVersion field to gate main competition writes (#136)خخ\n\nbody',
    );
    assert.equal(pull.pr, '136');
    assert.equal(pull.title, 'Add required schemaVersion field to gate main competition writes خخ');
  });
});

describe('notesFromCompare', () => {
  const commits = [
    {
      sha: 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa',
      login: 'MahmoudMabrok',
      message: 'chore: round results 2026-11-06 [skip ci]',
    },
    {
      sha: 'bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb',
      login: 'MahmoudMabrok',
      message: 'Allow server-owned rank in Mohamed Lovers player transaction writes (#225)',
    },
    {
      sha: 'cccccccccccccccccccccccccccccccccccccccc',
      login: 'MahmoudMabrok',
      message: 'Allow server-owned rank in Mohamed Lovers player transaction writes (#225)',
    },
    {
      sha: 'dddddddddddddddddddddddddddddddddddddddd',
      login: 'not a login',
      message: 'chore: update landing page stats [skip ci]',
    },
  ];

  it('links each merged pull once and links other commits', () => {
    const notes = notesFromCompare({
      commits,
      total_commits: 4,
      repo: REPO,
      previousTag: 'v4.2.1',
      tag: 'v4.2.2',
    });
    assert.match(notes, /## What's Changed/);
    assert.match(
      notes,
      /\* Allow server-owned rank in Mohamed Lovers player transaction writes by @MahmoudMabrok in https:\/\/github\.com\/MahmoudMabrok\/SaloAleh\/pull\/225/,
    );
    assert.equal(notes.match(/\/pull\/225/g).length, 1);
    assert.match(
      notes,
      /\* chore: round results 2026-11-06 \[skip ci\] by @MahmoudMabrok in https:\/\/github\.com\/MahmoudMabrok\/SaloAleh\/commit\/aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa/,
    );
    assert.match(notes, /\* chore: update landing page stats \[skip ci\] in https:\/\/github\.com\/MahmoudMabrok\/SaloAleh\/commit\/dddddddddddddddddddddddddddddddddddddddd/);
    assert.match(
      notes,
      /\*\*Full Changelog\*\*: https:\/\/github\.com\/MahmoudMabrok\/SaloAleh\/compare\/v4\.2\.1\.\.\.v4\.2\.2/,
    );
    assert.doesNotMatch(notes, /Showing/);
  });

  it('says when the compare response was truncated', () => {
    const notes = notesFromCompare({
      commits: commits.slice(0, 1),
      total_commits: 400,
      repo: REPO,
      previousTag: 'v4.2.1',
      tag: 'v4.2.2',
    });
    assert.match(notes, /_Showing 1 of 400 commits\. The full changelog lists the rest\._/);
  });

  it('stays readable when the range is empty', () => {
    const notes = notesFromCompare({
      commits: [],
      total_commits: 0,
      repo: REPO,
      previousTag: 'v4.2.1',
      tag: 'v4.2.2',
    });
    assert.match(notes, /_No commits in this range\._/);
    assert.match(notes, /compare\/v4\.2\.1\.\.\.v4\.2\.2/);
  });
});

describe('isReplaceableNotes', () => {
  const legacy = [
    '## v4.2.1',
    '- **Version name:** 4.2.1',
    '- **Version code:** 167',
    '- ✅ Android published to Google Play (production)',
    '- ℹ️ iOS: skipped',
  ].join('\n');

  const legacyIosFailure = [
    '## v4.1.2',
    '- **Version name:** 4.1.2',
    '- **Version code:** 158',
    '- ✅ Android published to Google Play (internal)',
    '- ❌ iOS deploy failed',
  ].join('\n');

  it('treats empty and the historical status-only bodies as generated', () => {
    assert.equal(isReplaceableNotes(null), true);
    assert.equal(isReplaceableNotes('  \n'), true);
    assert.equal(isReplaceableNotes(legacy), true);
    assert.equal(isReplaceableNotes(`${legacy}\n`), true);
    assert.equal(isReplaceableNotes(legacyIosFailure), true);
  });

  it('keeps a body a person has written on', () => {
    assert.equal(isReplaceableNotes(`${legacy}\n\nShips the heart index.`), false);
    assert.equal(isReplaceableNotes('Hotfix for the login crash.'), false);
    assert.equal(isReplaceableNotes('## v4.2.1\n\nSee the forum post.'), false);
  });
});

describe('planRelease', () => {
  it('creates notes from the previous release, with pull and commit links', () => {
    const plan = release({
      compare: {
        total_commits: 2,
        commits: [
          {
            sha: 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa',
            login: 'MahmoudMabrok',
            message: 'Disable automatic runs of the Flush Instrumented Test workflow. (#238)',
          },
          {
            sha: 'bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb',
            login: 'github-actions[bot]',
            message: 'chore: bump version to 4.2.2 [skip ci]',
          },
        ],
      },
    });
    assert.equal(plan.action, 'create');
    assert.equal(plan.tag, 'v4.2.3');
    assert.equal(plan.previous, 'v4.2.2');
    assert.match(plan.notes, /<!-- saloaleh-release-notes:auto -->/);
    assert.match(plan.notes, /## v4\.2\.3/);
    assert.match(plan.notes, /- \*\*Version code:\*\* 172/);
    assert.match(plan.notes, /- ✅ Android published to Google Play \(production\)/);
    assert.match(plan.notes, /- ℹ️ iOS: skipped/);
    assert.match(plan.notes, /\/pull\/238/);
    assert.match(plan.notes, /by @github-actions\[bot\]/);
    assert.match(plan.notes, /compare\/v4\.2\.2\.\.\.v4\.2\.3/);
    assert.equal(isReplaceableNotes(plan.notes), true);
  });

  it('refreshes an existing status-only release against the prior tag', () => {
    const plan = release({
      version: '4.2.2',
      versionCode: '171',
      track: 'internal',
      existing: {
        exists: true,
        body: [
          '## v4.2.2',
          '- **Version name:** 4.2.2',
          '- **Version code:** 171',
          '- ✅ Android published to Google Play (internal)',
          '- ℹ️ iOS: skipped',
        ].join('\n'),
      },
      compare: { commits: [], total_commits: 0 },
    });
    assert.equal(plan.action, 'update');
    assert.equal(plan.previous, 'v4.2.1');
    assert.match(plan.notes, /compare\/v4\.2\.1\.\.\.v4\.2\.2/);
    assert.equal(isReplaceableNotes(plan.notes), true);
  });

  it('does not replace notes someone edited', () => {
    const plan = release({
      version: '4.2.2',
      existing: { exists: true, body: '## v4.2.2\n\nWritten by hand.\n' },
      compare: null,
      tagCommit: HISTORY_HEAD,
    });
    assert.equal(plan.action, 'keep');
    assert.equal(plan.notes, null);
    assert.equal(plan.previous, 'v4.2.1');
  });

  it('keeps the compare link when the commit list could not be loaded', () => {
    const plan = release({ compare: null, compareError: true });
    assert.equal(plan.action, 'create');
    assert.match(plan.notes, /_The commit list could not be loaded\._/);
    assert.match(plan.notes, /compare\/v4\.2\.2\.\.\.v4\.2\.3/);
    assert.doesNotMatch(plan.notes, /_No commits in this range\._/);
    assert.equal(isReplaceableNotes(plan.notes), true);
  });

  it('describes a first release without a compare link', () => {
    const plan = release({
      version: '1.0.0',
      releases: [],
      compare: null,
    });
    assert.equal(plan.action, 'create');
    assert.equal(plan.previous, null);
    assert.match(plan.notes, /_No previous release tag to compare against\._/);
    assert.doesNotMatch(plan.notes, /Full Changelog/);
    assert.equal(isReplaceableNotes(plan.notes), true);
  });

  it('keeps an Android failure and a successful iOS publish in the status block', () => {
    const plan = release({
      androidResult: 'failure',
      iosResult: 'success',
      versionCode: '',
      releases: [],
    });
    assert.match(plan.notes, /- ❌ Android deploy failed/);
    assert.match(plan.notes, /- ✅ iOS published to App Store Connect/);
    assert.doesNotMatch(plan.notes, /Version code/);
    assert.equal(isReplaceableNotes(plan.notes), true);
  });
});

describe('parseReleaseList', () => {
  it('reads one release per line and skips blanks', () => {
    const parsed = parseReleaseList(
      '\n{"tagName":"v4.2.2","publishedAt":"2026-11-08T19:24:24Z","isDraft":false}\n'
      + '{"tagName":"v4.2.1","publishedAt":"2026-11-06T16:07:45Z","isDraft":true}\n',
    );
    assert.deepEqual(parsed, [
      { tagName: 'v4.2.2', publishedAt: '2026-11-08T19:24:24Z', isDraft: false, production: false },
      { tagName: 'v4.2.1', publishedAt: '2026-11-06T16:07:45Z', isDraft: true, production: false },
    ]);
  });

  it('reads a production flag from the release body when the boolean is absent', () => {
    const parsed = parseReleaseList(
      '{"tagName":"v4.6.1","publishedAt":"2026-12-07T16:25:08Z","isDraft":false,'
      + '"body":"- ✅ Android published to Google Play (production)"}\n',
    );
    assert.equal(parsed[0].production, true);
  });
});

describe('releaseCommitConflict', () => {
  it('is silent when the tag is new or the shas were not supplied', () => {
    assert.equal(releaseCommitConflict({
      exists: false,
      tag: 'v4.7.0',
      tagCommit: 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa',
      targetCommit: 'bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb',
    }), null);
    assert.equal(releaseCommitConflict({ exists: true, tag: 'v4.7.0' }), null);
  });

  it('matches a short sha and rejects a different commit', () => {
    const full = '503f83bb3bb6dcdb46ed41e1bf242efb256896da';
    assert.equal(releaseCommitConflict({
      exists: true,
      tag: 'v4.7.0',
      tagCommit: full,
      targetCommit: '503f83b',
    }), null);
    const reason = releaseCommitConflict({
      exists: true,
      tag: 'v4.7.0',
      tagCommit: 'a6982dfbd24ad48f631bbfcd63dd08ae65c316d6',
      targetCommit: '',
    });
    assert.match(reason, /unknown/);
    assert.match(reason, /not moved or deleted/);
  });
});
