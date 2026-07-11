package com.nyzerfram;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class CropListener implements Listener {
    private final NyzerFramPlugin plugin;

    public CropListener(NyzerFramPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        // Check if block is a crop
        for (CropManager.CropData crop : plugin.getCropManager().getCrops().values()) {
            if (crop.location.equals(block.getLocation())) {
                event.setCancelled(true);
                plugin.getCropManager().harvestCrop(event.getPlayer(), block);
                return;
            }
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        // Prevent placing blocks on crop positions
        Block block = event.getBlock();
        for (CropManager.CropData crop : plugin.getCropManager().getCrops().values()) {
            if (crop.location.equals(block.getLocation())) {
                event.setCancelled(true);
                event.getPlayer().sendMessage(plugin.getCropManager().colorize("&c❌ Đã có cây ở đây!"));
                return;
            }
        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        // Handle crop interaction (right-click to check growth)
        if (event.getClickedBlock() == null) return;
        
        Block block = event.getClickedBlock();
        for (CropManager.CropData crop : plugin.getCropManager().getCrops().values()) {
            if (crop.location.equals(block.getLocation())) {
                CropManager.CropType type = plugin.getCropManager().getCropTypes().get(crop.cropType);
                if (type == null) continue;
                
                long elapsed = System.currentTimeMillis() - crop.plantedTime;
                long maxTime = type.growthTime * 1000L;
                int percent = (int) ((elapsed * 100) / maxTime);
                if (percent > 100) percent = 100;
                
                String stage = "🌱";
                if (crop.growthStage >= 7) stage = "🌾";
                else if (crop.growthStage >= 4) stage = "🌿";
                
                event.getPlayer().sendMessage(plugin.getCropManager().colorize(
                    "&6📊 " + type.displayName + " &7- &a" + percent + "% &7(" + stage + ")"
                ));
                return;
            }
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        // Auto-save when player quits
        plugin.getCropManager().saveAllCrops();
    }
}
