@echo off
rem Color Shift Puzzle - compile, test and package.
rem Output: ColorShiftPuzzle.jar in this folder, next to scores.csv, so the game started from the
rem         JAR and the game started from the source code use the same scoreboard.
rem         The JAR needs Java 11 or newer: double-click it or run "java -jar ColorShiftPuzzle.jar".
rem Needs a JDK (javac and jar on the PATH).

setlocal
cd /d "%~dp0"

echo [1/3] Compiling (class files for Java 11 and newer)
if exist build rmdir /s /q build
javac -encoding UTF-8 --release 11 -d build\classes *.java || goto :error

echo [2/3] Running the unit tests
java -cp build\classes PuzzleTest || goto :error
rem the tests are not part of the game
del build\classes\PuzzleTest.class

echo [3/3] Building ColorShiftPuzzle.jar
jar --create --file build\ColorShiftPuzzle.jar --main-class PuzzleApp -C build\classes . || goto :error
rem replace the old JAR only after everything above worked
move /y build\ColorShiftPuzzle.jar ColorShiftPuzzle.jar >nul || goto :error
rmdir /s /q build

echo.
echo Done: ColorShiftPuzzle.jar
goto :end

:error
echo.
echo Build failed - see the message above. The old ColorShiftPuzzle.jar was not changed.
rem pause keeps the window open when the file was double-clicked
pause
exit /b 1

:end
pause
exit /b 0
