'use strict';

const { spawnSync } = require('node:child_process');

const CRONHUB_BASE = 'https://cronhub.mo3ta.top';
const DEFAULT_WORKFLOW_FILE = 'release-notify-play-live.yml';
const REQUEST_TIMEOUT_MS = 30_000;
const MAX_HTTP_RETRIES = 2;

function parseArgs(argv) {
  return { dryRun: argv.includes('--dry-run') };
}

function ghWarning(message) {
  console.log(`::warning::${String(message).replace(/\r?\n/g, '%0A')}`);
}

function sleep(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}

/**
 * @param {{ repo: string, workflowId: number, workflowName: string, versionName: string }} params
 */
function buildCreateTaskBody({ repo, workflowId, workflowName, versionName }) {
  const trimmedName = String(versionName || '').trim() || 'unknown';
  return {
    name: `play-live ${trimmedName}`,
    repo,
    workflow: workflowId,
    workflow_name: workflowName,
    kind: 'interval',
    schedule: '60',
    tz: 'Africa/Cairo',
    max_runs: 4,
    enabled: true,
    ref: 'main',
  };
}

/**
 * Active cronhub tasks that would duplicate an hourly play-live schedule.
 *
 * @param {unknown} listResponse
 * @param {{ repo: string, workflowId: number }} scope
 */
function listActiveDuplicateTasks(listResponse, { repo, workflowId }) {
  const tasks = normalizeTaskList(listResponse);
  const workflowNum = Number(workflowId);
  return tasks.filter((task) => isActiveDuplicateTask(task, repo, workflowNum));
}

function normalizeTaskList(listResponse) {
  if (Array.isArray(listResponse)) return listResponse;
  if (listResponse && typeof listResponse === 'object' && Array.isArray(listResponse.tasks)) {
    return listResponse.tasks;
  }
  return [];
}

function isActiveDuplicateTask(task, repo, workflowNum) {
  if (!task || typeof task !== 'object') return false;
  const taskRepo = task.repo;
  const taskWorkflow = Number(task.workflow);
  if (taskRepo !== repo || taskWorkflow !== workflowNum) return false;
  if (task.auto_stopped === true) return false;
  return task.enabled !== false;
}

function resolveGithubWorkflow({ repository, workflowFile, githubToken }) {
  const token = githubToken || process.env.GITHUB_TOKEN || process.env.GH_TOKEN;
  if (!token) {
    throw new Error('GITHUB_TOKEN (or GH_TOKEN) is required to resolve the workflow id');
  }
  const file = workflowFile || DEFAULT_WORKFLOW_FILE;
  const result = spawnSync(
    'gh',
    [
      'api',
      `repos/${repository}/actions/workflows/${file}`,
      '--jq',
      '{id: .id, name: .name}',
    ],
    {
      env: { ...process.env, GH_TOKEN: token, GITHUB_TOKEN: token },
      encoding: 'utf8',
      maxBuffer: 10 * 1024 * 1024,
    },
  );
  if (result.status !== 0) {
    throw new Error(
      `gh api workflow lookup failed (${file}): ${result.stderr || result.stdout || 'unknown error'}`,
    );
  }
  const parsed = JSON.parse(String(result.stdout).trim());
  const id = Number(parsed.id);
  if (!Number.isFinite(id) || id <= 0) {
    throw new Error(`Invalid workflow id from GitHub API for ${file}`);
  }
  const name = String(parsed.name || '').trim();
  if (!name) {
    throw new Error(`Missing workflow name from GitHub API for ${file}`);
  }
  return { id, name, file };
}

async function cronhubRequest(method, apiPath, { apiKey, body, dryRun, label }) {
  if (dryRun) {
    console.log(`[dry-run] ${method} ${apiPath}${body ? ` body=${JSON.stringify(body)}` : ''}`);
    if (method === 'GET' && apiPath === '/api/tasks') return [];
    if (method === 'POST' && apiPath === '/api/tasks') {
      return { id: 'dry-run-task-id', next_fire_local: '(dry-run)' };
    }
    if (method === 'DELETE') return null;
    return null;
  }

  const url = `${CRONHUB_BASE}${apiPath}`;
  let lastError;
  for (let attempt = 0; attempt <= MAX_HTTP_RETRIES; attempt++) {
    try {
      const res = await fetch(url, {
        method,
        headers: {
          Authorization: `Bearer ${apiKey}`,
          'content-type': 'application/json',
        },
        body: body !== undefined ? JSON.stringify(body) : undefined,
        signal: AbortSignal.timeout(REQUEST_TIMEOUT_MS),
      });
      const text = await res.text();
      if (!res.ok) {
        throw new Error(`${label || method} HTTP ${res.status}: ${text || res.statusText}`);
      }
      if (!text) return null;
      return JSON.parse(text);
    } catch (err) {
      lastError = err;
      if (attempt < MAX_HTTP_RETRIES) {
        const backoffMs = 2000 * (attempt + 1);
        console.warn(`${label || method} failed (attempt ${attempt + 1}/${MAX_HTTP_RETRIES + 1}): ${err.message}; retrying in ${backoffMs}ms`);
        await sleep(backoffMs);
      }
    }
  }
  throw lastError;
}

