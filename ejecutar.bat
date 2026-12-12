@echo off
rem Compila e inicia Vecino en http://localhost:8080 y abre el navegador.
rem Opciones: ejecutar.bat --reiniciar   (vuelve a cargar los datos de demostracion)
rem           ejecutar.bat --puerto=9090
setlocal
cd /d "%~dp0"
call "%~dp0compilar.bat" || exit /b 1
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp bin co.vecino.App --abrir %*
endlocal
