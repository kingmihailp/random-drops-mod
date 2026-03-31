# Получаем целые координаты (множитель 1 = без дробей)
execute as @a[tag=pc_target] at @s store result score @s pc_x run data get entity @s Pos[0] 1
execute as @a[tag=pc_target] at @s store result score @s pc_y run data get entity @s Pos[1] 1
execute as @a[tag=pc_target] at @s store result score @s pc_z run data get entity @s Pos[2] 1

# Отправляем в чат всем игрокам
execute as @a[tag=pc_target] run tellraw @a ["",{"text":"[Coords] ","color":"gold","bold":true},{"selector":"@s","color":"yellow"},{"text":" \u2014 X: ","color":"white"},{"score":{"name":"@s","objective":"pc_x"},"color":"aqua"},{"text":", Y: ","color":"white"},{"score":{"name":"@s","objective":"pc_y"},"color":"aqua"},{"text":", Z: ","color":"white"},{"score":{"name":"@s","objective":"pc_z"},"color":"aqua"}]

# Перепланируем следующий запуск через 2 минуты (2400 тиков)
schedule function player_coords:tick 2400t replace
