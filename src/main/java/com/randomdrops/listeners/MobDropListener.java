package com.randomdrops.listeners;

import com.randomdrops.RandomDropsPlugin;
import com.randomdrops.managers.DropManager;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class MobDropListener implements Listener {

    private final RandomDropsPlugin plugin;
    private final DropManager dropManager;

    public MobDropListener(RandomDropsPlugin plugin) {
        this.plugin = plugin;
        this.dropManager = plugin.getDropManager();
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityDeath(EntityDeathEvent event) {
        EntityType type = event.getEntityType();

        // Handle player drops separately based on config
        if (type == EntityType.PLAYER) {
            if (!plugin.getConfig().getBoolean("randomize-player-drops", false)) return;
            handlePlayerDrop(event);
            return;
        }

        if (!plugin.getConfig().getBoolean("randomize-mobs", true)) return;

        String sourceKey = "MOB_" + type.name();
        List<ItemStack> randomDrops = dropManager.rollDrops(sourceKey);

        // Replace original drops
        event.getDrops().clear();
        event.setDroppedExp(0);
        event.getDrops().addAll(randomDrops);
    }

    private void handlePlayerDrop(EntityDeathEvent event) {
        // For players: randomize what they drop (not their inventory, just extra drops)
        String sourceKey = "MOB_PLAYER";
        List<ItemStack> randomDrops = dropManager.rollDrops(sourceKey);

        event.getDrops().clear();
        event.getDrops().addAll(randomDrops);
    }
}
