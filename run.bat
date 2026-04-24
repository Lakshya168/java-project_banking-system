@echo off
setlocal

if not exist "lib\h2-2.2.224.jar" (
  echo Missing dependency: lib\h2-2.2.224.jar
  exit /b 1
)

if not exist "out" mkdir out

javac -cp "lib\h2-2.2.224.jar" -d out src\BankingManagementSystem\*.java
if errorlevel 1 exit /b 1
java -cp "out;lib\h2-2.2.224.jar" BankingManagementSystem.BankingApp
