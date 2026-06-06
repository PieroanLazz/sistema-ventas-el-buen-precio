@echo off
REM ============================================================
REM SCRIPT DE RESPALDO - Windows
REM Distribuidora "El Buen Precio" S.A.C.
REM ============================================================
SET DB_USER=app_elbuen_precio
SET DB_PASSWORD=app_password
SET DB_NAME=elbuen_precio_db
SET BACKUP_DIR=.\backups

IF NOT EXIST "%BACKUP_DIR%" MKDIR "%BACKUP_DIR%"

SET BACKUP_FILE=%BACKUP_DIR%\%DB_NAME%_%DATE:/=-%_%TIME::=-%.sql
SET BACKUP_FILE=%BACKUP_FILE: =0%

ECHO Generando respaldo de %DB_NAME%...
mysqldump -u %DB_USER% -p%DB_PASSWORD% %DB_NAME% > "%BACKUP_FILE%"

IF %ERRORLEVEL% EQU 0 (
    ECHO Respaldo generado exitosamente: %BACKUP_FILE%
) ELSE (
    ECHO Error al generar el respaldo.
    PAUSE
)
