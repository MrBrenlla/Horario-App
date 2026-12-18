#!/bin/bash
# Esquema do código (clases, obxectos e funcións con número de liña), para ver a "API" sen ler os ficheiros enteiros.
# Uso: tools/outline.sh [carpeta-ou-ficheiro dentro de gal/horario/app]   (por defecto, todo o código principal)
ROOT="$(cd "$(dirname "$0")/.." && pwd)/app/src/main/java/gal/horario/app"
TARGET="$ROOT/${1:-}"
grep -rnE "^\s*((private|protected|internal|override|open|abstract|data) )*(fun|class|object) " --include=*.kt "$TARGET" \
  | sed -E "s#$ROOT/##" | cut -c1-150
