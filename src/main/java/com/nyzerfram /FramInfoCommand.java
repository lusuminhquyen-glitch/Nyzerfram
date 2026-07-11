package com.nyzerfram;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class FramInfoCommand implements CommandExecutor {
    private final NyzerFramPlugin plugin;

    public FramInfoCommand(NyzerFramPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage(plugin.getCropManager().colorize("&6&l═══════════════════════════════"));
        sender.sendMessage(plugin.getCropManager().colorize("&e&l🌾 &6&lNYZERFRAM INFO"));
        sender.sendMessage(plugin.getCropManager().colorize("&6&l═══════════════════════════════"));
        sender.sendMessage(plugin.getCropManager().colorize("&7Plugin: &aNyzerFram v1.0.0"));
        sender.sendMessage(plugin.getCropManager().colorize("&7Tác giả: &aNyzerDev"));
        sender.sendMessage(plugin.getCropManager().colorize("&7Số cây trồng: &a" + plugin.getCropManager().getCropTypes().size()));
        sender.sendMessage(plugin.getCropManager().colorize("&7Đang trồng: &a" + plugin.getCropManager().getCrops().size()));
        sender.sendMessage(plugin.getCropManager().colorize("&6&l═══════════════════════════════"));
        return true;
    }
}
