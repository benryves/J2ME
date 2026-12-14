@echo off
setlocal

call clean
call build

echo Preparing README
pandoc -s -o README.htm README.md

for /d %%p in (*) do (echo Preparing %%p README & cd "%%p" & pandoc -s -o README.htm README.md & cd "..")

echo.
echo Packaging files
del J2ME.zip 2>NUL
7z a -tzip J2ME.zip README.htm > NUL
for /d %%p in (*) do 7z a -tzip J2ME.zip %%p\README.htm %%p\bin\*.ja? %%p\img\ > NUL
for /d %%p in (*) do 7z rn -tzip J2ME.zip %%p\bin\%%p.jad %%p\%%p.jad %%p\bin\%%p.jar %%p\%%p.jar > NUL

del README.htm
for /d %%p in (*) do del %%p\README.htm
