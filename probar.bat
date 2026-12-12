@echo off
rem Compila y ejecuta las pruebas de aceptacion de las historias de usuario.
setlocal
cd /d "%~dp0"
call "%~dp0compilar.bat" || exit /b 1
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp bin co.vecino.PruebasVecino
endlocal
