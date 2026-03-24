package com.randomdrops.managers;

import com.randomdrops.RandomDropsPlugin;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.logging.Logger;

public class DropManager {

    private final RandomDropsPlugin plugin;
    private final Logger logger;

    private Random random;
    private long currentSeed;

    // Cached list of all valid droppable materials
    private List<Material> dropPool;

    // Per-source mappings: source key -> list of ItemStack drops
    private final Map<String, List<ItemStack>> dropMappings = new HashMap<>();

    // Rare items that are excluded unless allow-rare-items is true
    private static final Set<Material> RARE_ITEMS = EnumSet.of(
        Material.BEACON,
        Material.NETHER_STAR,
        Material.ELYTRA,
        Material.DRAGON_EGG,
        Material.DRAGON_HEAD,
        Material.ENCHANTED_GOLDEN_APPLE,
        Material.END_CRYSTAL,
        Material.SPAWNER
    );

    public DropManager(RandomDropsPlugin plugin) {
        this.plugin = plugin;
        this.logger = plugin.getLogger();
    }

    public void initialize() {
        buildDropPool();
        initializeSeed();
        dropMappings.clear();
        logger.info("DropManager initialized with seed: " + currentSeed + ", pool size: " + dropPool.size());
    }

    private void initializeSeed() {
        FileConfiguration config = plugin.getConfig();
        String seedStr = config.getString("seed", "");
        if (seedStr == null || seedStr.isEmpty()) {
            currentSeed = new Random().nextLong();
        } else {
            try {
                currentSeed = Long.parseLong(seedStr);
            } catch (NumberFormatException e) {
                currentSeed = seedStr.hashCode();
            }
        }
        random = new Random(currentSeed);
    }

    private void buildDropPool() {
        FileConfiguration config = plugin.getConfig();
        boolean allowRare = config.getBoolean("allow-rare-items", false);

        List<String> excluded = config.getStringList("excluded-materials");
        Set<Material> excludedSet = new HashSet<>();
        for (String name : excluded) {
            try {
                excludedSet.add(Material.valueOf(name.toUpperCase()));
            } catch (IllegalArgumentException e) {
                logger.warning("Unknown material in excluded-materials: " + name);
            }
        }

        dropPool = new ArrayList<>();
        for (Material mat : Material.values()) {
            if (mat.isItem() && !excludedSet.contains(mat)) {
                if (!allowRare && RARE_ITEMS.contains(mat)) continue;
                dropPool.add(mat);
            }
        }
        Collections.sort(dropPool, Comparator.comparing(Enum::name));
    }

    /**
     * Get (or generate) the randomized drops for a given source key.
     * The key is typically "BLOCK_<material>" or "MOB_<entityType>".
     */
    public List<ItemStack> getDrops(String sourceKey) {
        return dropMappings.computeIfAbsent(sourceKey, this::generateDrops);
    }

    private List<ItemStack> generateDrops(String sourceKey) {
        FileConfiguration config = plugin.getConfig();
        int minTypes = config.getInt("min-drop-types", 1);
        int maxTypes = config.getInt("max-drop-types", 3);
        int minAmount = config.getInt("min-item-amount", 1);
        int maxAmount = config.getInt("max-item-amount", 5);

        // Use a deterministic seed per source key so drops are consistent
        Random sourceRandom = new Random(currentSeed ^ sourceKey.hashCode());

        int dropTypes = minTypes + sourceRandom.nextInt(Math.max(1, maxTypes - minTypes + 1));
        List<ItemStack> drops = new ArrayList<>();

        if (dropPool.isEmpty()) return drops;

        for (int i = 0; i < dropTypes; i++) {
            Material mat = dropPool.get(sourceRandom.nextInt(dropPool.size()));
            int amount = minAmount + sourceRandom.nextInt(Math.max(1, maxAmount - minAmount + 1));
            drops.add(new ItemStack(mat, amount));
        }

        if (plugin.getConfig().getBoolean("debug", false)) {
            logger.info("[Debug] Generated drops for " + sourceKey + ": " + drops);
        }

        return drops;
    }

    /**
     * Returns a copy of drops adjusted by drop-chance config.
     * Returns empty list if drop chance roll fails.
     */
    public List<ItemStack> rollDrops(String sourceKey) {
        double dropChance = plugin.getConfig().getDouble("drop-chance", 1.0);
        if (dropChance < 1.0 && random.nextDouble() > dropChance) {
            return Collections.emptyList();
        }
        List<ItemStack> template = getDrops(sourceKey);
        List<ItemStack> result = new ArrayList<>();
        for (ItemStack item : template) {
            result.add(item.clone());
        }
        return result;
    }

    public void reseed(Long newSeed) {
        if (newSeed != null) {
            currentSeed = newSeed;
        } else {
            currentSeed = new Random().nextLong();
        }
        random = new Random(currentSeed);
        dropMappings.clear();
        logger.info("DropManager reseeded with: " + currentSeed);
    }

    public long getCurrentSeed() {
        return currentSeed;
    }

    public int getDropPoolSize() {
        return dropPool != null ? dropPool.size() : 0;
    }

    public int getMappingCount() {
        return dropMappings.size();
    }

    public void reload() {
        plugin.reloadConfig();
        buildDropPool();
        initializeSeed();
        dropMappings.clear();
        logger.info("DropManager reloaded. Seed: " + currentSeed + ", pool size: " + dropPool.size());
    }
}
