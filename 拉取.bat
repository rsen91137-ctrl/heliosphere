@echo off
setlocal EnableExtensions DisableDelayedExpansion
chcp 65001 >nul
pushd "%~dp0" || exit /b 1
set "rc=1"
if not exist ".git" goto bad
if not exist ".joint/sync.sh" goto bad
where git.exe >nul 2>&1 || goto bad
git -c "alias.joint-sync=!bash .joint/sync.sh" joint-sync pull rsen91137-ctrl/heliosphere main
set "rc=%errorlevel%"
goto done
:bad
echo 请检查当前仓库、同步脚本和 Git for Windows。
:done
if not "%rc%"=="0" echo 同步未完成，请查看上面的提示。
popd
if not defined JOINT_NO_PAUSE pause
exit /b %rc%
