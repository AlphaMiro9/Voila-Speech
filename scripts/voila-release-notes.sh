#!/usr/bin/env bash
# Prints what only Voilà Speech has new in the release being built. Its entries stay under "Unreleased" in
# CHANGELOG.md, because the version and its section come from Volla Speech together with the tag. Entries that the
# last final release already had are left out, so nothing is announced twice.
set -euo pipefail
cd "$(git rev-parse --show-toplevel)"

current=${1:?usage: voila-release-notes.sh <tag>}
# CI checks out a single commit; anywhere else the tags are there already
if [ "$(git rev-parse --is-shallow-repository)" = true ]; then
  git fetch -q --depth=1 origin 'refs/tags/v*:refs/tags/v*'
fi
last=$(git tag -l 'v*' | grep -v -e - | grep -vFx "$current" | sort -V | tail -n 1 || true)
old=$(mktemp)
trap 'rm -f "$old"' EXIT
if [ -n "$last" ]; then git show "$last:CHANGELOG.md" > "$old"; fi
awk '/^## \[/ { on = index($0, "[Unreleased]") > 0; next } /^\[[^]]*\]: / { on = 0 } on && NF' CHANGELOG.md |
  grep -vFxf "$old" || true
