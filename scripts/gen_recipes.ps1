$dir = 'src\main\resources\data\craftoholic\recipe'
New-Item -ItemType Directory -Force -Path $dir | Out-Null

$recipes = @{
    'yeast_from_red_mushroom.json' = '{"type":"minecraft:crafting_shapeless","category":"misc","ingredients":[{"item":"minecraft:red_mushroom"},{"item":"minecraft:sugar"}],"result":{"count":1,"id":"craftoholic:yeast"}}'
    'yeast_from_brown_mushroom.json' = '{"type":"minecraft:crafting_shapeless","category":"misc","ingredients":[{"item":"minecraft:brown_mushroom"},{"item":"minecraft:sugar"}],"result":{"count":1,"id":"craftoholic:yeast"}}'
    'nether_yeast_from_crimson_fungus.json' = '{"type":"minecraft:crafting_shapeless","category":"misc","ingredients":[{"item":"minecraft:crimson_fungus"},{"item":"minecraft:sugar"}],"result":{"count":1,"id":"craftoholic:nether_yeast"}}'
    'nether_yeast_from_warped_fungus.json' = '{"type":"minecraft:crafting_shapeless","category":"misc","ingredients":[{"item":"minecraft:warped_fungus"},{"item":"minecraft:sugar"}],"result":{"count":1,"id":"craftoholic:nether_yeast"}}'
    'airlock.json' = '{"type":"minecraft:crafting_shapeless","category":"misc","ingredients":[{"item":"minecraft:glass"},{"item":"minecraft:potion"}],"result":{"count":1,"id":"craftoholic:airlock"}}'
}

foreach ($k in $recipes.Keys) {
    $path = "$dir\$k"
    Set-Content -Encoding UTF8 -Path $path -Value $recipes[$k]
    Write-Output "Created: $path"
}
Write-Output "All JSON recipes updated without spigot!"
