@echo off
cd /d "%~dp0frontend"
if not exist node_modules (
  echo Installing frontend packages for the first time...
  npm install
)
echo Starting Hisab Kitab React website...
npm run dev
pause
