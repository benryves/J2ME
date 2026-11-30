@echo off

setlocal

if not exist MANIFEST.MF (
	echo *** Run this batch file from its location directory only. ***
	goto end
)

echo *** Build directories ***
if exist ..\tmpclasses rmdir /s /q ..\tmpclasses
if exist ..\classes rmdir /s /q ..\classes

echo *** Output files ***
del /q *.jad 2>NUL
del /q *.jar 2>NUL

:end
endlocal