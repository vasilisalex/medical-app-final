#!/usr/bin/env bash
set -euo pipefail

# Renders PlantUML diagrams in docs/diagrams/*.puml to PNG and SVG.
# Prefers Docker image plantuml/plantuml if available, otherwise uses local plantuml.jar if provided.

ROOT_DIR=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)
PUML_DIR="$ROOT_DIR/docs/diagrams"
OUT_PNG_DIR="$PUML_DIR/png"
OUT_SVG_DIR="$PUML_DIR/svg"

mkdir -p "$OUT_PNG_DIR" "$OUT_SVG_DIR"

render_with_docker() {
  echo "Rendering with Docker (plantuml/plantuml)"
  docker run --rm -v "$PUML_DIR":/ws plantuml/plantuml -tpng -o png *.puml
  docker run --rm -v "$PUML_DIR":/ws plantuml/plantuml -tsvg -o svg *.puml
}

render_with_jar() {
  local JAR=${PLANTUML_JAR:-plantuml.jar}
  if [[ ! -f "$JAR" ]]; then
    echo "plantuml.jar not found. Set PLANTUML_JAR or place plantuml.jar in current dir." >&2
    exit 1
  fi
  echo "Rendering with local JAR: $JAR"
  (cd "$PUML_DIR" && java -jar "$JAR" -tpng -o png *.puml)
  (cd "$PUML_DIR" && java -jar "$JAR" -tsvg -o svg *.puml)
}

if command -v docker >/dev/null 2>&1; then
  render_with_docker
else
  render_with_jar
fi

echo "Done. Outputs: $OUT_PNG_DIR and $OUT_SVG_DIR"

