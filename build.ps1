param([switch]$SmokeTest, [switch]$Accessories, [switch]$Curios, [switch]$Trinkets, [switch]$ClientTest)
$ErrorActionPreference = 'Stop'
$previousJava = $env:JAVA_HOME
try {
    $candidates = @($env:JAVA_HOME)
    $candidates += Get-ChildItem -Path "$PSScriptRoot\.tools\jdk-25*", "$env:ProgramFiles\Eclipse Adoptium\jdk-25*", "$env:ProgramFiles\Java\jdk-25*" -Directory -ErrorAction SilentlyContinue | Select-Object -ExpandProperty FullName
    $jdk = $candidates | Where-Object { $_ -and (Test-Path -LiteralPath (Join-Path $_ 'bin\javac.exe')) -and (Test-Path -LiteralPath (Join-Path $_ 'release')) -and ((Get-Content -LiteralPath (Join-Path $_ 'release') -Raw) -match 'JAVA_VERSION="25[.\"]') } | Select-Object -First 1
    if (-not $jdk) { throw 'Install JDK 25 for Gradle and JDK 17 for the Minecraft toolchain, or point JAVA_HOME to JDK 25.' }
    $env:JAVA_HOME = $jdk
    Push-Location $PSScriptRoot
    try {
        $tasks = @('build')
        if ($SmokeTest) {
            if (-not (Test-Path -LiteralPath 'run-smoke/eula.txt')) { throw 'Read README.md and prepare run-smoke/eula.txt for the isolated test server first.' }
            if (Test-Path -LiteralPath 'run-smoke/smoke-result.txt') { Remove-Item -LiteralPath 'run-smoke/smoke-result.txt' }
            $tasks += 'runSmokeServer'
        }
        if ($ClientTest -and $SmokeTest) { throw 'Choose either SmokeTest or ClientTest.' }
        if ($ClientTest) { $tasks += 'runClient' }
        $options = @('--no-daemon')
        if ($ClientTest) { $options += '-PuiTest' }
        if ($Accessories) { $options += '-PcompatAccessories' }
        if ($Curios) { $options += '-PcompatCurios' }
        if ($Trinkets) { $options += '-PcompatTrinkets' }
        & .\gradlew.bat @tasks @options
        if ($LASTEXITCODE -ne 0) { throw "Gradle failed with exit code $LASTEXITCODE" }
        if ($SmokeTest) {
            if (-not (Test-Path -LiteralPath 'run-smoke/smoke-result.txt') -or -not ((Get-Content -LiteralPath 'run-smoke/smoke-result.txt' -Raw).StartsWith('PASS:'))) {
                throw 'MCSplit integration tests failed; inspect run-smoke/logs/latest.log.'
            }
            Get-Content -LiteralPath 'run-smoke/smoke-result.txt'
        }
    } finally { Pop-Location }
} finally { $env:JAVA_HOME = $previousJava }
