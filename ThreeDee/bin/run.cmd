@echo off

setlocal

set WTK_DIR=C:\WTK22

set PROJECT=ThreeDee

if not exist MANIFEST.MF (
	echo *** Run this batch file from its location directory only. ***
	goto end
)

if not exist %PROJECT%.jad call build.cmd
if not exist %PROJECT%.jad goto end

%WTK_DIR%\bin\emulator -Xdescriptor:%PROJECT%.jad

:end
endlocal