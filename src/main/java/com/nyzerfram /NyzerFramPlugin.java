package com.nyzerfram;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class NyzerFramPlugin extends JavaPlugin {
    private static NyzerFramPlugin instance;
    private CropManager cropManager;
    private ConfigManager configManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        
        configManager = new ConfigManager(this);
        cropManager = new CropManager(this);
        
        getCommand("fram").setExecutor(new FramCommand(this));
        getCommand("framreload").setExecutor(new FramReloadCommand(this));
        getCommand("framinfo").setExecutor(new FramInfoCommand(this));
        
        Bukkit.getPluginManager().registerEvents(new CropListener(this), this);
        
        getLogger().info("&a&l🌾 NyzerFram đã được kích hoạt!");
    }

    @Override
    public void onDisable() {
        if (cropManager != null) {
            cropManager.saveAllCrops();
        }
        getLogger().info("&c&l🌾 NyzerFram đã được tắt!");
    }

    public static NyzerFramPlugin getInstance() {
        return instance;
    }

    public CropManager getCropManager() {
        return cropManager;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }
}
