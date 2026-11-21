@echo off
rem Crea el pool SitrePool y el recurso jdbc/sitre en Payara 5.
rem
rem Paso previo (una sola vez): copiar el driver postgresql-42.x.jar a
rem   <PAYARA_HOME>\glassfish\domains\domain1\lib
rem y reiniciar el dominio (asadmin restart-domain domain1).
rem
rem Uso: set PAYARA_HOME=C:\ruta\payara5 ^& payara-config.bat [contrasena]
rem Si no se pasa contrasena, se usa la de pruebas locales.
rem La contrasena no debe contener los caracteres ':' ni '\'.

if "%PAYARA_HOME%"=="" set PAYARA_HOME=C:\payara5
set ASADMIN=%PAYARA_HOME%\bin\asadmin.bat
set PASSWORD=%~1
if "%PASSWORD%"=="" set PASSWORD=admin12

call "%ASADMIN%" create-jdbc-connection-pool ^
  --datasourceclassname org.postgresql.ds.PGSimpleDataSource ^
  --restype javax.sql.DataSource ^
  --steadypoolsize 8 ^
  --maxpoolsize 32 ^
  --idletimeout 300 ^
  --maxwait 60000 ^
  --property "serverName=localhost:portNumber=5432:databaseName=sitre:user=sitre_app:password=%PASSWORD%:stringType=unspecified" ^
  SitrePool
if errorlevel 1 exit /b 1

call "%ASADMIN%" create-jdbc-resource --connectionpoolid SitrePool jdbc/sitre
if errorlevel 1 exit /b 1

call "%ASADMIN%" ping-connection-pool SitrePool
