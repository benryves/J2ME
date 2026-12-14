@echo off
setlocal
for /d %%p in (*) do (echo Cleaning %%p & cd "%%p\bin" & call clean & cd "..\.." & echo.)
