param(
    [string]$TestClass = "com.calidad.CarritoCheckoutAlaparTest"
)

$ErrorActionPreference = "Stop"

$root = $PSScriptRoot
$repo = Join-Path $env:USERPROFILE ".m2\repository"
$out  = Join-Path $root "target\test-classes-run"
$report = Join-Path $root "target\testng-run"

if (-not (Test-Path $repo)) {
    throw "No se encontro $repo. Ejecuta una vez el proyecto con Maven o el IDE para descargar las dependencias."
}

$jars = Get-ChildItem $repo -Recurse -Filter "*.jar" |
    Where-Object { $_.Name -notmatch "(-sources|-javadoc)\.jar$" } |
    ForEach-Object { $_.FullName }
$classpath = $jars -join ";"

New-Item -ItemType Directory -Force -Path $out | Out-Null
New-Item -ItemType Directory -Force -Path $report | Out-Null

$sources = Get-ChildItem (Join-Path $root "src\test\java\com\calidad\*.java") |
    ForEach-Object { $_.FullName }

Write-Host "Compilando..." -ForegroundColor Cyan
& javac -encoding UTF-8 -cp $classpath -d $out $sources
if ($LASTEXITCODE -ne 0) { throw "La compilacion fallo." }

Write-Host "Ejecutando $TestClass ..." -ForegroundColor Cyan
& java -cp "$out;$classpath" org.testng.TestNG -testclass $TestClass -d $report
$exit = $LASTEXITCODE

Write-Host ""
if ($exit -eq 0) {
    Write-Host "TODAS LAS PRUEBAS PASARON" -ForegroundColor Green
} else {
    Write-Host "HAY PRUEBAS FALLIDAS. Revisa: $report" -ForegroundColor Red
}
exit $exit
