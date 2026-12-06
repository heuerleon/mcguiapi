#!/usr/bin/env bash
# Usage: scripts/release.sh <version>   e.g. scripts/release.sh 2.0.0
# Bumps build.gradle and README.md, builds, commits, tags vX.Y.Z, pushes and
# creates a GitHub release. JitPack builds the tag on first request.
set -euo pipefail

cd "$(dirname "$0")/.."

VERSION="${1:-}"
VERSION="${VERSION#v}"
if [[ ! "$VERSION" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
  echo "Usage: $0 <major.minor.patch>" >&2
  exit 1
fi
TAG="v$VERSION"

[[ "$(git rev-parse --abbrev-ref HEAD)" == "main" ]] || { echo "Must be on main." >&2; exit 1; }
[[ -z "$(git status --porcelain)" ]] || { echo "Working tree is not clean." >&2; exit 1; }
git fetch --tags origin
git rev-parse -q --verify "refs/tags/$TAG" >/dev/null && { echo "Tag $TAG already exists." >&2; exit 1; }
[[ "$(git rev-parse HEAD)" == "$(git rev-parse origin/main)" ]] || { echo "main is not in sync with origin/main." >&2; exit 1; }

OLD=$(sed -n "s/^version = '\(.*\)'/\1/p" build.gradle)
echo "Releasing $OLD -> $VERSION"

sed -i "s/^version = '.*'/version = '$VERSION'/" build.gradle
sed -i "s#<version>v[0-9.]*</version>#<version>$TAG</version>#; s#mcguiapi:v[0-9.]*'#mcguiapi:$TAG'#" README.md

./gradlew build

git commit -am "release $TAG"
git tag -a "$TAG" -m "$TAG"
git push origin main "$TAG"

if command -v gh >/dev/null; then
  gh release create "$TAG" --title "$TAG" --generate-notes
fi

echo "Done. Trigger JitPack: https://jitpack.io/#heuerleon/mcguiapi/$TAG"
