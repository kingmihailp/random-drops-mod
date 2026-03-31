package com.randomdrops;

import com.randomdrops.commands.SetTrackedPlayerCommand;
import com.randomdrops.listeners.BlockDropListener;
import com.randomdrops.listeners.MobDropListener;
import com.randomdrops.managers.DropManager;
import com.randomdrops.tracker.PlayerTracker;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class RandomDropsPlugin extends JavaPlugin {

    private DropManager dropManager;
    private PlayerTracker playerTracker;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        dropManager = new DropManager(this);
        dropManager.initialize();

        playerTracker = new PlayerTracker(this);

        getServer().getPluginManager().registerEvents(new BlockDropListener(this), this);
        getServer().getPluginManager().registerEvents(new MobDropListener(this), this);

        SetTrackedPlayerCommand trackedCmd = new SetTrackedPlayerCommand(playerTracker);
        getCommand("settrackedplayer").setExecutor(trackedCmd);
        getCommand("settrackedplayer").setTabCompleter(trackedCmd);

        getLogger().info("RandomDrops enabled! All mob and block drops are now randomized.");
    }

    @Override
    public void onDisable() {
        if (playerTracker != null) playerTracker.stopAll();
        getLogger().info("RandomDrops disabled.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("randomdrops")) return false;

        if (!sender.hasPermission("randomdrops.admin")) {
            sender.sendMessage(Component.text("You don't have permission to use this command.", NamedTextColor.RED));
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                dropManager.reload();
                sender.sendMessage(Component.text("[RandomDrops] Config reloaded and drop tables regenerated.", NamedTextColor.GREEN));
            }
            case "reseed" -> {
                Long newSeed = null;
                if (args.length >= 2) {
                    try {
                        newSeed = Long.parseLong(args[1]);
                    } catch (NumberFormatException e) {
                        sender.sendMessage(Component.text("[RandomDrops] Invalid seed. Must be a number.", NamedTextColor.RED));
                        return true;
                    }
                }
                dropManager.reseed(newSeed);
                sender.sendMessage(Component.text(
                    "[RandomDrops] Reseeded! New seed: " + dropManager.getCurrentSeed(),
                    NamedTextColor.GREEN
                ));
            }
            case "info" -> {
                sender.sendMessage(Component.text("=== RandomDrops Info ===", NamedTextColor.GOLD));
                sender.sendMessage(Component.text("Seed: " + dropManager.getCurrentSeed(), NamedTextColor.YELLOW));
                sender.sendMessage(Component.text("Drop pool size: " + dropManager.getDropPoolSize() + " items", NamedTextColor.YELLOW));
                sender.sendMessage(Component.text("Cached mappings: " + dropManager.getMappingCount(), NamedTextColor.YELLOW));
                sender.sendMessage(Component.text("Block randomization: " + getConfig().getBoolean("randomize-blocks"), NamedTextColor.YELLOW));
                sender.sendMessage(Component.text("Mob randomization: " + getConfig().getBoolean("randomize-mobs"), NamedTextColor.YELLOW));
            }
            default -> sendHelp(sender);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("reload", "reseed", "info").stream()
                .filter(s -> s.startsWith(args[0].toLowerCase()))
                .toList();
        }
        return List.of();
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(Component.text("=== RandomDrops Commands ===", NamedTextColor.GOLD));
        sender.sendMessage(Component.text("/rd reload", NamedTextColor.YELLOW)
            .append(Component.text(" - Reload config and regenerate drop tables", NamedTextColor.WHITE)));
        sender.sendMessage(Component.text("/rd reseed [seed]", NamedTextColor.YELLOW)
            .append(Component.text(" - Reseed with optional number (random if not specified)", NamedTextColor.WHITE)));
        sender.sendMessage(Component.text("/rd info", NamedTextColor.YELLOW)
            .append(Component.text(" - Show current plugin info", NamedTextColor.WHITE)));
    }

    public DropManager getDropManager() {
        return dropManager;
    }
}
