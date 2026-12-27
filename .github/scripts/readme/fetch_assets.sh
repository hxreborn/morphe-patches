#!/usr/bin/env bash
set -euo pipefail
for attempt in 1 2 3; do
    if output=$(timeout 90 git fetch --no-tags --depth=1 origin +refs/heads/assets:refs/remotes/origin/assets 2>&1); then
        exit 0
    else
        result=$?
    fi
    printf '%s\n' "$output" >&2
    if [[ $result != 124 && ! $output =~ [Tt]imed\ out|[Tt]imeout|[Rr]eset|[Cc]onnect|[Rr]esolve|502|503|504|429|[Ee]arly\ EOF|[Hh][Tt][Tt][Pp]/2 ]]; then
        exit "$result"
    fi
    (( attempt == 3 )) || sleep "$((attempt * 2))"
done
exit "$result"
