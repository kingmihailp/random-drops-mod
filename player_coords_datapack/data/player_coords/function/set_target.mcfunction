# Использование: /function player_coords:set_target {player:"НикИгрока"}
# Снимаем метку со всех, назначаем новому игроку
tag @a remove pc_target
$tag @a[name=$(player)] add pc_target
$tellraw @a ["",{"text":"[Coords] ","color":"gold","bold":true},{"text":"Отслеживается игрок: ","color":"white"},{"text":"$(player)","color":"yellow"}]
