const { describe, it } = require('node:test');
const assert = require('node:assert/strict');
const {
  LEAGUES_ENABLED_KEY,
  parseLeaguesEnabledFromTemplate,
} = require('./leagues-remote-config');

describe('parseLeaguesEnabledFromTemplate', () => {
  it('returns false when the parameter is absent', () => {
    assert.equal(parseLeaguesEnabledFromTemplate({ parameters: {} }), false);
    assert.equal(parseLeaguesEnabledFromTemplate(null), false);
  });

  it('reads defaultValue when present', () => {
    assert.equal(
      parseLeaguesEnabledFromTemplate({
        parameters: {
          [LEAGUES_ENABLED_KEY]: { defaultValue: { value: 'true' } },
        },
      }),
      true,
    );
    assert.equal(
      parseLeaguesEnabledFromTemplate({
        parameters: {
          [LEAGUES_ENABLED_KEY]: { defaultValue: { value: 'false' } },
        },
      }),
      false,
    );
  });

  it('treats 1 as enabled', () => {
    assert.equal(
      parseLeaguesEnabledFromTemplate({
        parameters: {
          [LEAGUES_ENABLED_KEY]: { value: { value: '1' } },
        },
      }),
      true,
    );
  });
});