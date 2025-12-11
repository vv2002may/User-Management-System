@ECHO OFF
REM Minimal Maven wrapper for Windows environments.
where mvn >NUL 2>&1
IF %ERRORLEVEL% NEQ 0 (
  ECHO Error: Maven (mvn) is not installed or not on PATH.
  EXIT /B 1
)
mvn %*

