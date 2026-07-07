Add-Type -AssemblyName System.Drawing

$base = 'C:\Users\runterya\Desktop\craftoholic\src\main\resources\assets\craftoholic\textures\item'

$items = @(
    @{ name='spigot';            r=200; g=160; b=80 },
    @{ name='vinegar';           r=220; g=200; b=150 },
    @{ name='nether_vinegar';    r=180; g=80;  b=200 },
    @{ name='spoiled_sludge';    r=100; g=130; b=70 },
    @{ name='wheat_beer';        r=220; g=180; b=80 },
    @{ name='nether_stout';      r=80;  g=40;  b=120 },
    @{ name='apple_wine';        r=200; g=80;  b=80 },
    @{ name='sweet_berry_wine';  r=180; g=80;  b=140 }
)

foreach ($item in $items) {
    $outPath = "$base\$($item.name).png"
    if (Test-Path $outPath) {
        Write-Output "EXISTS: $outPath"
        continue
    }
    $bmp = New-Object System.Drawing.Bitmap(16, 16)
    $gfx = [System.Drawing.Graphics]::FromImage($bmp)
    $bg = [System.Drawing.Color]::FromArgb(255, $item.r, $item.g, $item.b)
    $gfx.Clear($bg)
    $borderColor = [System.Drawing.Color]::FromArgb(255, 40, 20, 10)
    $pen = New-Object System.Drawing.Pen($borderColor, 1)
    $gfx.DrawRectangle($pen, 0, 0, 15, 15)
    $pen.Dispose()
    $gfx.Dispose()
    $bmp.Save($outPath, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
    Write-Output "CREATED: $outPath"
}

Write-Output "Done!"
