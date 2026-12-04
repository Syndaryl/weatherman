# Exports every SVG master in the weather texture folder to a 32x32 PNG with a transparent background.
# Usage: .\export-icons.ps1   (run from the project folder)
$inkscape = 'D:\Program Files\Inkscape\bin\inkscape.com'
$dir = Join-Path $PSScriptRoot 'src\main\resources\assets\weatherman\textures\gui\weather'

Get-ChildItem $dir -Filter *.svg | ForEach-Object {
    $png = [IO.Path]::ChangeExtension($_.FullName, '.png')
    & $inkscape $_.FullName --export-type=png --export-filename=$png `
        --export-width=32 --export-height=32 --export-background-opacity=0
    if ($LASTEXITCODE -ne 0) { throw "Inkscape failed on $($_.Name)" }
    Write-Host "$($_.Name) -> $([IO.Path]::GetFileName($png))"
}
