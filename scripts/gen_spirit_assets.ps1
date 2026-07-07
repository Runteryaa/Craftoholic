Add-Type -AssemblyName System.Drawing

$modelBase = 'src\main\resources\assets\craftoholic\models\item'
$texBase = 'src\main\resources\assets\craftoholic\textures\item'

# Create item models
$models = @('fruit_spirit', 'nether_spirit')
foreach ($m in $models) {
    $path = "$modelBase\$m.json"
    if (-not (Test-Path $path)) {
        $json = '{"parent":"minecraft:item/generated","textures":{"layer0":"craftoholic:item/' + $m + '"}}'
        Set-Content -Encoding UTF8 -Path $path -Value $json
        Write-Output "Created model: $path"
    }
}

# Ensure copper distiller item model exists
$cdPath = "$modelBase\copper_distiller.json"
if (-not (Test-Path $cdPath)) {
    '{"parent":"craftoholic:block/copper_distiller"}' | Set-Content -Encoding UTF8 -Path $cdPath
    Write-Output "Created model: $cdPath"
}

# Create placeholder textures for spirits
$items = @(
    @{ name='fruit_spirit';  r=255; g=200; b=100 },
    @{ name='nether_spirit'; r=200; g=50;  b=50 }
)

foreach ($item in $items) {
    $outPath = "$texBase\$($item.name).png"
    if (Test-Path $outPath) {
        Write-Output "EXISTS: $outPath"
        continue
    }
    $bmp = New-Object System.Drawing.Bitmap(16, 16)
    $gfx = [System.Drawing.Graphics]::FromImage($bmp)
    $bg = [System.Drawing.Color]::FromArgb(255, $item.r, $item.g, $item.b)
    $gfx.Clear($bg)
    $borderColor = [System.Drawing.Color]::FromArgb(255, 60, 20, 10)
    $pen = New-Object System.Drawing.Pen($borderColor, 1)
    $gfx.DrawRectangle($pen, 0, 0, 15, 15)
    $pen.Dispose()
    $gfx.Dispose()
    $bmp.Save($outPath, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
    Write-Output "CREATED texture: $outPath"
}

Write-Output "Spirit assets generated!"
