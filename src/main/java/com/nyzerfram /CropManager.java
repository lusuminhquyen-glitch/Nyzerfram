package com.nyzerfram;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class CropManager {
    private final NyzerFramPlugin plugin;
    private final Map<String, CropData> crops = new ConcurrentHashMap<>();
    private final Map<String, CropType> cropTypes = new HashMap<>();
    private final Random random = new Random();
    private int taskId;

    public CropManager(NyzerFramPlugin plugin) {
        this.plugin = plugin;
        loadCropTypes();
        loadCrops();
        startGrowthTask();
    }

    public void loadCropTypes() {
        cropTypes.clear();
        ConfigurationSection crops = plugin.getConfig().getConfigurationSection("crops");
        if (crops == null) return;

        for (String key : crops.getKeys(false)) {
            ConfigurationSection section = crops.getConfigurationSection(key);
            if (section == null) continue;

            String seed = section.getString("seed", "WHEAT_SEEDS");
            Material seedMat = Material.getMaterial(seed);
            if (seedMat == null) continue;

            String crop = section.getString("crop", "WHEAT");
            Material cropMat = Material.getMaterial(crop);
            if (cropMat == null) continue;

            String displayName = section.getString("display-name", "&a" + key);
            List<String> lore = section.getStringList("lore");
            int growthTime = section.getInt("growth-time", 300);
            int harvestAmount = section.getInt("harvest-amount", 1);
            double growthSpeed = section.getDouble("growth-speed", 1.0);
            
            String[] stages = section.getString("stages", "0,1,2,3,4,5,6,7").split(",");
            
            Map<Integer, String> stageMaterials = new HashMap<>();
            for (int i = 0; i < stages.length; i++) {
                stageMaterials.put(i, stages[i].trim());
            }

            cropTypes.put(key, new CropType(
                key, seedMat, cropMat, displayName, lore,
                growthTime, harvestAmount, growthSpeed, stageMaterials
            ));
        }
        
        plugin.getLogger().info("&a📦 Đã tải " + cropTypes.size() + " loại cây trồng!");
    }

    public void loadCrops() {
        crops.clear();
        // Load từ file data
        ConfigurationSection data = plugin.getConfig().getConfigurationSection("crop-data");
        if (data == null) return;

        for (String key : data.getKeys(false)) {
            ConfigurationSection section = data.getConfigurationSection(key);
            if (section == null) continue;

            String world = section.getString("world");
            double x = section.getDouble("x");
            double y = section.getDouble("y");
            double z = section.getDouble("z");
            String cropType = section.getString("crop-type");
            int growthStage = section.getInt("growth-stage", 0);
            long plantedTime = section.getLong("planted-time", System.currentTimeMillis());
            UUID planter = UUID.fromString(section.getString("planter", "00000000-0000-0000-0000-000000000000"));

            Location loc = new Location(
                Bukkit.getWorld(world),
                x, y, z
            );

            CropData crop = new CropData(
                loc, cropType, growthStage, plantedTime, planter
            );
            crops.put(key, crop);
        }
    }

    public void saveAllCrops() {
        // Lưu vào config
        for (Map.Entry<String, CropData> entry : crops.entrySet()) {
            String key = entry.getKey();
            CropData crop = entry.getValue();
            // Lưu logic...
        }
    }

    private void startGrowthTask() {
        taskId = new BukkitRunnable() {
            @Override
            public void run() {
                for (CropData crop : crops.values()) {
                    growCrop(crop);
                }
            }
        }.runTaskTimer(plugin, 0, 20).getTaskId(); // Mỗi giây
    }

    private void growCrop(CropData crop) {
        CropType type = cropTypes.get(crop.cropType);
        if (type == null) return;

        long elapsed = System.currentTimeMillis() - crop.plantedTime;
        long maxTime = type.growthTime * 1000L;
        
        if (elapsed >= maxTime) {
            if (crop.growthStage < 7) {
                crop.growthStage = 7;
                updateBlock(crop);
            }
            return;
        }

        int newStage = (int) (elapsed / (maxTime / 7));
        if (newStage > crop.growthStage) {
            crop.growthStage = newStage;
            updateBlock(crop);
        }
    }

    private void updateBlock(CropData crop) {
        CropType type = cropTypes.get(crop.cropType);
        if (type == null) return;

        Block block = crop.location.getBlock();
        String stageMat = type.stageMaterials.get(crop.growthStage);
        if (stageMat == null) return;

        Material mat = Material.getMaterial(stageMat);
        if (mat == null) return;

        block.setType(mat);
    }

    public void plantCrop(Player player, CropType type) {
        Location loc = player.getLocation().add(0, 0, 0);
        Block block = loc.getBlock();
        
        if (block.getType() != Material.AIR && block.getType() != Material.WATER) {
            player.sendMessage(colorize("&c❌ Không thể trồng ở đây!"));
            return;
        }

        String id = UUID.randomUUID().toString();
        CropData crop = new CropData(
            loc, type.id, 0, System.currentTimeMillis(), player.getUniqueId()
        );
        crops.put(id, crop);
        
        block.setType(type.seedMaterial);
        player.sendMessage(colorize("&a✅ Đã trồng &f" + type.displayName + "&a!"));
    }

    public void harvestCrop(Player player, Block block) {
        String id = findCropId(block);
        if (id == null) {
            player.sendMessage(colorize("&c❌ Đây không phải cây trồng!"));
            return;
        }

        CropData crop = crops.get(id);
        if (crop == null) return;

        CropType type = cropTypes.get(crop.cropType);
        if (type == null) return;

        if (crop.growthStage < 7) {
            player.sendMessage(colorize("&c❌ Cây chưa trưởng thành!"));
            return;
        }

        int amount = type.harvestAmount + random.nextInt(3);
        ItemStack harvest = new ItemStack(type.cropMaterial, amount);
        player.getInventory().addItem(harvest);

        // Drop seeds
        ItemStack seeds = new ItemStack(type.seedMaterial, random.nextInt(2) + 1);
        player.getInventory().addItem(seeds);

        crops.remove(id);
        block.setType(Material.AIR);
        
        player.sendMessage(colorize("&a✅ Thu hoạch thành công! &f+" + amount + " " + type.displayName));
    }

    private String findCropId(Block block) {
        for (Map.Entry<String, CropData> entry : crops.entrySet()) {
            if (entry.getValue().location.equals(block.getLocation())) {
                return entry.getKey();
            }
        }
        return null;
    }

    public String colorize(String message) {
        if (message == null) return "";
        return org.bukkit.ChatColor.translateAlternateColorCodes('&', message);
    }

    public Map<String, CropData> getCrops() {
        return crops;
    }

    public Map<String, CropType> getCropTypes() {
        return cropTypes;
    }

    public static class CropData {
        public final Location location;
        public final String cropType;
        public int growthStage;
        public final long plantedTime;
        public final UUID planter;

        public CropData(Location location, String cropType, int growthStage, long plantedTime, UUID planter) {
            this.location = location;
            this.cropType = cropType;
            this.growthStage = growthStage;
            this.plantedTime = plantedTime;
            this.planter = planter;
        }
    }

    public static class CropType {
        public final String id;
        public final Material seedMaterial;
        public final Material cropMaterial;
        public final String displayName;
        public final List<String> lore;
        public final int growthTime;
        public final int harvestAmount;
        public final double growthSpeed;
        public final Map<Integer, String> stageMaterials;

        public CropType(String id, Material seedMaterial, Material cropMaterial,
                       String displayName, List<String> lore, int growthTime,
                       int harvestAmount, double growthSpeed, Map<Integer, String> stageMaterials) {
            this.id = id;
            this.seedMaterial = seedMaterial;
            this.cropMaterial = cropMaterial;
            this.displayName = displayName;
            this.lore = lore;
            this.growthTime = growthTime;
            this.harvestAmount = harvestAmount;
            this.growthSpeed = growthSpeed;
            this.stageMaterials = stageMaterials;
        }
    }
}
