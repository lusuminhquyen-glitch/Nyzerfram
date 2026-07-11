package com.nyzerfram;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class FramReloadCommand implements CommandExecutor {
    private final NyzerFramPlugin plugin;

    public FramReloadCommand(NyzerFramPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        plugin.reloadConfig();
        plugin.getConfigManager().reloadConfig();
        plugin.getCropManager().loadCropTypes();
        plugin.getCropManager().loadCrops();
        sender.sendMessage(plugin.getCropManager().colorize("&a✅ Đã reload config thành công!"));
        return true;
    }
}
