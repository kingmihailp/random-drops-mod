# Использование: /function player_coords:remove_target
# Снимаем отслеживание со всех игроков
tag @a remove pc_target
tellraw @a ["",{"text":"[Coords] ","color":"gold","bold":true},{"text":"Отслеживание отключено.","color":"red"}]
