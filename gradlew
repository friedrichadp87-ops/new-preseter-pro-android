#!/usr/bin/env bash
set -euo pipefail
GRADLE_VERSION=8.7
GRADLE_BASE="${GRADLE_USER_HOME:-$HOME/.gradle}/webpresenter-wrapper"
GRADLE_HOME_LOCAL="$GRADLE_BASE/gradle-$GRADLE_VERSION"
if [[ ! -x "$GRADLE_HOME_LOCAL/bin/gradle" ]]; then
  mkdir -p "$GRADLE_BASE"
  ZIP="${TMPDIR:-/tmp}/gradle-$GRADLE_VERSION-bin.zip"
  curl -fL "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip" -o "$ZIP"
  unzip -oq "$ZIP" -d "$GRADLE_BASE"
fi
exec "$GRADLE_HOME_LOCAL/bin/gradle" "$@"
