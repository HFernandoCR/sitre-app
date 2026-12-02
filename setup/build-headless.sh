#!/usr/bin/env bash
# Compila SitreApp.ear con Ant sin abrir NetBeans (Linux o macOS).
# Opcionalmente lo despliega en Payara o ejecuta las pruebas JUnit.
#
# Uso: setup/build-headless.sh [--deploy | --test]
#   (sin opcion)  clean dist: genera dist/SitreApp.ear.
#   --deploy      ademas despliega el EAR con asadmin.
#   --test        solo ejecuta las pruebas de SitreApp-ejb (sin clean dist ni deploy).
#                 El reporte queda en SitreApp-ejb/build/test/results.
#
# Variables de entorno:
#   PAYARA_HOME   Carpeta de Payara 5 (obligatoria).
#   JAVA_HOME     JDK 11 con que se compila. Por defecto /usr/lib/jvm/java-11-openjdk.
#   COPYLIBS_JAR  JAR org-netbeans-modules-java-j2seproject-copylibstask.jar de
#                 NetBeans. Si no se define, se busca en NETBEANS_HOME y en
#                 /usr/lib/netbeans.
#   NETBEANS_HOME Carpeta de instalacion de NetBeans (solo para buscar CopyLibs).

set -euo pipefail

DEPLOY=0
TEST=0
for arg in "$@"; do
  case "$arg" in
    --deploy) DEPLOY=1 ;;
    --test) TEST=1 ;;
    -h|--help) sed -n '2,17p' "$0"; exit 0 ;;
    *) echo "Opcion desconocida: $arg (use --deploy o --test)" >&2; exit 2 ;;
  esac
done

die() { echo "ERROR: $*" >&2; exit 1; }

cd "$(dirname "$0")/.."

command -v ant >/dev/null 2>&1 || die "no se encontro 'ant' en el PATH."

[ -n "${PAYARA_HOME:-}" ] || die "defina PAYARA_HOME (carpeta de Payara 5), por ejemplo: PAYARA_HOME=/ruta/a/payara5 $0"
[ -d "$PAYARA_HOME/glassfish/modules" ] || die "PAYARA_HOME no parece una instalacion de Payara 5: $PAYARA_HOME"

JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-11-openjdk}"
[ -x "$JAVA_HOME/bin/javac" ] || die "no hay un JDK en JAVA_HOME ($JAVA_HOME). Instale jdk11-openjdk o defina JAVA_HOME."
"$JAVA_HOME/bin/javac" -version 2>&1 | grep -q ' 11\.' \
  || die "JAVA_HOME debe ser un JDK 11 ($JAVA_HOME: $("$JAVA_HOME/bin/javac" -version 2>&1))."
export JAVA_HOME

if [ -z "${COPYLIBS_JAR:-}" ]; then
  for dir in "${NETBEANS_HOME:-}" /usr/lib/netbeans; do
    [ -n "$dir" ] && [ -d "$dir" ] || continue
    COPYLIBS_JAR="$(find "$dir" -name 'org-netbeans-modules-java-j2seproject-copylibstask.jar' 2>/dev/null | head -n 1)"
    [ -n "$COPYLIBS_JAR" ] && break
  done
fi
[ -n "${COPYLIBS_JAR:-}" ] && [ -f "$COPYLIBS_JAR" ] \
  || die "no se encontro el JAR de CopyLibs. Defina COPYLIBS_JAR o NETBEANS_HOME."

M="$PAYARA_HOME/glassfish/modules"
ECLIPSELINK="$M/org.eclipse.persistence.core.jar:$M/org.eclipse.persistence.jpa.jar:$M/org.eclipse.persistence.asm.jar:$M/org.eclipse.persistence.antlr.jar:$M/org.eclipse.persistence.jpa.jpql.jar:$M/jakarta.persistence.jar"

if [ "$TEST" -eq 1 ]; then
  ANT_FILE=(-f SitreApp-ejb)
  ANT_TARGETS=(test)
else
  ANT_FILE=()
  ANT_TARGETS=(clean dist)
fi

ant ${ANT_FILE[@]+"${ANT_FILE[@]}"} \
  -Dplatforms.JDK_11.home="$JAVA_HOME" \
  -Dlibs.CopyLibs.classpath="$COPYLIBS_JAR" \
  -Dj2ee.server.home="$PAYARA_HOME/glassfish" \
  -Dj2ee.server.middleware="$PAYARA_HOME" \
  -Dlibs.eclipselink.classpath="$ECLIPSELINK" \
  -Dlibs.eclipselinkmodelgen.classpath="$M/org.eclipse.persistence.jpa.modelgen.processor.jar" \
  -Dj2ee.compile.on.save=false \
  -Dj2ee.deploy.on.save=false \
  "${ANT_TARGETS[@]}"

if [ "$TEST" -eq 1 ]; then
  echo "Pruebas ejecutadas. Reporte en: $(pwd)/SitreApp-ejb/build/test/results"
  exit 0
fi

[ -f dist/SitreApp.ear ] || die "el build termino sin generar dist/SitreApp.ear."
echo "Generado: $(pwd)/dist/SitreApp.ear"

if [ "$DEPLOY" -eq 1 ]; then
  [ -x "$PAYARA_HOME/bin/asadmin" ] || die "no se encontro $PAYARA_HOME/bin/asadmin."
  ASADMIN="$PAYARA_HOME/bin/asadmin"
  # Un redeploy con --force no siempre libera el modulo web anterior y el
  # deploy falla con "Virtual server server already has a web module
  # SitreApp-war.war loaded at /SitreApp-war". Por eso se quita primero
  # cualquier aplicacion SitreApp* y despues se despliega de nuevo.
  for app in $("$ASADMIN" list-applications 2>/dev/null | awk '/^SitreApp/ {print $1}'); do
    "$ASADMIN" undeploy "$app"
  done
  "$ASADMIN" deploy --name SitreApp dist/SitreApp.ear
  echo "Desplegado. Si la aplicacion muestra clases anteriores, reinicia el dominio: $ASADMIN restart-domain"
fi
