param(
    [Parameter(Mandatory=$false)]
    [string]$DosyaAdi = "OgrenciNo1_OgrenciNo2"
)

# EgeDers Teslim Paketi Oluşturucu (Windows PowerShell)
# Kullanım: powershell -ExecutionPolicy Bypass -File .\scripts\paketle_egeders.ps1 05210000111_05210000222

$Root = Split-Path -Parent $PSScriptRoot
$TempDir = Join-Path $env:TEMP ("BornovaTeslim_" + [guid]::NewGuid().ToString("N"))
$TargetSub = Join-Path $TempDir "BornovaSehirRehberi"
New-Item -ItemType Directory -Path $TargetSub | Out-Null

$Exclude = @(".git", ".gradle", ".idea", "build", "local.properties")
Get-ChildItem -Path $Root -Force | Where-Object { $Exclude -notcontains $_.Name -and $_.Extension -ne ".zip" } | ForEach-Object {
    Copy-Item -Path $_.FullName -Destination $TargetSub -Recurse -Force
}
$AppBuild = Join-Path $TargetSub "app\build"
if (Test-Path $AppBuild) { Remove-Item -Recurse -Force $AppBuild }

$OutZip = Join-Path $Root ($DosyaAdi + ".zip")
if (Test-Path $OutZip) { Remove-Item -Force $OutZip }
Compress-Archive -Path $TargetSub -DestinationPath $OutZip
Remove-Item -Recurse -Force $TempDir

Write-Host "Hazir! EgeDers teslim paketi olusturuldu: $OutZip" -ForegroundColor Green
