#!/usr/bin/env sh
# Crea el pool SitrePool y el recurso jdbc/sitre en Payara 5.
#
# Paso previo (una sola vez): copiar el driver postgresql-42.x.jar a
#   <PAYARA_HOME>/glassfish/domains/domain1/lib
# y reiniciar el dominio (asadmin restart-domain domain1).
#
# Uso: PAYARA_HOME=/ruta/payara5 ./payara-config.sh [contrasena]
# Si no se pasa contrasena, se usa la de pruebas locales.
# La contrasena no debe contener los caracteres ':' ni '\'.

PAYARA_HOME="${PAYARA_HOME:-/opt/payara5}"
ASADMIN="$PAYARA_HOME/bin/asadmin"
PASSWORD="${1:-admin12}"

"$ASADMIN" create-jdbc-connection-pool \
  --datasourceclassname org.postgresql.ds.PGSimpleDataSource \
  --restype javax.sql.DataSource \
  --steadypoolsize 8 \
  --maxpoolsize 32 \
  --idletimeout 300 \
  --maxwait 60000 \
  --property "serverName=localhost:portNumber=5432:databaseName=sitre:user=sitre_app:password=${PASSWORD}:stringType=unspecified" \
  SitrePool || exit 1

"$ASADMIN" create-jdbc-resource --connectionpoolid SitrePool jdbc/sitre || exit 1

"$ASADMIN" ping-connection-pool SitrePool
