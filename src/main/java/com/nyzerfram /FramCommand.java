package com.nyzerfram;

import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class FramCommand implements CommandExecutor {
    private final NyzerFramPlugin plugin;

    public FramCommand(NyzerFramPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cChỉ người chơi mới có thể sử dụng lệnh này!");
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "plant":
                handlePlant(player, args);
                break;
            case "info":
                handleInfo(player);
                break;
            case "list":
                handleList(player);
                break;
            case "give":
                handleGive(player, args);
                break;
            case "help":
            default:
                sendHelp(player);
                break;
        }
        return true;
    }

    private void sendHelp(Player player) {
        player.sendMessage(plugin.getCropManager().colorize("&6&l═══════════════════════════════"));
        player.sendMessage(plugin.getCropManager().colorize("&e&l🌾 &6&lNYZERFRAM &e&l🌾"));
        player.sendMessage(plugin.getCropManager().colorize("&6&l═══════════════════════════════"));
        player.sendMessage(plugin.getCropManager().colorize("&e/fram plant <loại> &7- Trồng cây"));
        player.sendMessage(plugin.getCropManager().colorize("&e/fram info &7- Xem thông tin cây"));
        player.sendMessage(plugin.getCropManager().colorize("&e/fram list &7- Danh sách cây trồng"));
        player.sendMessage(plugin.getCropManager().colorize("&e/fram give <loại> <số lượng> &7- Lấy hạt giống"));
        player.sendMessage(plugin.getCropManager().colorize("&e/fram reload &7- Reload config"));
        player.sendMessage(plugin.getCropManager().colorize("&6&l═══════════════════════════════"));
    }

    private void handlePlant(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(plugin.getCropManager().colorize("&c❌ /fram plant <loại>"));
            return;
        }

        String cropType = args[1];
        CropManager.CropType type = plugin.getCropManager().getCropTypes().get(cropType);
        if (type == null) {
            player.sendMessage(plugin.getCropManager().colorize("&c❌ Không tìm thấy loại cây: " + cropType));
            return;
        }

        // Check if player has seeds
        if (!player.getInventory().contains(type.seedMaterial)) {
            player.sendMessage(plugin.getCropManager().colorize("&c❌ Bạn không có hạt giống!"));
            return;
        }

        player.getInventory().removeItem(new ItemStack(type.seedMaterial, 1));
        plugin.getCropManager().plantCrop(player, type);
    }

    private void handleInfo(Player player) {
        // Show crop info
        player.sendMessage(plugin.getCropManager().colorize("&6&l═══════════════════════════════"));
        player.sendMessage(plugin.getCropManager().colorize("&e&l🌾 &6&lTHÔNG TIN CÂY TRỒNG"));
        player.sendMessage(plugin.getCropManager().colorize("&6&l═══════════════════════════════"));
        
        for (CropManager.CropType type : plugin.getCropManager().getCropTypes().values()) {
            player.sendMessage(plugin.getCropManager().colorize(
                "&f" + type.displayName + " &7- Thời gian: &a" + (type.growthTime / 60) + " phút"
            ));
        }
        player.sendMessage(plugin.getCropManager().colorize("&6&l═══════════════════════════════"));
    }

    private void handleList(Player player) {
        player.sendMessage(plugin.getCropManager().colorize("&6&l═══════════════════════════════"));
        player.sendMessage(plugin.getCropManager().colorize("&e&l📋 &6&lDANH SÁCH CÂY TRỒNG"));
        player.sendMessage(plugin.getCropManager().colorize("&6&l═══════════════════════════════"));
        
        int count = 0;
        for (CropManager.CropData crop : plugin.getCropManager().getCrops().values()) {
            if (crop.planter.equals(player.getUniqueId())) {
                CropManager.CropType type = plugin.getCropManager().getCropTypes().get(crop.cropType);
                if (type != null) {
                    String stage = "🌱";
                    if (crop.growthStage >= 7) stage = "🌾";
                    else if (crop.growthStage >= 4) stage = "🌿";
                    
                    player.sendMessage(plugin.getCropManager().colorize(
                        "&f" + stage + " " + type.displayName + 
                        " &7- Giai đoạn: &a" + (crop.growthStage + 1) + "/8"
                    ));
                    count++;
                }
            }
        }
        
        if (count == 0) {
            player.sendMessage(plugin.getCropManager().colorize("&7Bạn chưa trồng cây nào!"));
        }
        player.sendMessage(plugin.getCropManager().colorize("&6&l═══════════════════════════════"));
    }

    private void handleGive(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(plugin.getCropManager().colorize("&c❌ /fram give <loại> <số lượng>"));
            return;
        }

        String cropType = args[1];
        int amount = args.length > 2 ? Integer.parseInt(args[2]) : 1;

        CropManager.CropType type = plugin.getCropManager().getCropTypes().get(cropType);
        if (type == null) {
            player.sendMessage(plugin.getCropManager().colorize("&c❌ Không tìm thấy loại cây!"));
            return;
        }

        player.getInventory().addItem(new ItemStack(type.seedMaterial, amount));
        player.sendMessage(plugin.getCropManager().colorize(
            "&a✅ Đã nhận &f" + amount + " &ahạt giống " + type.displayName
        ));
    }
}
