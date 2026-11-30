@echo off

setlocal

set WTK_DIR=C:\WTK22
set J2SDK_DIR=C:\j2sdk1.4.2_19

set PROJECT=Crates3D
set LIB_DIR=%WTK_DIR%\lib
set CLDCAPI=%LIB_DIR%\cldcapi10.jar
set MIDPAPI=%LIB_DIR%\midpapi20.jar
set PREVERIFY=%WTK_DIR%\bin\preverify

set JAVA_FILES=..\src\*.java

set JAVAC=%J2SDK_DIR%\bin\javac
set JAR=%J2SDK_DIR%\bin\jar

if not exist MANIFEST.MF (
	echo *** Run this batch file from its location directory only. ***
	goto end
)

echo *** Creating directories ***
if not exist ..\tmpclasses md ..\tmpclasses
if not exist ..\classes md ..\classes

echo *** Compiling source files ***
%JAVAC% -bootclasspath %CLDCAPI%;%MIDPAPI% -source 1.3 -target 1.3 -d ..\tmpclasses -classpath ..\tmpclasses %JAVA_FILES%
if %errorlevel% neq 0 goto end

echo *** Preverifying class files ***
%PREVERIFY% -classpath %CLDCAPI%;%MIDPAPI%;..\tmpclasses -d ..\classes ..\tmpclasses
if %errorlevel% neq 0 goto end

echo *** Jaring preverified class files ***
%JAR% cmf MANIFEST.MF %PROJECT%.jar -C ..\classes .
if %errorlevel% neq 0 goto end

if exist ..\res (
	echo *** Jaring resource files ***
	%JAR% uf %PROJECT%.jar -C ..\res .
	if %errorlevel% neq 0 goto end
)

echo *** Creating Jad file ***
copy MANIFEST.MF %PROJECT%.jad > NUL
for %%J in (%PROJECT%.jar) do set JAR_SIZE=%%~zJ
echo MIDlet-Jar-Size: %JAR_SIZE%>> %PROJECT%.jad
echo MIDlet-Jar-URL: %PROJECT%.jar>> %PROJECT%.jad

:end
endlocal