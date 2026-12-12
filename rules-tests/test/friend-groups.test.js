const fs = require('fs');
const path = require('path');
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require('@firebase/rules-unit-testing');

const UID_A = 'a'.repeat(64);
const UID_B = 'b'.repeat(64);
const GROUP_ID = 'grp-test-01';
const CODE = 'AB12CD34';

let env;

before(async () => {
  env = await initializeTestEnvironment({
    projectId: 'demo-saloaleh',
    database: {
      rules: fs.readFileSync(path.resolve(__dirname, '../../database.rules.json'), 'utf8'),
      host: '127.0.0.1',
      port: 9000,
    },
  });
});

after(async () => env && env.cleanup());

beforeEach(async () => env.clearDatabase());

const db = () => env.unauthenticatedContext().database();

async function seedGroup() {
  await env.withSecurityRulesDisabled(async (ctx) => {
    await ctx.database().ref(`groups/${GROUP_ID}`).set({
      name: 'فريق',
      ownerUid: UID_A,
      inviteCode: CODE,
      createdAt: '2026-12-09T12:00:00Z',
      members: { [UID_A]: true },
    });
    await ctx.database().ref(`groupCodes/${CODE}`).set(GROUP_ID);
    await ctx.database().ref(`userGroups/${UID_A}/${GROUP_ID}`).set(true);
  });
}

describe('friend groups RTDB rules', () => {
  it('rejects client writes to groups/{id}/stats', async () => {
    await seedGroup();
    await assertFails(
      db().ref(`groups/${GROUP_ID}/stats`).set({
        updatedAt: 1,
        totals: { today: 0, week: 0, allTime: 0 },
      }),
    );
  });

  it('allows reading group stats', async () => {
    await env.withSecurityRulesDisabled(async (ctx) => {
      await ctx.database().ref(`groups/${GROUP_ID}/stats/updatedAt`).set(99);
    });
    await assertSucceeds(db().ref(`groups/${GROUP_ID}/stats/updatedAt`).get());
  });

  it('rejects a second userGroups index when groupCount is 1', async () => {
    const g1 = 'group-one-xx';
    const g2 = 'group-two-xx';
    await env.withSecurityRulesDisabled(async (ctx) => {
      await ctx.database().ref(`userGroups/${UID_B}`).set({
        [g1]: true,
        groupCount: 1,
      });
    });
    await assertFails(db().ref(`userGroups/${UID_B}/${g2}`).set(true));
  });

  it('rejects joining a second group members node when already in another group', async () => {
    const otherGroup = 'grp-other-02';
    await env.withSecurityRulesDisabled(async (ctx) => {
      await ctx.database().ref(`groups/${otherGroup}/members/${UID_B}`).set(true);
      await ctx.database().ref(`userGroups/${UID_B}/${otherGroup}`).set(true);
      await ctx.database().ref(`userGroups/${UID_B}/groupCount`).set(1);
      await ctx.database().ref(`groups/${GROUP_ID}`).set({
        name: 'فريق',
        ownerUid: UID_A,
        inviteCode: CODE,
        members: { [UID_A]: true },
      });
    });
    await assertFails(db().ref(`groups/${GROUP_ID}/members/${UID_B}`).set(true));
  });

  it('allows create-once groupCodes mapping', async () => {
    await assertSucceeds(db().ref(`groupCodes/${CODE}`).set(GROUP_ID));
    await assertFails(db().ref(`groupCodes/${CODE}`).set('other-grp'));
  });

  it('allows member to add self under groups members', async () => {
    await seedGroup();
    await assertSucceeds(
      db().ref(`groups/${GROUP_ID}/members/${UID_B}`).set(true),
    );
  });

  it('allows reading groupsLeaderboard/current', async () => {
    await env.withSecurityRulesDisabled(async (ctx) => {
      await ctx.database().ref('groupsLeaderboard/current/roundId').set('2026-12-12');
    });
    await assertSucceeds(db().ref('groupsLeaderboard/current').get());
  });

  it('rejects client writes to groupsLeaderboard', async () => {
    await assertFails(
      db().ref('groupsLeaderboard/current').set({ roundId: 'x', entries: [] }),
    );
  });

  it('allows join request create and cancel for requester index', async () => {
    await seedGroup();
    const requester = 'c'.repeat(64);
    const payload = { displayName: 'زائر', countryCode: 'EG', requestedAt: Date.now() };
    await assertSucceeds(
      db().ref(`groups/${GROUP_ID}/joinRequests/${requester}`).set(payload),
    );
    await assertSucceeds(
      db().ref(`userJoinRequests/${requester}/groupId`).set(GROUP_ID),
    );
    await assertFails(
      db().ref(`groups/${GROUP_ID}/joinRequests/${requester}`).set({
        displayName: 'آخر',
        countryCode: 'EG',
        requestedAt: Date.now(),
      }),
    );
    await assertSucceeds(
      db().ref(`groups/${GROUP_ID}/joinRequests/${requester}`).remove(),
    );
    await assertSucceeds(db().ref(`userJoinRequests/${requester}/groupId`).remove());
  });

  it('rejects join request when user already in a group', async () => {
    await seedGroup();
    const requester = 'd'.repeat(64);
    await env.withSecurityRulesDisabled(async (ctx) => {
      await ctx.database().ref(`userGroups/${requester}/groupCount`).set(1);
    });
    await assertFails(
      db().ref(`groups/${GROUP_ID}/joinRequests/${requester}`).set({
        displayName: 'زائر',
        countryCode: 'EG',
        requestedAt: Date.now(),
      }),
    );
  });

  it('rejects second pending join request for same user to another group', async () => {
    const otherGroup = 'grp-other-99';
    await seedGroup();
    const requester = 'e'.repeat(64);
    await env.withSecurityRulesDisabled(async (ctx) => {
      await ctx.database().ref(`groups/${otherGroup}/name`).set('أخرى');
    });
    await assertSucceeds(
      db().ref(`userJoinRequests/${requester}/groupId`).set(GROUP_ID),
    );
    await assertFails(
      db().ref(`userJoinRequests/${requester}/groupId`).set(otherGroup),
    );
  });
});