#!/bin/sh
# ----------------------------------------------------------------------------
# Maven Wrapper (modo "only-script") para LatinBurger.
#
# Lee distributionUrl de .mvn/wrapper/maven-wrapper.properties, descarga esa
# distribución de Maven la primera vez en ~/.m2/wrapper/dists y la reutiliza
# en las siguientes ejecuciones. No requiere tener Maven instalado.
#
# Variables opcionales:
#   MVNW_VERBOSE=true   muestra información de depuración
#   MVNW_USERNAME / MVNW_PASSWORD   credenciales para un repositorio privado
#   MAVEN_USER_HOME     carpeta base (por defecto ~/.m2)
# ----------------------------------------------------------------------------
set -euf

[ "${MVNW_VERBOSE-}" != true ] || set -x

die() { printf '%s\n' "$*" >&2; exit 1; }

# Directorio del proyecto (donde está este script)
BASEDIR=$(cd "$(dirname "$0")" && pwd -P)
PROPS="$BASEDIR/.mvn/wrapper/maven-wrapper.properties"
[ -f "$PROPS" ] || die "No se encontró $PROPS"

distributionUrl=$(sed -n 's/^[[:space:]]*distributionUrl[[:space:]]*=[[:space:]]*//p' "$PROPS" | tr -d '\r')
[ -n "$distributionUrl" ] || die "distributionUrl no está definido en $PROPS"

distributionName=$(basename "$distributionUrl")          # apache-maven-3.9.11-bin.zip
distributionDir=${distributionName%-bin.zip}               # apache-maven-3.9.11
distributionDir=${distributionDir%-bin.tar.gz}

hashUrl() {
  if command -v sha256sum >/dev/null 2>&1; then printf '%s' "$1" | sha256sum | cut -c1-16
  elif command -v shasum >/dev/null 2>&1; then printf '%s' "$1" | shasum -a 256 | cut -c1-16
  else printf '%s' "$1" | cksum | cut -d' ' -f1
  fi
}

MAVEN_USER_HOME=${MAVEN_USER_HOME:-"$HOME/.m2"}
MAVEN_HOME="$MAVEN_USER_HOME/wrapper/dists/$distributionDir/$(hashUrl "$distributionUrl")"

if [ ! -x "$MAVEN_HOME/$distributionDir/bin/mvn" ]; then
  echo "Descargando $distributionUrl" >&2
  TMP=$(mktemp -d)
  trap 'rm -rf "$TMP"' EXIT
  if command -v curl >/dev/null 2>&1; then
    if [ -n "${MVNW_USERNAME-}" ]; then
      curl -fL --retry 3 -u "$MVNW_USERNAME:${MVNW_PASSWORD-}" -o "$TMP/$distributionName" "$distributionUrl"
    else
      curl -fL --retry 3 -o "$TMP/$distributionName" "$distributionUrl"
    fi
  elif command -v wget >/dev/null 2>&1; then
    if [ -n "${MVNW_USERNAME-}" ]; then
      wget -q --user="$MVNW_USERNAME" --password="${MVNW_PASSWORD-}" -O "$TMP/$distributionName" "$distributionUrl"
    else
      wget -q -O "$TMP/$distributionName" "$distributionUrl"
    fi
  else
    die "Se necesita curl o wget para descargar Maven."
  fi

  mkdir -p "$TMP/extract"
  case "$distributionName" in
    *.zip)
      if command -v unzip >/dev/null 2>&1; then
        unzip -q "$TMP/$distributionName" -d "$TMP/extract"
      else
        command -v jar >/dev/null 2>&1 || die "Se necesita unzip (o jar del JDK) para descomprimir Maven."
        (cd "$TMP/extract" && jar xf "$TMP/$distributionName")
      fi ;;
    *) tar xzf "$TMP/$distributionName" -C "$TMP/extract" ;;
  esac
  chmod +x "$TMP/extract/$distributionDir/bin/mvn" 2>/dev/null || true
  mkdir -p "$(dirname "$MAVEN_HOME")"
  rm -rf "$MAVEN_HOME"
  mv "$TMP/extract" "$MAVEN_HOME"
fi

export MAVEN_PROJECTBASEDIR="$BASEDIR"
exec "$MAVEN_HOME/$distributionDir/bin/mvn" "$@"
