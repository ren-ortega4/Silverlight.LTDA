@echo off
echo Ejecutando SilverLight...
echo Asegúrate de que la base de datos Oracle este en funcionamiento.

echo Compilando Proyecto...
call mvnw.cmd clean compile

if %ERRORLEVEL% NEQ 0 (
    echo Error en la compilación. Saliendo...
    pause
    exit /b %ERRORLEVEL%
)

echo Compilación exitosa. Desplegando Aplicación...
call mvnw.cmd javafx:run

pause