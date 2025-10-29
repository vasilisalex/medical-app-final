#!/usr/bin/env bash
set -euo pipefail

# Prints project structure in a concise way.
# - Uses `tree` if available, otherwise falls back to `find`+`sed`.

if command -v tree >/dev/null 2>&1; then
  tree -L 3 --dirsfirst \
    -I 'target|.git|.idea|.vscode|node_modules' \
    src/main/java src/main/resources src/test/java docs postman
else
  find src/main/java src/main/resources src/test/java docs postman -maxdepth 3 \
    -not -path '*/.git/*' -not -path '*/target/*' -print \
  | sed -E 's;[^/]+/;  ;g; s;^  ;|--;'
fi

