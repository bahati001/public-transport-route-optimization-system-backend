#!/usr/bin/env sh
set -eu
PROJECT_DIR="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
MAVEN_VERSION="3.9.11"
MAVEN_HOME="$PROJECT_DIR/.tools/apache-maven-$MAVEN_VERSION"
if [ ! -x "$MAVEN_HOME/bin/mvn" ]; then
  mkdir -p "$PROJECT_DIR/.tools"
  ZIP="$PROJECT_DIR/.tools/apache-maven-$MAVEN_VERSION-bin.zip"
  URL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$MAVEN_VERSION/apache-maven-$MAVEN_VERSION-bin.zip"
  if command -v curl >/dev/null 2>&1; then curl -fL "$URL" -o "$ZIP"
  elif command -v wget >/dev/null 2>&1; then wget "$URL" -O "$ZIP"
  else echo "Install curl or wget to download Maven." >&2; exit 1
  fi
  unzip -oq "$ZIP" -d "$PROJECT_DIR/.tools"
fi
exec "$MAVEN_HOME/bin/mvn" -f "$PROJECT_DIR/pom.xml" "$@"
