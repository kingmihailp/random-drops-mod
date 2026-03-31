package com.randomdrops.tracker;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;

public class PlayerTracker {

    private static final long INTERVAL_TICKS = 2400L; // 2 минуты

    private final JavaPlugin plugin;
    private final Map<String, BukkitTask> tasks = new HashMap<>();
    private final Map<String, String> tracked = new HashMap<>();

    public PlayerTracker(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void setTracked(String worldName, String playerName) {
        BukkitTask existing = tasks.remove(worldName);
        if (existing != null) existing.cancel();

        tracked.put(worldName, playerName);

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            World world = Bukkit.getWorld(worldName);
            if (world == null) return;

            Player target = Bukkit.getPlayerExact(playerName);

            if (target == null || !target.getWorld().equals(world)) {
                Component msg = Component.text("[Coords] ", NamedTextColor.GOLD)
                    .append(Component.text("Игрок ", NamedTextColor.WHITE))
                    .append(Component.text(playerName, NamedTextColor.YELLOW))
                    .append(Component.text(" сейчас не в этом мире.", NamedTextColor.RED));
                world.getPlayers().forEach(p -> p.sendMessage(msg));
                return;
            }

            int x = target.getLocation().getBlockX();
            int y = target.getLocation().getBlockY();
            int z = target.getLocation().getBlockZ();

            Component msg = Component.text("[Coords] ", NamedTextColor.GOLD)
                .append(Component.text(playerName, NamedTextColor.YELLOW))
                .append(Component.text(" — X: ", NamedTextColor.WHITE))
                .append(Component.text(String.valueOf(x), NamedTextColor.AQUA))
                .append(Component.text(", Y: ", NamedTextColor.WHITE))
                .append(Component.text(String.valueOf(y), NamedTextColor.AQUA))
                .append(Component.text(", Z: ", NamedTextColor.WHITE))
                .append(Component.text(String.valueOf(z), NamedTextColor.AQUA));

            world.getPlayers().forEach(p -> p.sendMessage(msg));
        }, INTERVAL_TICKS, INTERVAL_TICKS);

        tasks.put(worldName, task);
    }

    public void stopTracking(String worldName) {
        BukkitTask task = tasks.remove(worldName);
        if (task != null) task.cancel();
        tracked.remove(worldName);
    }

    public String getTracked(String worldName) {
        return tracked.get(worldName);
    }

    public void stopAll() {
        tasks.values().forEach(BukkitTask::cancel);
        tasks.clear();
        tracked.clear();
    }
}
