'use strict';

const { describe, it } = require('node:test');
const assert = require('node:assert/strict');
const {
  buildCreateTaskBody,
  listActiveDuplicateTasks,
  isActiveDuplicateTask,
  normalizeTaskList,
} = require('./cronhub-schedule-play-live');

describe('cronhub-schedule-play-live request building', () => {
  it('buildCreateTaskBody matches play-live interval contract', () => {
    const body = buildCreateTaskBody({
      repo: 'MahmoudMabrok/SaloAleh',
      workflowId: 12345678,
      workflowName: 'Release Notify (Play live)',
      versionName: '3.9.2',
    });
    assert.deepEqual(body, {
      name: 'play-live 3.9.2',
      repo: 'MahmoudMabrok/SaloAleh',
      workflow: 12345678,
      workflow_name: 'Release Notify (Play live)',
      kind: 'interval',
      schedule: '60',
      tz: 'Africa/Cairo',
      max_runs: 4,
      enabled: true,
      ref: 'main',
    });
  });

  it('normalizes task list shapes from GET /api/tasks', () => {
    assert.equal(normalizeTaskList([{ id: 1 }]).length, 1);
    assert.equal(normalizeTaskList({ tasks: [{ id: 2 }] }).length, 1);
    assert.deepEqual(normalizeTaskList(null), []);
  });
});

describe('cronhub-schedule-play-live dedupe', () => {
  const scope = { repo: 'MahmoudMabrok/SaloAleh', workflowId: 99 };

  it('flags only enabled, non-auto_stopped tasks for the same repo and workflow', () => {
    assert.equal(
      isActiveDuplicateTask(
        { repo: 'MahmoudMabrok/SaloAleh', workflow: 99, enabled: true },
        scope.repo,
        scope.workflowId,
      ),
      true,
    );
    assert.equal(
      isActiveDuplicateTask(
        { repo: 'MahmoudMabrok/SaloAleh', workflow: 99, enabled: false },
        scope.repo,
        scope.workflowId,
      ),
      false,
    );
    assert.equal(
      isActiveDuplicateTask(
        { repo: 'MahmoudMabrok/SaloAleh', workflow: 99, auto_stopped: true, enabled: true },
        scope.repo,
        scope.workflowId,
      ),
      false,
    );
    assert.equal(
      isActiveDuplicateTask({ repo: 'other/repo', workflow: 99, enabled: true }, scope.repo, scope.workflowId),
      false,
    );
    assert.equal(
      isActiveDuplicateTask({ repo: scope.repo, workflow: 100, enabled: true }, scope.repo, scope.workflowId),
      false,
    );
  });

  it('listActiveDuplicateTasks filters the task list', () => {
    const list = {
      tasks: [
        { id: 'a', repo: scope.repo, workflow: 99, enabled: true },
        { id: 'b', repo: scope.repo, workflow: 99, auto_stopped: true, enabled: true },
        { id: 'c', repo: scope.repo, workflow: 100, enabled: true },
        { id: 'd', repo: scope.repo, workflow: '99', enabled: true },
      ],
    };
    assert.deepEqual(
      listActiveDuplicateTasks(list, scope).map((t) => t.id),
      ['a', 'd'],
    );
  });
});