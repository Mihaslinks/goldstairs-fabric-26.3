#!/bin/sh
set -eu
VERSION=9.9.4
DIST_DIR="${GRADLE_USER_HOME:-$HOME/.gradle}/goldstairs-gradle"
GRADLE_HOME="$DIST_DIR/gradle-$VERSION"
if [ ! -x "$GRADLE_HOME/bin/gradle" ]; then
  mkdir -p "$DIST_DIR"
  ZIP="$DIST_DIR/gradle-$VERSION-bin.zip"
  if command -v curl >/dev/null 2>&1; then
    curl -fL "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip" -o "$ZIP"
  else
    wget -O "$ZIP" "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip"
  fi
  unzip -q -o "$ZIP" -d "$DIST_DIR"
  rm -f "$ZIP"
fi
exec "$GRADLE_HOME/bin/gradle" "$@"
