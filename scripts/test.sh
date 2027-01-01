#!/bin/sh
# Compile everything and run the tests, printing each result as it lands.
# Arguments go to JUnit, e.g.: scripts/test.sh --select-package ir.ac.aut.todo.model
set -eu
cd "$(dirname "$0")/.."
scripts/build.sh
rm -rf out/test
mkdir -p out/test
find src/test/java -name '*.java' > out/test-sources.txt
javac --release 17 -encoding UTF-8 -Xlint:all,-serial -cp out/main:tools/junit.jar -d out/test @out/test-sources.txt
[ $# -gt 0 ] || set -- --select-package ir.ac.aut.todo
exec java -Dfile.encoding=UTF-8 -jar tools/junit.jar execute \
  --class-path out/main:out/test --details=testfeed --disable-banner "$@"
