#!/usr/bin/env bash
# Compila y ejecuta `patrones` sin instalar Java ni Maven en el host.
# El JDK 26 y el Maven Wrapper se obtienen automáticamente.
#
# Uso:
#   ./run.sh                                  # demo por defecto (Singleton)
#   ./run.sh mx.fi.patrones.estructural.fly.Main
set -euo pipefail

here=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
main="${1:-mx.fi.patrones.Patrones}"
if [ $# -gt 0 ]; then shift; fi

cd "$here"

# Silencia los avisos de Maven por el acceso nativo/reflexivo en Java 26.
export MAVEN_OPTS="${MAVEN_OPTS:-} --enable-native-access=ALL-UNNAMED --enable-final-field-mutation=ALL-UNNAMED --sun-misc-unsafe-memory-access=allow"

exec "$here/../tools/jdkw" 26 bash -c '
  set -euo pipefail
  ./mvnw -B -q -DskipTests package
  exec java -cp target/classes "$0" "$@"
' "$main" "$@"
