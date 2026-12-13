const fs = require('fs');
const path = require('path');
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require('@firebase/rules-unit-testing');

const UID_A = 'a'.repeat(64);
const UID_B = 'b'.repeat(64);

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

function completionRef(type, periodKey, uid) {
  return db().ref(`rajab/completions/${type}/${periodKey}/${uid}`);
}

describe('rajab completions RTDB rules', () => {
  it('denies public read of completion names', async () => {
    await env.withSecurityRulesDisabled(async (ctx) => {
      await ctx.database().ref(`rajab/completions/baqara/2026-12-13/${UID_A}`).set({
        name: 'أحمد',
        country: 'EG',
        at: 1,
      });
    });
    await assertFails(completionRef('baqara', '2026-12-13', UID_A).get());
  });

  it('allows first write with valid fields', async () => {
    await assertSucceeds(
      completionRef('baqara', '2026-12-13', UID_A).set({
        name: 'أحمد',
        country: 'EG',
        at: { '.sv': 'timestamp' },
      }),
    );
  });

  it('rejects overwrite of an existing completion', async () => {
    await assertSucceeds(
      completionRef('salawat1000', '2026-12-13', UID_A).set({
        name: 'أحمد',
        country: 'EG',
        at: { '.sv': 'timestamp' },
      }),
    );
    await assertFails(
      completionRef('salawat1000', '2026-12-13', UID_A).set({
        name: 'آخر',
        country: 'EG',
        at: { '.sv': 'timestamp' },
      }),
    );
  });

  it('rejects missing name or invalid country', async () => {
    await assertFails(
      completionRef('adhkarSabah', '2026-12-13', UID_B).set({
        country: 'EGY',
        at: { '.sv': 'timestamp' },
      }),
    );
    await assertFails(
      completionRef('adhkarSabah', '2026-12-13', UID_B).set({
        name: 'x'.repeat(41),
        country: 'EG',
        at: { '.sv': 'timestamp' },
      }),
    );
  });

  it('allows khatma completion keyed by khatmaId', async () => {
    const khatmaId = '1:2026-11-01:2026-12-10';
    await assertSucceeds(
      completionRef('khatma', khatmaId, UID_A).set({
        name: 'خالد',
        country: 'SA',
        at: { '.sv': 'timestamp' },
      }),
    );
  });
});