#!/usr/bin/env bash
# Prints the git ref (semver tag) for the release immediately before versionName in app/build.gradle.kts.
set -euo pipefail

VERSION_REF=${VERSION_REF:-HEAD}
CURRENT_VERSION=$(
  git show "${VERSION_REF}:app/build.gradle.kts" 2>/dev/null \
    | sed -n 's/^[[:space:]]*versionName = "\([^"]*\)".*/\1/p' \
    | head -n1
)
if [ -z "$CURRENT_VERSION" ] && [ -f app/build.gradle.kts ]; then
  CURRENT_VERSION=$(sed -n 's/^[[:space:]]*versionName = "\([^"]*\)".*/\1/p' app/build.gradle.kts | head -n1)
fi
if [ -z "$CURRENT_VERSION" ]; then
  echo "::error::Could not read versionName from app/build.gradle.kts" >&2
  exit 1
fi
if [[ ! "$CURRENT_VERSION" =~ ^[0-9]+(\.[0-9]+)+$ ]]; then
  echo "::error::versionName \"$CURRENT_VERSION\" is not semver (expected digits and dots only)" >&2
  exit 1
fi

is_semver_tag() {
  [[ "$1" =~ ^v[0-9]+(\.[0-9]+)+$ ]]
}

version_lt() {
  local a=$1 b=$2
  [ "$a" != "$b" ] && [ "$(printf '%s\n%s\n' "$a" "$b" | sort -V | head -n1)" = "$a" ]
}

PREV_TAG=""
while IFS= read -r tag; do
  is_semver_tag "$tag" || continue
  ver="${tag#v}"
  if version_lt "$ver" "$CURRENT_VERSION"; then
    PREV_TAG="$tag"
    break
  fi
done < <(git tag -l | sort -rV)

if [ -z "$PREV_TAG" ]; then
  echo "::error::No semver tag older than $CURRENT_VERSION (need vNUM.NUM... tags, not vyut-style)" >&2
  echo "Sample tags: $(git tag -l | tail -5 | tr '\n' ' ')" >&2
  exit 1
fi

PREV_SHA=$(git rev-parse "$PREV_TAG^{commit}")
PREV_VERSION="${PREV_TAG#v}"

echo "current_version=$CURRENT_VERSION"
echo "previous_release_ref=$PREV_TAG"
echo "previous_release_version=$PREV_VERSION"
echo "previous_release_sha=$PREV_SHA"

if [ -n "${GITHUB_OUTPUT:-}" ]; then
  {
    echo "current_version=$CURRENT_VERSION"
    echo "tag=$PREV_TAG"
    echo "previous_version=$PREV_VERSION"
    echo "previous_sha=$PREV_SHA"
  } >>"$GITHUB_OUTPUT"
fi