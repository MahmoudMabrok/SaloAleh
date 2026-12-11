const { describe, it } = require('node:test');
const assert = require('node:assert/strict');
const {
  parsePlayStoreVersionFromHtml,
  evaluatePlayStoreVersionGate,
  isStoreVersionAtLeast,
  playStoreListingFetchUrl,
} = require('./play-store-listing-version');

describe('parsePlayStoreVersionFromHtml', () => {
  it('reads the triple-bracket version embed', () => {
    const html = '<html>prefix [[["5.1.2"]]] suffix unrelated "4.2.3"</html>';
    assert.equal(parsePlayStoreVersionFromHtml(html), '5.1.2');
  });

  it('returns null when the page has no recognizable version', () => {
    assert.equal(parsePlayStoreVersionFromHtml('<html>no version here</html>'), null);
    assert.equal(parsePlayStoreVersionFromHtml(''), null);
  });
});

describe('evaluatePlayStoreVersionGate', () => {
  const matchingPage = 'body [[["5.1.2"]]] end';
  const olderPage = 'body [[["5.1.1"]]] end';

  it('passes when the store shows the expected version', () => {
    const gate = evaluatePlayStoreVersionGate('5.1.2', matchingPage);
    assert.equal(gate.ready, true);
    assert.equal(gate.storeVersion, '5.1.2');
  });

  it('waits when the store shows an older version', () => {
    const gate = evaluatePlayStoreVersionGate('5.1.2', olderPage);
    assert.equal(gate.ready, false);
    assert.equal(gate.reason, 'store_version_older_than_expected');
    assert.equal(gate.storeVersion, '5.1.1');
  });

  it('waits when the page cannot be parsed', () => {
    const gate = evaluatePlayStoreVersionGate('5.1.2', '<html>broken</html>');
    assert.equal(gate.ready, false);
    assert.equal(gate.reason, 'store_version_unparseable');
  });
});

describe('isStoreVersionAtLeast', () => {
  it('compares version components numerically', () => {
    assert.equal(isStoreVersionAtLeast('5.1.2', '5.1.2'), true);
    assert.equal(isStoreVersionAtLeast('5.1.3', '5.1.2'), true);
    assert.equal(isStoreVersionAtLeast('5.10.0', '5.9.0'), true);
    assert.equal(isStoreVersionAtLeast('5.1.1', '5.1.2'), false);
  });
});

describe('playStoreListingFetchUrl', () => {
  it('adds hl and gl query params when absent', () => {
    const url = playStoreListingFetchUrl(
      'https://play.google.com/store/apps/details?id=tools.mo3ta.salo',
    );
    const parsed = new URL(url);
    assert.equal(parsed.searchParams.get('hl'), 'en');
    assert.equal(parsed.searchParams.get('gl'), 'US');
  });
});