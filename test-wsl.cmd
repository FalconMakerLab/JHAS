@echo off
rem Run Maven alongside Docker Engine in the default WSL distribution.
wsl.exe --cd "%~dp0." --exec sh -c "if [ -z \"$JAVA_HOME\" ] && [ -x \"$HOME/.jdks/temurin-21/bin/java\" ]; then export JAVA_HOME=\"$HOME/.jdks/temurin-21\"; fi; exec sh ./mvnw test \"$@\"" sh %*
exit /b %ERRORLEVEL%
