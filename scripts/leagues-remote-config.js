// Reads Firebase Remote Config template (same `leagues_enabled` flag as the app).
const LEAGUES_ENABLED_KEY = 'leagues_enabled';

function parseLeaguesEnabledFromTemplate(template) {
  if (!template || typeof template !== 'object') return false;
  const param = template.parameters?.[LEAGUES_ENABLED_KEY];
  if (!param) return false;
  const raw = param.defaultValue?.value ?? param.value?.value ?? '';
  if (typeof raw === 'boolean') return raw;
  const s = String(raw).trim().toLowerCase();
  return s === 'true' || s === '1';
}

async function fetchLeaguesEnabled(admin) {
  try {
    const template = await admin.remoteConfig().getTemplate();
    return parseLeaguesEnabledFromTemplate(template);
  } catch (err) {
    console.warn(`Leagues Remote Config unavailable (${err.message}); treating leagues_enabled as false.`);
    return false;
  }
}

module.exports = {
  LEAGUES_ENABLED_KEY,
  parseLeaguesEnabledFromTemplate,
  fetchLeaguesEnabled,
};