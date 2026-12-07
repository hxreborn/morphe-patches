#!/usr/bin/env bash
set -eo pipefail

unreleased=
fixed=
if [ "$STATE" = closed ]; then
  closer=$(gh api "repos/$REPO/issues/$ISSUE/timeline" --paginate \
    --jq '.[] | select(.event == "closed") | .actor.login' | tail -n 1)
  reviewed=$(gh api "repos/$REPO/issues/$ISSUE/comments" --paginate \
    --jq '.[] | select(.user.login == "github-actions[bot]" and (.body | startswith("<!-- issue-triage:closed"))) | .id')
  if [ "$closer" = "github-actions[bot]" ] && [ -n "$reviewed" ]; then exit 0; fi
  followed=$(gh api "repos/$REPO/issues/$ISSUE/comments" --paginate \
    --jq ".[] | select((.author_association | IN(\"OWNER\", \"MEMBER\", \"COLLABORATOR\")) and .created_at > \"$CLOSED_AT\") | .id")
  if [ -n "$followed" ]; then exit 0; fi
  closing=$(gh api "repos/$REPO/issues/$ISSUE/timeline" --paginate \
    --jq '.[] | select(.event == "closed") | (.commit_id // "-")')
  commit=$(printf '%s\n' "$closing" | tail -n 1)
  if [ -n "$commit" ] && [ "$commit" != - ] && git cat-file -e "$commit^{commit}" 2>/dev/null; then
    tags=$(git tag --contains "$commit" | { grep -v -- - || [ $? -eq 1 ]; })
    if [ -n "$tags" ]; then fixed=--fixed; else unreleased=--unreleased; fi
  fi
fi
status=0
python3 .github/scripts/issue_comment.py $unreleased $fixed "$GITHUB_EVENT_PATH" patches-list.json > "$RUNNER_TEMP/comment.md" || status=$?
[ "$status" -ne 3 ] || exit 0
[ "$status" -eq 0 ] || exit "$status"
marker=$(head -n 1 "$RUNNER_TEMP/comment.md")
replied=$(gh api "repos/$REPO/issues/$ISSUE/comments" --paginate \
  --jq ".[] | select(.user.login == \"github-actions[bot]\" and (.body | contains(\"$marker\"))) | .id")
[ -z "$replied" ] || exit 0
gh issue comment "$ISSUE" --repo "$REPO" --body-file "$RUNNER_TEMP/comment.md"
