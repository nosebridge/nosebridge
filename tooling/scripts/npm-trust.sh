#!/bin/sh
# Makes every @nosebridge/* package on npm trust the Release workflow
# (.github/workflows/release.yml in nosebridge/nosebridge), so it can publish with npm trusted
# publishing and no tokens. npm accepts this before a package's first publish, so a new package
# gets its line here and the script is run before its first release.
#
# npm allows one trusted publisher per package. Packages that already trust this repo are skipped.
# Packages that trust another repo (the old Docutiv-Inc/nosebridge) are listed with the steps to
# revoke that trust first; run the script again afterwards.
#
# Run it as an @nosebridge org owner logged in with `npm login`, from a terminal (npm asks for a
# 2FA check in the browser), or pass a one-time code: `sh tooling/scripts/npm-trust.sh --otp 123456`.
set -eu

REPO="nosebridge/nosebridge"

npm whoami >/dev/null 2>&1 || {
  echo "Not logged in to npm: run \`npm login\` first." >&2
  exit 1
}

pending=""

trust() {
  package="$1"
  shift
  existing="$(npm trust list "$package" 2>/dev/null || true)"
  if echo "$existing" | grep -q "repository: $REPO"; then
    echo "skip $package: already trusts $REPO"
    return
  fi
  if echo "$existing" | grep -q "repository:"; then
    echo "revoke first: $package trusts another publisher:"
    echo "$existing" | sed 's/^/    /'
    echo "    → npm trust revoke $package --id <id from above>"
    pending="$pending $package"
    return
  fi
  npm trust github "$package" --repo "$REPO" --file release.yml --allow-publish --yes "$@"
}

trust @nosebridge/core "$@"
trust @nosebridge/camera "$@"
trust @nosebridge/display "$@"
trust @nosebridge/mock-device "$@"
trust @nosebridge/inputs "$@"
trust @nosebridge/motion "$@"
trust @nosebridge/speech "$@"

if [ -n "$pending" ]; then
  echo "Revoke the old trust for:$pending, then run this script again." >&2
  exit 1
fi
