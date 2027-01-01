#!/bin/sh
# Play every scenario on two versions of the program and compare transcripts.
# Usage: scripts/compare-behavior.sh [before] [after]
# The defaults are the tag v1-initial and HEAD. Uncommitted changes are ignored.
set -eu
cd "$(dirname "$0")/.."
before=${1:-v1-initial}
after=${2:-HEAD}
work=out/compare
scenarios=src/test/resources/scenarios/input
runner=src/test/java/ir/ac/aut/todo/scenario/ScenarioRunner.java

rm -rf "$work"

play() { # name ref
  mkdir -p "$work/$1/source" "$work/$1/classes"
  git archive "$2" src/main/java | tar -x -C "$work/$1/source"
  find "$work/$1/source" -name '*.java' > "$work/$1/files.txt"
  javac --release 17 -encoding UTF-8 -d "$work/$1/classes" @"$work/$1/files.txt" "$runner"
  java -cp "$work/$1/classes" ir.ac.aut.todo.scenario.ScenarioRunner "$scenarios" "$work/$1/transcripts" > /dev/null
}

play before "$before" & before_pid=$!
play after "$after" & after_pid=$!
wait "$before_pid"
wait "$after_pid"

echo "before: $before ($(git rev-parse --short "$before^{commit}"))"
echo "after:  $after ($(git rev-parse --short "$after^{commit}"))"
failed=0
for input in "$scenarios"/*.txt; do
  name=$(basename "$input")
  lines=$(wc -l < "$work/before/transcripts/$name" | tr -d ' ')
  if diff -u "$work/before/transcripts/$name" "$work/after/transcripts/$name"; then
    echo "same       $name ($lines lines)"
  else
    echo "DIFFERENT  $name"
    failed=1
  fi
done
exit $failed
