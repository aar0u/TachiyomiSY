#!/usr/bin/env bash
set -euo pipefail

if [[ $# -gt 1 || ( $# -eq 1 && $1 != --publish ) ]]; then
    printf 'Usage: bash release-ink-apk.sh [--publish]\n' >&2
    exit 2
fi

cd -- "$(dirname -- "${BASH_SOURCE[0]}")"
if ! git diff --quiet || ! git diff --cached --quiet; then
    printf 'Commit the tracked changes before tagging a release.\n' >&2
    exit 1
fi

head=$(git rev-parse HEAD)
refs=$(git ls-remote --sort=version:refname origin refs/heads/master 'refs/tags/eink-v*')
remote_head=$(awk '$2 == "refs/heads/master" { print $1 }' <<< "$refs")
if [[ $head != "$remote_head" ]]; then
    printf 'Push the release commit to origin/master before tagging it.\n' >&2
    exit 1
fi

existing=$(awk -v head="$head" '$1 == head && $2 ~ /^refs\/tags\/eink-v[0-9]+\.[0-9]+\.[0-9]+(\^\{\})?$/ {
    sub(/^refs\/tags\//, "", $2)
    sub(/\^\{\}$/, "", $2)
    print $2
    exit
}' <<< "$refs")
if [[ -n $existing ]]; then
    printf 'This commit already has release tag %s.\n' "$existing"
    exit 0
fi

latest=$(awk '$2 ~ /^refs\/tags\/eink-v[0-9]+\.[0-9]+\.[0-9]+$/ { tag = $2 } END { print tag }' <<< "$refs")
tag=eink-v0.1.0
if [[ $latest =~ ^refs/tags/eink-v([0-9]+)\.([0-9]+)\.([0-9]+)$ ]]; then
    tag="eink-v${BASH_REMATCH[1]}.${BASH_REMATCH[2]}.$((10#${BASH_REMATCH[3]} + 1))"
fi

if [[ $# -eq 0 ]]; then
    printf 'Would publish %s at %.12s. Use --publish to push the tag.\n' "$tag" "$head"
    exit 0
fi

if git show-ref --verify --quiet "refs/tags/$tag"; then
    if [[ $(git rev-parse "refs/tags/$tag^{commit}") != "$head" ]]; then
        printf 'Local tag %s points to a different commit.\n' "$tag" >&2
        exit 1
    fi
else
    git tag "$tag" "$head"
fi
git push origin "refs/tags/$tag"
