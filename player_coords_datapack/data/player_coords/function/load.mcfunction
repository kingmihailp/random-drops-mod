# Инициализация при загрузке мира/перезагрузке датапака
scoreboard objectives add pc_x dummy
scoreboard objectives add pc_y dummy
scoreboard objectives add pc_z dummy

# Запускаем цикл отправки координат (replace — не дублировать при /reload)
schedule function player_coords:tick 2400t replace
