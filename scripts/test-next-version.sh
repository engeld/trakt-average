#!/usr/bin/env bash
# Tests next-version.sh against throwaway git repositories.
set -euo pipefail

script="$(cd "$(dirname "$0")" && pwd)/next-version.sh"
failures=0

check() { # description expected tags...
  local description=$1 expected=$2
  shift 2
  local dir
  dir=$(mktemp -d)
  (
    cd "$dir"
    git init -q
    git -c user.name=t -c user.email=t@t commit -q --allow-empty -m init
    for tag in "$@"; do git tag "$tag"; done
    "$script"
  ) > "$dir/result"
  local actual
  actual=$(cat "$dir/result")
  rm -rf "$dir"
  if [ "$actual" != "$expected" ]; then
    echo "FAIL: $description: expected $expected, got $actual"
    failures=$((failures + 1))
  else
    echo "ok: $description"
  fi
}

check "no tags starts at v0.1.0" v0.1.0
check "increments the patch number" v0.0.4 v0.0.1 v0.0.2 v0.0.3
check "sorts versions numerically, not alphabetically" v0.0.11 v0.0.9 v0.0.10
check "ignores tags that are not releases" v1.2.4 v1.2.3 latest v2 nightly

exit $((failures > 0))
