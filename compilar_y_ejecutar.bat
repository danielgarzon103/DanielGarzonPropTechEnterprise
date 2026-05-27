@echo off
if not exist out mkdir out
javac -encoding UTF-8 -d out src\com\proptech\app\*.java src\com\proptech\model\*.java src\com\proptech\enums\*.java src\com\proptech\service\*.java src\com\proptech\view\*.java src\com\proptech\persistence\*.java src\com\proptech\exception\*.java src\com\proptech\util\*.java
if %errorlevel% neq 0 (
  echo Error compilando.
  pause
  exit /b
)
java -cp out com.proptech.app.Main
pause