async function schedulePlayLiveChecks(options) {
  const {
    repository,
    versionName,
    workflowFile = DEFAULT_WORKFLOW_FILE,
    githubToken,
    cronHubKey,
    dryRun = false,
  } = options;

  if (!repository) throw new Error('repository is required');
  if (!versionName && !dryRun) throw new Error('RELEASE_VERSION_NAME is required');
  if (!cronHubKey && !dryRun) throw new Error('CRON_HUB_KEY is required');

  let workflow;
  if (dryRun && !githubToken) {
    workflow = {
      id: 12345678,
      name: 'Release Notify (Play live)',
      file: workflowFile,
    };
    console.log('[dry-run] skipping GitHub workflow lookup (no GITHUB_TOKEN)');
  } else {
    workflow = resolveGithubWorkflow({
      repository,
      workflowFile,
      githubToken,
    });
  }
  console.log(
    `Resolved play-live workflow ${workflow.file}: id=${workflow.id} name=${JSON.stringify(workflow.name)}`,
  );

  const scope = { repo: repository, workflowId: workflow.id };
  const existing = listActiveDuplicateTasks(
    await cronhubRequest('GET', '/api/tasks', {
      apiKey: cronHubKey,
      dryRun,
      label: 'GET /api/tasks',
    }),
    scope,
  );

  for (const task of existing) {
    const taskId = task.id;
    if (taskId === undefined || taskId === null) continue;
    console.log(`Removing duplicate active cronhub task ${taskId} (repo=${repository}, workflow=${workflow.id})`);
    await cronhubRequest('DELETE', `/api/tasks/${encodeURIComponent(String(taskId))}`, {
      apiKey: cronHubKey,
      dryRun,
      label: `DELETE /api/tasks/${taskId}`,
    });
  }

  const createBody = buildCreateTaskBody({
    repo: repository,
    workflowId: workflow.id,
    workflowName: workflow.name,
    versionName: versionName || 'dry-run',
  });

  const created = await cronhubRequest('POST', '/api/tasks', {
    apiKey: cronHubKey,
    body: createBody,
    dryRun,
    label: 'POST /api/tasks',
  });

  const taskId = created && typeof created === 'object' ? created.id : undefined;
  const nextFireLocal =
    created && typeof created === 'object' ? created.next_fire_local : undefined;
  console.log(`cronhub task created: id=${taskId ?? '(missing)'} next_fire_local=${nextFireLocal ?? '(missing)'}`);
  return { workflow, created, removedIds: existing.map((t) => t.id).filter((id) => id != null) };
}

async function main() {
  const { dryRun } = parseArgs(process.argv.slice(2));
  const repository = process.env.GITHUB_REPOSITORY;
  const versionName = process.env.RELEASE_VERSION_NAME;
  const workflowFile = process.env.PLAY_LIVE_WORKFLOW_FILE || DEFAULT_WORKFLOW_FILE;
  const cronHubKey = process.env.CRON_HUB_KEY;
  const githubToken = process.env.GITHUB_TOKEN || process.env.GH_TOKEN;

  try {
    await schedulePlayLiveChecks({
      repository,
      versionName,
      workflowFile,
      githubToken,
      cronHubKey,
      dryRun,
    });
    process.exit(0);
  } catch (err) {
    ghWarning(`cronhub play-live schedule failed: ${err.message}`);
    console.error(err.message);
    process.exit(1);
  }
}

if (require.main === module) {
  main();
}

module.exports = {
  buildCreateTaskBody,
  listActiveDuplicateTasks,
  normalizeTaskList,
  isActiveDuplicateTask,
  schedulePlayLiveChecks,
  resolveGithubWorkflow,
  CRONHUB_BASE,
  DEFAULT_WORKFLOW_FILE,
};