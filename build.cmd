@echo off
setlocal
for /d %%p in (*) do (echo Building %%p & cd "%%p\bin" & call build & cd "..\.." & echo.)
