#!/bin/sh
# Download JUnit (tests) and PlantUML (diagrams) into tools/ and verify them.
set -eu
cd "$(dirname "$0")/.."
mkdir -p tools

fetch() { # name url sha256
  [ -f "tools/$1" ] || curl -fsSL -o "tools/$1" "$2"
  actual=$( (shasum -a 256 "tools/$1" 2>/dev/null || sha256sum "tools/$1") | cut -d' ' -f1)
  if [ "$actual" != "$3" ]; then
    echo "Checksum mismatch for tools/$1" >&2
    exit 1
  fi
  echo "tools/$1 is ready"
}

fetch junit.jar \
  https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar \
  b016ef6b1c3454d6d7c2c88ce081dabf289699686af6622d6e4e2e1b54b4a2fc
fetch plantuml.jar \
  https://github.com/plantuml/plantuml/releases/download/v1.2026.10/plantuml-1.2026.10.jar \
  e9bc9e6b2eb715e8c0c929f3dcb5fc1923be13f37599b09c293c66d354e88686
