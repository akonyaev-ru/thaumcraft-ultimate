# Arcane Horizons: Thaumcraft Ultimate — 1-click modpack installer for Windows PowerShell
# Usage:
#   irm https://raw.githubusercontent.com/akonyaev-ru/thaumcraft-ultimate/main/scripts/install_modpack.ps1 | iex

$ErrorActionPreference = "Stop"
$Repo = "akonyaev-ru/thaumcraft-ultimate"
$Tag = "1.21.1"
$MrpackName = "ArcaneHorizons-2.23.0-1.21.1.mrpack"
$MrpackUrl = "https://github.com/$Repo/releases/download/$Tag/$MrpackName"
$McDir = if ($env:MC_DIR) { $env:MC_DIR } else { Join-Path $env:APPDATA ".minecraft" }

Write-Host "================================================================" -ForegroundColor Yellow
Write-Host "  Arcane Horizons: Thaumcraft Ultimate (Minecraft 1.21.1 NeoForge)" -ForegroundColor Yellow
Write-Host "  Target directory: $McDir" -ForegroundColor Cyan
Write-Host "================================================================" -ForegroundColor Yellow

$TmpDir = Join-Path ([System.IO.Path]::GetTempPath()) ("arcane_horizons_" + [System.Guid]::NewGuid().ToString("N"))
New-Item -ItemType Directory -Path $TmpDir | Out-Null
New-Item -ItemType Directory -Path $McDir -Force | Out-Null

try {
    $MrpackPath = Join-Path $TmpDir $MrpackName
    Write-Host "[1/4] Downloading $MrpackName..." -ForegroundColor Green
    Invoke-WebRequest -Uri $MrpackUrl -OutFile $MrpackPath

    Write-Host "[2/4] Extracting bundled overrides..." -ForegroundColor Green
    $ExtractDir = Join-Path $TmpDir "extracted"
    Expand-Archive -Path $MrpackPath -DestinationPath $ExtractDir -Force

    $OverridesDir = Join-Path $ExtractDir "overrides"
    Get-ChildItem -Path $OverridesDir -Recurse -File | ForEach-Object {
        $Rel = $_.FullName.Substring($OverridesDir.Length + 1)
        if ($Rel -eq "options.txt") { return }
        $Dst = Join-Path $McDir $Rel
        New-Item -ItemType Directory -Path (Split-Path $Dst -Parent) -Force | Out-Null
        Copy-Item -Path $_.FullName -Destination $Dst -Force
    }

    # Remove older thaumcraft-ultimate jars if upgrading
    $ModsDir = Join-Path $McDir "mods"
    if (Test-Path $ModsDir) {
        Get-ChildItem -Path $ModsDir -Filter "thaumcraft-ultimate-*.jar" | Where-Object { $_.Name -notlike "*2.23.0*" } | Remove-Item -Force
    }

    Write-Host "[3/4] Downloading Modrinth mods & shaders..." -ForegroundColor Green
    $Index = Get-Content -Path (Join-Path $ExtractDir "modrinth.index.json") -Raw | ConvertFrom-Json
    $Total = $Index.files.Count
    $Idx = 0
    foreach ($Entry in $Index.files) {
        $Idx++
        $Dst = Join-Path $McDir ($Entry.path -replace "/", "\")
        New-Item -ItemType Directory -Path (Split-Path $Dst -Parent) -Force | Out-Null
        $ExpectedSha1 = $Entry.hashes.sha1.ToLower()
        if ((Test-Path $Dst) -and ((Get-FileHash -Path $Dst -Algorithm SHA1).Hash.ToLower() -eq $ExpectedSha1)) {
            continue
        }
        Write-Progress -Activity "Downloading Modrinth files" -Status $Entry.path -PercentComplete ([int]($Idx * 100 / $Total))
        Invoke-WebRequest -Uri $Entry.downloads[0] -OutFile $Dst -Headers @{ "User-Agent" = "ArcaneHorizons-Installer/2.23.0" }
    }
    Write-Progress -Activity "Downloading Modrinth files" -Completed

    # Merge options.txt
    $OptsPath = Join-Path $McDir "options.txt"
    $RecPath = Join-Path $OverridesDir "options.txt"
    if (Test-Path $RecPath) {
        $Map = [ordered]@{}
        if (Test-Path $OptsPath) {
            foreach ($Line in (Get-Content -Path $OptsPath -Encoding UTF8)) {
                $Pos = $Line.IndexOf(":")
                if ($Pos -gt 0) { $Map[$Line.Substring(0, $Pos)] = $Line.Substring($Pos + 1) }
            }
        }
        foreach ($Line in (Get-Content -Path $RecPath -Encoding UTF8)) {
            $Pos = $Line.IndexOf(":")
            if ($Pos -gt 0) { $Map[$Line.Substring(0, $Pos)] = $Line.Substring($Pos + 1) }
        }
        $OutLines = foreach ($Key in $Map.Keys) { "${Key}:$($Map[$Key])" }
        Set-Content -Path $OptsPath -Value $OutLines -Encoding UTF8
    }

    Write-Host "[4/4] Done! Launch Minecraft 1.21.1 with NeoForge 21.1.256+ (Java 21, 4-6 GB RAM)." -ForegroundColor Yellow
}
finally {
    if (Test-Path $TmpDir) { Remove-Item -Path $TmpDir -Recurse -Force }
}
