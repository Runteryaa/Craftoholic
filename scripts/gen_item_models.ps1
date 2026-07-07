$items = @('spigot','vinegar','nether_vinegar','spoiled_sludge','wheat_beer','nether_stout','apple_wine','sweet_berry_wine')
$base = 'src\main\resources\assets\craftoholic\models\item'
foreach ($item in $items) {
    $path = "$base\$item.json"
    if (-not (Test-Path $path)) {
        $json = '{"parent":"minecraft:item/generated","textures":{"layer0":"craftoholic:item/' + $item + '"}}'
        Set-Content -Encoding UTF8 -Path $path -Value $json
        Write-Output "Created: $path"
    } else {
        Write-Output "EXISTS: $path"
    }
}
# Aging barrel item model (references minecraft barrel block model)
$agingPath = "$base\aging_barrel.json"
if (-not (Test-Path $agingPath)) {
    '{"parent":"minecraft:block/barrel"}' | Set-Content -Encoding UTF8 -Path $agingPath
    Write-Output "Created: $agingPath"
}
Write-Output "Done!"
