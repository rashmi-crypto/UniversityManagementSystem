param(
    [switch]$Run
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$srcDir = Join-Path $root "src"
$outDir = Join-Path $root "out\production\university management system"
$libDir = Join-Path $root "lib"

function Find-JdkTool([string]$tool) {
    $cmd = Get-Command $tool -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }
    if ($env:JAVA_HOME) {
        $candidate = Join-Path $env:JAVA_HOME "bin\$tool"
        if (Test-Path $candidate) { return $candidate }
    }
    $jbRoots = @(
        "C:\Program Files\JetBrains",
        "C:\Program Files\Java",
        "C:\Program Files\Eclipse Adoptium"
    )
    foreach ($base in $jbRoots) {
        if (Test-Path $base) {
            $found = Get-ChildItem -Path $base -Recurse -Filter $tool -ErrorAction SilentlyContinue | Select-Object -First 1
            if ($found) { return $found.FullName }
        }
    }
    throw "Could not locate $tool. Install JDK 17+ or set JAVA_HOME."
}

$javac = Find-JdkTool "javac.exe"
$java = Find-JdkTool "java.exe"

Write-Host "Using javac: $javac"

if (Test-Path $outDir) {
    Remove-Item -Path $outDir -Recurse -Force
}
New-Item -ItemType Directory -Path $outDir -Force | Out-Null

$javaFiles = Get-ChildItem -Path $srcDir -Recurse -Filter "*.java" | Select-Object -ExpandProperty FullName
$argFile = Join-Path $root "out\sources.txt"
$javaFiles | ForEach-Object { '"' + ($_ -replace '\\', '/') + '"' } | Set-Content -Path $argFile -Encoding ASCII

$cpArgs = @()
if (Test-Path $libDir) {
    $jars = Get-ChildItem -Path $libDir -Filter "*.jar" -ErrorAction SilentlyContinue | Select-Object -ExpandProperty FullName
    if ($jars) {
        $cpArgs = @("-cp", ($jars -join ";"))
    }
}

Write-Host "Compiling $($javaFiles.Count) Java source files..."
& $javac -encoding UTF-8 -d $outDir @cpArgs "@$argFile"
if ($LASTEXITCODE -ne 0) {
    Remove-Item $argFile -ErrorAction SilentlyContinue
    throw "Compilation failed with exit code $LASTEXITCODE"
}
Remove-Item $argFile -ErrorAction SilentlyContinue

# Copy icon resources
$iconSrc = Join-Path $srcDir "icon"
$iconDest = Join-Path $outDir "icon"
if (Test-Path $iconSrc) {
    Copy-Item -Path $iconSrc -Destination $iconDest -Recurse -Force
}

Write-Host "Build successful! Output: $outDir"

if ($Run) {
    $runCp = $outDir
    if (Test-Path $libDir) {
        $jars = Get-ChildItem -Path $libDir -Filter "*.jar" -ErrorAction SilentlyContinue | Select-Object -ExpandProperty FullName
        if ($jars) {
            $runCp = $outDir + ";" + ($jars -join ";")
        }
    }
    Push-Location $root
    try {
        & $java -cp $runCp university.management.system.Splash
    } finally {
        Pop-Location
    }
}
