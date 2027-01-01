#!/bin/sh
# Render every PlantUML source under docs/ to a PNG next to it.
set -eu
cd "$(dirname "$0")/.."
find docs -name '*.puml' -print0 |
  xargs -0 java -Djava.awt.headless=true -DPLANTUML_LIMIT_SIZE=16384 \
    -jar tools/plantuml.jar -nbthread auto -failfast2 -tpng
