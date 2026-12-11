// Parse the public Google Play store listing HTML to read the versionName
// shown to users. Used to gate release FCM until the build is actually public
// (production track API alone can report live while review is still in flight).

const DEFAULT_FETCH_TIMEOUT_MS = 30_000;

/**
 * @param {string} playUrl
 * @param {string} [packageId]
 * @returns {string}
 */
function playStoreListingFetchUrl(playUrl, packageId = 'tools.mo3ta.salo') {
  const raw = (playUrl || `https://play.google.com/store/apps/details?id=${packageId}`).trim();
  const url = new URL(raw);
  if (!url.searchParams.has('hl')) {
    url.searchParams.set('hl', 'en');
  }
  if (!url.searchParams.has('gl')) {
    url.searchParams.set('gl', 'US');
  }
  return url.toString();
}

/**
 * @param {string} version
 * @returns {number[]}
 */
function parseVersionComponents(version) {
  if (typeof version !== 'string') return [];
  const trimmed = version.trim();
  if (!trimmed) return [];
  return trimmed.split('.').map((part) => {
    const digits = part.match(/^\d+/);
    return digits ? Number(digits[0]) : 0;
  });
}

/**
 * True when `storeVersion` is the same as or newer than `expectedVersion`
 * (numeric component-wise, matching app isNewerVersion semantics).
 *
 * @param {string} storeVersion
 * @param {string} expectedVersion
 */
function isStoreVersionAtLeast(storeVersion, expectedVersion) {
  const store = parseVersionComponents(storeVersion);
  const expected = parseVersionComponents(expectedVersion);
  if (!store.length || !expected.length) return false;
  const size = Math.max(store.length, expected.length);
  for (let i = 0; i < size; i += 1) {
    const a = store[i] ?? 0;
    const b = expected[i] ?? 0;
    if (a > b) return true;
    if (a < b) return false;
  }
  return true;
}

/**
 * @param {string} html
 * @returns {string|null}
 */
function parsePlayStoreVersionFromHtml(html) {
  if (typeof html !== 'string' || !html.length) return null;

  // Primary: Play embeds the listing version as [[["5.1.2"]]] (bracket count varies).
  const tripleBracket = html.match(/\[\[\["(\d+(?:\.\d+)+)"\]\]+/);
  if (tripleBracket) return tripleBracket[1];

  // Fallback: quoted semver immediately after a "Version" label in the page JSON.
  const labeled = html.match(/Version[\s\S]{0,120}?"(\d+(?:\.\d+)+)"/i);
  if (labeled) return labeled[1];

  // Fallback: softwareVersion key in embedded data (historical layouts).
  const software = html.match(/"softwareVersion"\s*[,:\[]+\s*"(\d+(?:\.\d+)+)"/i);
  if (software) return software[1];

  return null;
}

/**
 * @param {string} expectedVersionName
 * @param {string} html
 * @returns {{ ready: boolean, reason: string, storeVersion: string|null }}
 */
function evaluatePlayStoreVersionGate(expectedVersionName, html) {
  const expected = (expectedVersionName || '').trim();
  if (!expected) {
    return { ready: false, reason: 'missing_expected_version_name', storeVersion: null };
  }

  const storeVersion = parsePlayStoreVersionFromHtml(html);
  if (!storeVersion) {
    return { ready: false, reason: 'store_version_unparseable', storeVersion: null };
  }

  if (!isStoreVersionAtLeast(storeVersion, expected)) {
    return {
      ready: false,
      reason: 'store_version_older_than_expected',
      storeVersion,
    };
  }

  return { ready: true, reason: 'store_version_visible', storeVersion };
}

/**
 * @param {{ playUrl?: string, packageId?: string, fetchImpl?: typeof fetch, timeoutMs?: number }} opts
 * @returns {Promise<{ ok: true, html: string } | { ok: false, reason: string, error?: string }>}
 */
async function fetchPlayStoreListingHtml(opts = {}) {
  const fetchImpl = opts.fetchImpl || globalThis.fetch;
  if (typeof fetchImpl !== 'function') {
    return { ok: false, reason: 'fetch_unavailable' };
  }

  const url = playStoreListingFetchUrl(opts.playUrl, opts.packageId);
  const timeoutMs = opts.timeoutMs ?? DEFAULT_FETCH_TIMEOUT_MS;
  const controller = typeof AbortController !== 'undefined' ? new AbortController() : null;
  const timer = controller
    ? setTimeout(() => controller.abort(), timeoutMs)
    : null;

  try {
    const response = await fetchImpl(url, {
      method: 'GET',
      headers: {
        Accept: 'text/html,application/xhtml+xml',
        'User-Agent':
          'Mozilla/5.0 (compatible; SaloAleh-release-notify/1.0; +https://github.com/MahmoudMabrok/SaloAleh)',
      },
      signal: controller?.signal,
    });
    if (!response.ok) {
      return {
        ok: false,
        reason: 'store_fetch_http_error',
        error: `HTTP ${response.status}`,
      };
    }
    const html = await response.text();
    if (!html || !html.length) {
      return { ok: false, reason: 'store_fetch_empty_body' };
    }
    return { ok: true, html };
  } catch (error) {
    const message = error && error.message ? error.message : String(error);
    const reason = message.includes('abort') ? 'store_fetch_timeout' : 'store_fetch_failed';
    return { ok: false, reason, error: message };
  } finally {
    if (timer) clearTimeout(timer);
  }
}

module.exports = {
  DEFAULT_FETCH_TIMEOUT_MS,
  playStoreListingFetchUrl,
  parseVersionComponents,
  isStoreVersionAtLeast,
  parsePlayStoreVersionFromHtml,
  evaluatePlayStoreVersionGate,
  fetchPlayStoreListingHtml,
};