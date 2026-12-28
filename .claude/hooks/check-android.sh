#!/bin/sh
grep -q 'git commit' || exit 0
cd "$CLAUDE_PROJECT_DIR" || exit 2
[ -n "$(git status --porcelain android)" ] || exit 0

if ! output=$(./android/gradlew -p android check --continue --rerun-tasks 2>&1) ||
  printf '%s\n' "$output" | grep -qE '^w: |: Warning: '; then
  printf '%s\n' "$output" | grep -vE '^> Task |^$' >&2
  exit 2
fi
