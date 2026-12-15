$ErrorActionPreference = "Stop"

$GradleVersion = "9.9.1"
$GradleHome = Join-Path $env:LOCALAPPDATA "TridentReforged\gradle"
$GradleDir = Join-Path $GradleHome "gradle-$GradleVersion"
$ZipPath = Join-Path $GradleHome "gradle-$GradleVersion-bin.zip"
$DistributionUrl = "https://services.gradle.org/distributions/gradle-$GradleVersion-bin.zip"
$ExpectedSha256 = "d8a18a7a841dd5df825d35a685fad6f2d7f12ac0c280e57b67c27b4a520ba228"

Write-Host "[1/4] Checking Java 25..."
$JavaVersionText = (& cmd.exe /c "java -version 2>&1" | Out-String)
if ($LASTEXITCODE -ne 0 -or $JavaVersionText -notmatch 'version "25(?:\.|"|\+)') {
    Write-Host $JavaVersionText
    throw "Java 25 is required. Configure JAVA_HOME/PATH to point to Java 25."
}

New-Item -ItemType Directory -Force -Path $GradleHome | Out-Null

if (-not (Test-Path (Join-Path $GradleDir "bin\gradle.bat"))) {
    Write-Host "[2/4] Downloading Gradle $GradleVersion (this is a one-time download)..."
    Invoke-WebRequest -Uri $DistributionUrl -OutFile $ZipPath

    Write-Host "[3/4] Verifying the downloaded archive..."
    $ActualSha256 = (Get-FileHash -Path $ZipPath -Algorithm SHA256).Hash.ToLowerInvariant()
    if ($ActualSha256 -ne $ExpectedSha256) {
        Remove-Item $ZipPath -Force -ErrorAction SilentlyContinue
        throw "Gradle archive checksum mismatch. Download was rejected."
    }

    Expand-Archive -Path $ZipPath -DestinationPath $GradleHome -Force
    Remove-Item $ZipPath -Force
} else {
    Write-Host "[2/4] Gradle $GradleVersion is already downloaded."
    Write-Host "[3/4] Skipping download and checksum verification (cached installation)."
}

Write-Host "[4/4] Running Gradle build..."
& (Join-Path $GradleDir "bin\gradle.bat") --no-daemon build
exit $LASTEXITCODE
