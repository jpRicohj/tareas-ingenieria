#!/usr/bin/env bash
# Compila y ejecuta `solid` sin instalar Maven en el host.
# Usa el JDK 21 del wrapper (no requiere Java global).
#
# Uso:
#   ./run.sh                    # demo por defecto (SRP + OCP)
#   ./run.sh mx.fi.solid.l.Cliente
set -euo pipefail

here=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
main="${1:-mx.fi.solid.Solid}"
if [ $# -gt 0 ]; then shift; fi

cd "$here"
exec "$here/../tools/jdkw" 21 bash -c '
  set -euo pipefail
  ./mvnw -B -q -DskipTests package
  exec java -cp target/classes "$0" "$@"
' "$main" "$@"
