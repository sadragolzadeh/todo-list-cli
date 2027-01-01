#!/bin/sh
# Compile the application into out/main.
set -eu
cd "$(dirname "$0")/.."
rm -rf out/main
mkdir -p out/main
find src/main/java -name '*.java' > out/main-sources.txt
javac --release 17 -encoding UTF-8 -Xlint:all,-serial -d out/main @out/main-sources.txt
