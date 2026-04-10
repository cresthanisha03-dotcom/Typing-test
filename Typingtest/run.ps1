$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $projectRoot

$javaFxLib = "C:\javafx-sdk-25.0.2\lib"
$mysqlJar = Join-Path $projectRoot "lib\mysql-connector-j-9.6.0.jar"
$binDir = Join-Path $projectRoot "bin"
$srcDir = Join-Path $projectRoot "src"
$viewSrcDir = Join-Path $srcDir "view"
$viewBinDir = Join-Path $binDir "view"

if (-not (Test-Path $javaFxLib)) {
    throw "JavaFX SDK not found at $javaFxLib"
}

if (-not (Test-Path $mysqlJar)) {
    throw "MySQL connector not found at $mysqlJar"
}

New-Item -ItemType Directory -Force -Path $binDir | Out-Null

$sources = Get-ChildItem $srcDir -Recurse -Filter *.java | Select-Object -ExpandProperty FullName
if (-not $sources) {
    throw "No Java source files were found in $srcDir"
}

javac --module-path $javaFxLib --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.base -cp $mysqlJar -d $binDir $sources

New-Item -ItemType Directory -Force -Path $viewBinDir | Out-Null
Copy-Item (Join-Path $viewSrcDir "*.fxml") $viewBinDir -Force
Copy-Item (Join-Path $viewSrcDir "*.css") $viewBinDir -Force

java --enable-native-access=javafx.graphics --module-path $javaFxLib --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.base -cp "$binDir;$mysqlJar" Main
