package com.randomdrops.listeners;

import com.randomdrops.RandomDropsPlugin;
import com.randomdrops.managers.DropManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class BlockDropListener implements Listener {

    private final RandomDropsPlugin plugin;
    private final DropManager dropManager;

    public BlockDropListener(RandomDropsPlugin plugin) {
        this.plugin = plugin;
        this.dropManager = plugin.getDropManager();
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockDrop(BlockDropItemEvent event) {
        if (!plugin.getConfig().getBoolean("randomize-blocks", true)) return;

        String sourceKey = "BLOCK_" + event.getBlockState().getType().name();
        List<ItemStack> randomDrops = dropManager.rollDrops(sourceKey);

        // Clear original drops
        event.getItems().clear();

        // Add random drops as dropped items in the world
        if (!randomDrops.isEmpty()) {
            org.bukkit.Location loc = event.getBlock().getLocation().add(0.5, 0.5, 0.5);
            for (ItemStack item : randomDrops) {
                event.getBlock().getWorld().dropItemNaturally(loc, item);
            }
        }
    }
}
