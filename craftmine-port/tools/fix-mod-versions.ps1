param(
    [string]$ModsDir = 'D:\MineCraft\.minecraft\versions\neoforge-0.25w14craftmine.5-beta\mods',
    [string]$MinecraftVersion = '[25w14craftmine,)',
    [string]$NeoForgeVersion = '[0.25w14craftmine.5-beta,)'
)

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
Add-Type -AssemblyName System.IO.Compression

function Update-TomlText([string]$text, [string]$mcRange, [string]$nfRange) {
    $lines = $text -split '\r?\n'
    $out = New-Object System.Collections.Generic.List[string]
    $inDeps = $false
    $depMod = ''
    foreach ($line in $lines) {
        $trim = $line.Trim()
        if ($trim -match '^\[\[dependencies\.[^\]]+\]\]') {
            $inDeps = $true; $depMod = ''
        } elseif ($trim -match '^\[' -and $trim -notmatch '^\[\[dependencies\.') {
            $inDeps = $false; $depMod = ''
        }
        if ($inDeps) {
            if ($trim -match '^modId\s*=\s*"([^"]+)"') {
                $depMod = $Matches[1]
                if ($depMod -eq 'forge') {
                    $line = $line -replace 'modId(\s*=\s*)"forge"', 'modId$1"neoforge"'
                    $depMod = 'neoforge'
                }
            } elseif ($trim -match '^versionRange\s*=') {
                if ($depMod -eq 'minecraft') {
                    $line = '    versionRange="' + $mcRange + '"'
                } elseif ($depMod -eq 'neoforge') {
                    $line = '    versionRange="' + $nfRange + '"'
                }
            } elseif ($trim -match '^mandatory\s*=\s*(true|false)') {
                $mand = $Matches[1]
                $newType = if ($mand -eq 'true') { 'required' } else { 'optional' }
                $line = $line -replace 'mandatory(\s*=\s*)(true|false)', ('type$1"' + $newType + '"')
            }
        }
        $out.Add($line)
    }
    return ($out -join "`n")
}

$jars = Get-ChildItem $ModsDir -Filter *.jar
foreach ($jar in $jars) {
    $src = [System.IO.Compression.ZipFile]::OpenRead($jar.FullName)
    $tomlEntry = $null
    foreach ($e in $src.Entries) {
        if ($e.FullName -ieq 'META-INF/neoforge.mods.toml' -or $e.FullName -ieq 'META-INF/mods.toml') {
            $tomlEntry = $e; break
        }
    }
    if (-not $tomlEntry) { Write-Output ("SKIP (no toml): " + $jar.Name); $src.Dispose(); continue }
    $sr = New-Object System.IO.StreamReader($tomlEntry.Open())
    $oldText = $sr.ReadToEnd()
    $sr.Close()
    $newText = Update-TomlText $oldText $MinecraftVersion $NeoForgeVersion
    $changed = ($newText -ne $oldText)
    Write-Output ("{0}  toml={1}  changed={2}" -f $jar.Name, $tomlEntry.FullName, $changed)
    if (-not $changed) { $src.Dispose(); continue }
    $newBytes = [System.Text.Encoding]::UTF8.GetBytes($newText)

    $tmp = $jar.FullName + '.tmp'
    if (Test-Path $tmp) { Remove-Item $tmp -Force }
    $dst = [System.IO.Compression.ZipFile]::Open($tmp, [System.IO.Compression.ZipArchiveMode]::Create)
    foreach ($e in $src.Entries) {
        $ne = $dst.CreateEntry($e.FullName, [System.IO.Compression.CompressionLevel]::Optimal)
        $ne.LastWriteTime = $e.LastWriteTime
        $inStream = $e.Open()
        $outStream = $ne.Open()
        if ($e.FullName -ieq $tomlEntry.FullName) {
            $outStream.Write($newBytes, 0, $newBytes.Length)
        } else {
            $inStream.CopyTo($outStream)
        }
        $outStream.Close(); $inStream.Close()
    }
    $dst.Dispose(); $src.Dispose()
    Move-Item -Force $tmp $jar.FullName
}
Write-Output 'DONE'