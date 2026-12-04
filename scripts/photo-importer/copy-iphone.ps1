$ErrorActionPreference = 'Stop'
$out = 'D:\iphone-import\raw\2026'
$logFile = 'D:\iphone-import\copy.log'
$imageExt = @('.jpg', '.jpeg', '.png', '.webp', '.heic', '.heif')

function Log($msg) {
  Add-Content -Path $logFile -Value ((Get-Date -Format 'HH:mm:ss') + ' ' + $msg) -Encoding utf8
}

Log '=== start v2 (size-verify + retry) ==='
$shell = New-Object -ComObject Shell.Application
$pc = $shell.Namespace(17)
$iphone = @($pc.Items()) | Where-Object { $_.Name -match 'Apple iPhone' } | Select-Object -First 1
if (-not $iphone) { Log 'ERROR: iPhone not found'; exit 1 }
$internal = @($iphone.GetFolder.Items()) | Where-Object { $_.Name -match 'Internal Storage' } | Select-Object -First 1
if (-not $internal) { Log 'ERROR: Internal Storage not found'; exit 1 }
$months = @($internal.GetFolder.Items()) | Where-Object { $_.Name -match '^2026\d{2}__$' } | Sort-Object Name

New-Item -ItemType Directory -Force -Path $out | Out-Null

$srcMap = @{}
$total = 0
$sizeKnown = 0
foreach ($m in $months) {
  $imgs = @($m.GetFolder.Items()) | Where-Object {
    -not $_.IsFolder -and $imageExt -contains [IO.Path]::GetExtension($_.Name).ToLower()
  }
  foreach ($f in $imgs) {
    $rel = $m.Name + '/' + $f.Name
    $size = $null
    try { $size = [long]$f.ExtendedProperty('System.Size') } catch {}
    if (-not $size -or $size -le 0) { try { $size = [long]$f.Size } catch {} }
    if ($size -and $size -gt 0) { $sizeKnown += 1 } else { $size = $null }
    $srcMap[$rel] = $size
    $total += 1
  }
}
Log "source images: $total, size known: $sizeKnown"

function QueueMissing() {
  foreach ($m in $months) {
    $target = Join-Path $out $m.Name
    New-Item -ItemType Directory -Force -Path $target | Out-Null
    $dns = $shell.Namespace($target)
    $imgs = @($m.GetFolder.Items()) | Where-Object {
      -not $_.IsFolder -and $imageExt -contains [IO.Path]::GetExtension($_.Name).ToLower()
    }
    foreach ($f in $imgs) {
      $rel = $m.Name + '/' + $f.Name
      $dest = Join-Path $target $f.Name
      $want = $srcMap[$rel]
      $have = Get-Item $dest -ErrorAction SilentlyContinue
      if ($have -and $want -and $have.Length -eq $want) { continue }
      if ($have) { Remove-Item $dest -Force -ErrorAction SilentlyContinue }
      $dns.CopyHere($f, 1556)
    }
  }
}

function WaitComplete() {
  $last = -1
  $stable = 0
  while ($true) {
    Start-Sleep -Seconds 8
    $cur = @(Get-ChildItem $out -Recurse -File -Force -ErrorAction SilentlyContinue).Count
    if ($cur -eq $last) { $stable += 8 } else { $stable = 0; $last = $cur }
    Log "progress $cur/$total"
    if ($cur -ge $total) { return }
    if ($stable -ge 180) { Log 'STALL: no progress for 180s'; return }
  }
}

for ($round = 1; $round -le 3; $round++) {
  QueueMissing
  WaitComplete
  $mismatch = @()
  foreach ($rel in $srcMap.Keys) {
    $dest = Join-Path $out ($rel -replace '/', '\')
    $have = Get-Item $dest -ErrorAction SilentlyContinue
    $want = $srcMap[$rel]
    if (-not $have) { $mismatch += $rel; continue }
    if ($want -and $have.Length -ne $want) { $mismatch += $rel }
  }
  Log "round $round verify: mismatch=$($mismatch.Count)"
  if ($mismatch.Count -eq 0) { break }
  foreach ($rel in $mismatch) {
    Log "  recopy: $rel"
    Remove-Item (Join-Path $out ($rel -replace '/', '\')) -Force -ErrorAction SilentlyContinue
  }
}
Log '=== end ==='
