param(
    [string]$McDir = 'D:\MineCraft\.minecraft',
    [string]$VersionId = 'neoforge-0.25w14craftmine.5-beta',
    [int]$HeapMb = 4096,
    [string]$UserName = 'LYnights5757',
    [string]$Uuid = '2e8a51b66a3b4ae0835fac3975a81c48'
)
$ErrorActionPreference = 'Stop'

$verDir = Join-Path $McDir "versions\$VersionId"
$verJsonPath = Join-Path $verDir "$VersionId.json"
if (-not (Test-Path $verJsonPath)) { throw "version json not found: $verJsonPath" }
$verJson = Get-Content $verJsonPath -Raw -Encoding UTF8 | ConvertFrom-Json
$baseId = $verJson.inheritsFrom
if (-not $baseId) { throw "version json has no inheritsFrom" }
$baseJson = Get-Content (Join-Path $McDir "versions\$baseId\$baseId.json") -Raw -Encoding UTF8 | ConvertFrom-Json
$librariesDir = Join-Path $McDir 'libraries'
$assetsDir = Join-Path $McDir 'assets'
$clientJar = Join-Path $verDir "$VersionId.jar"
if (-not (Test-Path $clientJar)) { $clientJar = Join-Path $McDir "versions\$baseId\$baseId.jar" }
$nativesDir = Join-Path $verDir 'natives'
New-Item -ItemType Directory -Path $nativesDir -Force | Out-Null
$assetIndex = $baseJson.assetIndex.id

function Test-Rules($rules) {
    if (-not $rules) { return $true }
    $allowed = $false
    foreach ($r in $rules) {
        $ok = $true
        if ($r.os) {
            if ($r.os.name -and (@($r.os.name) -notcontains 'windows')) { $ok = $false }
            if ($r.os.arch -and (@($r.os.arch) -notcontains 'x86_64') -and (@($r.os.arch) -notcontains 'amd64')) { $ok = $false }
        }
        if ($r.features) { $ok = $false }
        if ($ok) { $allowed = ($r.action -eq 'allow') }
    }
    return $allowed
}

function Get-LibKey($name) {
    if (-not $name) { return $null }
    $parts = $name.Split(':')
    if ($parts.Count -ge 4) { return ($parts[0] + ':' + $parts[1] + ':' + $parts[3]) }
    return ($parts[0] + ':' + $parts[1])
}

$libs = New-Object System.Collections.Generic.List[string]
$seen = @{}
foreach ($lib in @($verJson.libraries) + @($baseJson.libraries)) {
    if ($lib.rules -and -not (Test-Rules $lib.rules)) { continue }
    $name = $lib.name
    $key = Get-LibKey $name
    $p = $null
    if ($lib.downloads -and $lib.downloads.artifact) { $p = $lib.downloads.artifact.path }
    if (-not $p -and $name) {
        $parts = $name.Split(':')
        $group = $parts[0] -replace '\.','/'
        $art = $parts[1]
        $ver = $parts[2]
        if ($parts.Count -ge 4) { $p = "$group/$art/$ver/$art-$ver-$($parts[3]).jar" }
        else { $p = "$group/$art/$ver/$art-$ver.jar" }
    }
    if (-not $p) { continue }
    if ($key -and $seen.ContainsKey($key)) { continue }
    if ($key) { $seen[$key] = $true }
    $libs.Add($p)
}

$cp = New-Object System.Collections.Generic.List[string]
$missing = New-Object System.Collections.Generic.List[string]
foreach ($p in $libs) {
    $full = Join-Path $librariesDir $p
    if (Test-Path $full) { $cp.Add($full) } else { $missing.Add($p) }
}
$cp.Add($clientJar)
$list = @($cp)
for ($i = $list.Count - 1; $i -ge 0; $i--) {
    if (-not (Test-Path $list[$i])) { $missing.Add($list[$i]); $list.RemoveAt($i) }
}
if ($missing.Count -gt 0) {
    Write-Output "WARN missing libraries:"
    $missing | ForEach-Object { Write-Output ("  " + $_) }
}
$cpStr = $list -join ';'

$jvm = New-Object System.Collections.Generic.List[string]
foreach ($a in $baseJson.arguments.jvm) {
    if ($a -is [string]) { $jvm.Add($a) }
    elseif (Test-Rules $a.rules) { foreach ($v in @($a.value)) { $jvm.Add([string]$v) } }
}
foreach ($a in $verJson.arguments.jvm) { $jvm.Add([string]$a) }

$game = New-Object System.Collections.Generic.List[string]
foreach ($a in $baseJson.arguments.game) {
    if ($a -is [string]) { $game.Add($a) }
    elseif (Test-Rules $a.rules) { foreach ($v in @($a.value)) { $game.Add([string]$v) } }
}
foreach ($a in $verJson.arguments.game) { $game.Add([string]$a) }

$map = @{
    '${auth_player_name}' = $UserName
    '${version_name}' = $VersionId
    '${game_directory}' = $verDir
    '${assets_root}' = $assetsDir
    '${assets_index_name}' = $assetIndex
    '${auth_uuid}' = $Uuid
    '${auth_access_token}' = '0'
    '${clientid}' = ''
    '${auth_xuid}' = ''
    '${user_type}' = 'legacy'
    '${version_type}' = 'PCL'
    '${natives_directory}' = $nativesDir
    '${launcher_name}' = 'PCL'
    '${launcher_version}' = '408'
    '${classpath}' = $cpStr
    '${library_directory}' = $librariesDir
    '${classpath_separator}' = ';'
}
function Expand-Placeholders($s) {
    $r = $s
    foreach ($k in $map.Keys) { $r = $r.Replace($k, $map[$k]) }
    return $r
}

$all = New-Object System.Collections.Generic.List[string]
$all.Add("-Xmx${HeapMb}m")
foreach ($a in $jvm) { $all.Add((Expand-Placeholders $a)) }
$all.Add([string]$verJson.mainClass)
foreach ($a in $game) { $all.Add((Expand-Placeholders $a)) }

$argFile = Join-Path $verDir 'launch-args.txt'
$all | Set-Content -Path $argFile -Encoding UTF8

$stdout = Join-Path $verDir 'run-stdout.log'
$stderr = Join-Path $verDir 'run-stderr.log'
if (Test-Path $stdout) { Remove-Item $stdout -Force }
if (Test-Path $stderr) { Remove-Item $stderr -Force }

Write-Output ("classpath entries=" + $list.Count + " args=" + $all.Count + " missing=" + $missing.Count)
$launchArgs = @($all | ForEach-Object { if ($_ -eq '') { '""' } else { $_ } })
$p = Start-Process -FilePath 'java' -ArgumentList $launchArgs -WorkingDirectory $verDir -RedirectStandardOutput $stdout -RedirectStandardError $stderr -PassThru
Write-Output ("started pid=" + $p.Id)
