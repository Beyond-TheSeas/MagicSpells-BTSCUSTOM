param(
    [string]$OriginalJar,
    [string]$OutputJar = (Join-Path $PSScriptRoot 'BTSCUSTOM-MagicSpells-Apliie-rebuilt-modern-particles.jar'),
    [string]$SpigotApi = 'C:\Users\Frabous\.m2\repository\org\spigotmc\spigot-api\1.12.2-R0.1-SNAPSHOT\spigot-api-1.12.2-R0.1-SNAPSHOT.jar',
    [string[]]$ExtraSource = @(),
    [string[]]$ExtraResource = @()
)

$ErrorActionPreference = 'Stop'
$sourceRoot = Join-Path $PSScriptRoot 'recovered-source\src\main\java'
$resourceRoot = Join-Path $PSScriptRoot 'recovered-source\src\main\resources'
$outputRoot = Join-Path $PSScriptRoot 'build\visual2-classes'

function Get-VisualVersion([System.IO.FileInfo]$jar) {
    if ($jar.BaseName -match '-visual(?<version>\d*)$') {
        if ([string]::IsNullOrEmpty($Matches.version)) { return 1 }
        return [int]$Matches.version
    }
    return 0
}

function Resolve-OverlayPath([string]$root, [string]$path) {
    if ([System.IO.Path]::IsPathRooted($path)) { return (Resolve-Path -LiteralPath $path).Path }
    return (Resolve-Path -LiteralPath (Join-Path $root $path)).Path
}

if ([string]::IsNullOrWhiteSpace($OriginalJar)) {
    $latestVisualJar = Get-ChildItem -LiteralPath $PSScriptRoot -Filter 'BTSCUSTOM-MagicSpells-Apliie-rebuilt-visual*.jar' -File |
        Sort-Object @{ Expression = { Get-VisualVersion $_ }; Descending = $true }, @{ Expression = { $_.LastWriteTime }; Descending = $true } |
        Select-Object -First 1
    if ($null -eq $latestVisualJar) { throw 'No visual MagicSpells base jar was found.' }
    $OriginalJar = $latestVisualJar.FullName
}

$OriginalJar = (Resolve-Path -LiteralPath $OriginalJar).Path
$OutputJar = [System.IO.Path]::GetFullPath($OutputJar)
$SpigotApi = (Resolve-Path -LiteralPath $SpigotApi).Path
if (!(Test-Path -LiteralPath $resourceRoot)) { throw "MagicSpells resources not found: $resourceRoot" }

$baseTime = (Get-Item -LiteralPath $OriginalJar).LastWriteTime
$mandatorySources = @(
    (Join-Path $sourceRoot 'com\nisovin\magicspells\spelleffects\effecttypes\BtsDisplaySpec.java'),
    (Join-Path $sourceRoot 'com\nisovin\magicspells\spelleffects\effecttypes\BtsVisualSender.java'),
    (Join-Path $sourceRoot 'com\nisovin\magicspells\spelleffects\effecttypes\EntityEffect.java'),
    (Join-Path $sourceRoot 'com\nisovin\magicspells\spelleffects\effecttypes\ParticlesEffect.java'),
    (Join-Path $sourceRoot 'com\nisovin\magicspells\spelleffects\effecttypes\ParticlesPersonalEffect.java'),
    (Join-Path $sourceRoot 'com\nisovin\magicspells\spelleffects\effecttypes\ParticleCloudEffect.java'),
    (Join-Path $sourceRoot 'com\nisovin\magicspells\shaded\effectlib\util\versions\ParticleDisplay_12.java'),
    (Join-Path $sourceRoot 'com\nisovin\magicspells\spells\targeted\OrbitSpell.java')
)
$automaticSources = @(Get-ChildItem -LiteralPath $sourceRoot -Recurse -Filter '*.java' | Where-Object { $_.LastWriteTime -gt $baseTime } | ForEach-Object { $_.FullName })
$extraSources = @($ExtraSource | ForEach-Object { Resolve-OverlayPath $sourceRoot $_ })
$sources = @($mandatorySources + $automaticSources + $extraSources | Sort-Object -Unique)

$automaticResources = @(Get-ChildItem -LiteralPath $resourceRoot -Recurse -File | Where-Object { $_.LastWriteTime -gt $baseTime } | ForEach-Object { $_.FullName })
$extraResources = @($ExtraResource | ForEach-Object { Resolve-OverlayPath $resourceRoot $_ })
$resources = @($automaticResources + $extraResources | Sort-Object -Unique)

New-Item -ItemType Directory -Force -Path $outputRoot | Out-Null
Remove-Item -LiteralPath (Join-Path $outputRoot 'com') -Recurse -Force -ErrorAction SilentlyContinue
Copy-Item -LiteralPath $OriginalJar -Destination $OutputJar -Force

Write-Output "Base MagicSpells jar: $OriginalJar"
Write-Output "Compiling $($sources.Count) source file(s)."
javac -source 8 -target 8 -cp "$OriginalJar;$SpigotApi" -d $outputRoot $sources
if ($LASTEXITCODE -ne 0) { throw 'javac failed' }
& jar uf $OutputJar -C $outputRoot com
if ($LASTEXITCODE -ne 0) { throw 'jar class update failed' }

if ($resources.Count -gt 0) {
    $relativeResources = @($resources | ForEach-Object { $_.Substring($resourceRoot.Length + 1) })
    Push-Location $resourceRoot
    try { & jar uf $OutputJar $relativeResources }
    finally { Pop-Location }
    if ($LASTEXITCODE -ne 0) { throw 'jar resource update failed' }
}

Write-Output "Updated $($resources.Count) resource file(s)."
Write-Output "Patched MagicSpells jar: $OutputJar"
