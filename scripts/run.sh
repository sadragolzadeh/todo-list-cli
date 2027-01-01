#!/bin/sh
# Compile and start the application.
set -eu
cd "$(dirname "$0")/.."
scripts/build.sh
exec java -cp out/main ir.ac.aut.todo.bootstrap.TodoApplication
