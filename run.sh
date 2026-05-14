#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT"

java_major_from_home() {
  local home="$1"
  [ -z "$home" ] || [ ! -x "$home/bin/java" ] && echo 0 && return
  "$home/bin/java" -version 2>&1 | sed -n 's/.* version "\([0-9]*\).*/\1/p' | head -1
}

pick_java_home() {
  local j maj
  if [ -n "${JAVA_HOME:-}" ]; then
    maj="$(java_major_from_home "$JAVA_HOME")"
    if [ "${maj:-0}" -ge 17 ] 2>/dev/null; then
      echo "$JAVA_HOME"
      return
    fi
  fi
  for j in /usr/lib/jvm/java-17-openjdk-amd64 /usr/lib/jvm/java-21-openjdk-amd64 \
           /usr/lib/jvm/java-17-openjdk /usr/lib/jvm/java-21-openjdk; do
    maj="$(java_major_from_home "$j")"
    if [ "${maj:-0}" -ge 17 ] 2>/dev/null; then
      echo "$j"
      return
    fi
  done
  return 1
}

JH="$(pick_java_home || true)"
if [ -z "${JH:-}" ]; then
  echo "Erreur : Java 17+ est requis pour Spring Boot 3. Installez openjdk-17 ou définissez JAVA_HOME." >&2
  exit 1
fi
export JAVA_HOME="$JH"
export PATH="$JAVA_HOME/bin:$PATH"

echo "Utilisation de JAVA_HOME=$JAVA_HOME ($(java -version 2>&1 | head -1))"

PORT="${APP_PORT:-8080}"
echo "Backend prévu sur le port ${PORT} (override : APP_PORT=9080 ./run.sh)."

# Évite une longue stack trace Tomcat si le port est déjà pris (autre Spring, nginx, etc.)
tcp_port_in_use() {
  local p="$1"
  if command -v ss >/dev/null 2>&1; then
    ss -tln 2>/dev/null | grep -qE ":${p}\s" && return 0
  fi
  if command -v lsof >/dev/null 2>&1; then
    lsof -iTCP:"$p" -sTCP:LISTEN >/dev/null 2>&1 && return 0
  fi
  return 1
}

if tcp_port_in_use "$PORT"; then
  echo "" >&2
  echo "Erreur : le port ${PORT} est déjà utilisé (BindException)." >&2
  echo "  • Arrête l’autre processus (autre terminal ./run.sh, Tomcat, ou nginx sur ce port)." >&2
  echo "  • Ou démarre Spring sur un autre port, puis aligne le proxy Angular :" >&2
  echo "      APP_PORT=9080 ./run.sh" >&2
  echo "      cd ../gestion-retours-frontend && BACKEND_URL=http://localhost:9080 npm start" >&2
  echo "" >&2
  echo "Qui écoute sur ${PORT} :" >&2
  if command -v ss >/dev/null 2>&1; then
    ss -tlnp 2>/dev/null | grep -E ":${PORT}\s" || ss -tlnp 2>/dev/null | head -20
  elif command -v lsof >/dev/null 2>&1; then
    lsof -iTCP:"$PORT" -sTCP:LISTEN 2>/dev/null || true
  fi
  exit 1
fi

exec mvn spring-boot:run "$@"
