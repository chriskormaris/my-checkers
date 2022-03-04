if not exist bin mkdir bin
if not exist bin\images mkdir bin\images
if not exist bin\images\black mkdir bin\images\black
if not exist bin\images\white mkdir bin\images\white
if not exist bin\sounds mkdir bin\sounds
copy res\images\black bin\images\black
copy res\images\white bin\images\white
copy res\images bin\images
copy res\sounds bin\sounds
javac src\com\chriskormaris\mycheckers\api\ai\*.java src\com\chriskormaris\mycheckers\api\checker\*.java src\com\chriskormaris\mycheckers\api\checker_board\*.java src\com\chriskormaris\mycheckers\api\enumeration\*.java src\com\chriskormaris\mycheckers\api\exception\*.java src\com\chriskormaris\mycheckers\api\util\*.java src\com\chriskormaris\mycheckers\gui\*.java src\com\chriskormaris\mycheckers\gui\enumeration\*.java src\com\chriskormaris\mycheckers\gui\util\*.java -d bin
pause
