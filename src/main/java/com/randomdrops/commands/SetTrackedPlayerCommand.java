package com.randomdrops.commands;

import com.randomdrops.tracker.PlayerTracker;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;

public class SetTrackedPlayerCommand implements CommandExecutor, TabCompleter {

    private final PlayerTracker tracker;

    public SetTrackedPlayerCommand(PlayerTracker tracker) {
        this.tracker = tracker;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("randomdrops.admin")) {
            sender.sendMessage(Component.text("У вас нет прав для этой команды.", NamedTextColor.RED));
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(Component.text("Использование: /settrackedplayer <мир> <ник>", NamedTextColor.RED));
            return true;
        }

        String worldName = args[0];
        String playerName = args[1];

        if (Bukkit.getWorld(worldName) == null) {
            sender.sendMessage(Component.text("Мир «" + worldName + "» не найден или не загружен.", NamedTextColor.RED));
            return true;
        }

        tracker.setTracked(worldName, playerName);

        sender.sendMessage(
            Component.text("[Coords] ", NamedTextColor.GOLD)
                .append(Component.text("Теперь отслеживается ", NamedTextColor.WHITE))
                .append(Component.text(playerName, NamedTextColor.YELLOW))
                .append(Component.text(" в мире ", NamedTextColor.WHITE))
                .append(Component.text(worldName, NamedTextColor.GREEN))
                .append(Component.text(". Координаты будут отправляться каждые 2 минуты.", NamedTextColor.WHITE))
        );
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Bukkit.getWorlds().stream()
                .map(w -> w.getName())
                .filter(n -> n.toLowerCase().startsWith(args[0].toLowerCase()))
                .toList();
        }
        if (args.length == 2) {
            return Bukkit.getOnlinePlayers().stream()
                .map(Player::getName)
                .filter(n -> n.toLowerCase().startsWith(args[1].toLowerCase()))
                .toList();
        }
        return List.of();
    }
}
