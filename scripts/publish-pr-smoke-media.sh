#!/usr/bin/env bash
# Pushes logcat + smoke screenshots to branch pr-media under pr-<number>/.
set -euo pipefail

PR_NUMBER=${1:-${GITHUB_EVENT_PULL_REQUEST_NUMBER:-}}
if [ -z "$PR_NUMBER" ]; then
  echo "Usage: publish-pr-smoke-media.sh <pr-number>" >&2
  exit 1
fi

ROOT=${GITHUB_WORKSPACE:-$(git rev-parse --show-toplevel)}
DEST_DIR="pr-${PR_NUMBER}"
WT=$(mktemp -d)

git -C "$ROOT" fetch origin pr-media
git -C "$ROOT" worktree add -B pr-media "$WT" origin/pr-media
mkdir -p "$WT/$DEST_DIR"

[ -f "$ROOT/logcat-smoke.txt" ] && cp "$ROOT/logcat-smoke.txt" "$WT/$DEST_DIR/"
[ -f "$ROOT/previous-release-ref.txt" ] && cp "$ROOT/previous-release-ref.txt" "$WT/$DEST_DIR/"
if [ -d "$ROOT/smoke-screenshots-out" ]; then
  shopt -s nullglob
  for f in "$ROOT/smoke-screenshots-out"/*; do
    cp "$f" "$WT/$DEST_DIR/"
  done
fi

git -C "$WT" add "$DEST_DIR"
if git -C "$WT" diff --staged --quiet; then
  echo "No pr-media changes to publish"
else
  git -C "$WT" -c user.name="github-actions[bot]" -c user.email="41898282+github-actions[bot]@users.noreply.github.com" \
    commit -m "pr-${PR_NUMBER}: release smoke logcat and screenshots [skip ci]"
  git -C "$WT" push origin pr-media
  echo "Published media to pr-media/${DEST_DIR}/"
fi

git -C "$ROOT" worktree remove --force "$WT"