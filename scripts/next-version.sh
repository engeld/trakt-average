#!/usr/bin/env bash
# Prints the next release tag: the latest vX.Y.Z tag with the patch number incremented,
# or v0.1.0 if there is no such tag yet. Run it inside a git repository.
set -euo pipefail

latest=$(git tag --list 'v[0-9]*.[0-9]*.[0-9]*' --sort=-v:refname | head -n 1)
if [ -z "$latest" ]; then
  echo "v0.1.0"
else
  IFS=. read -r major minor patch <<< "${latest#v}"
  echo "v${major}.${minor}.$((patch + 1))"
fi
