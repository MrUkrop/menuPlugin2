package com.example.custommenu;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public final class CustomMenuPlugin extends JavaPlugin implements Listener {

    private MenuService menuService;
    private WarpManager warpManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        warpManager = new WarpManager(this);
        menuService = new MenuService(this, warpManager);
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("CustomMenu enabled");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) return true;

        switch (command.getName().toLowerCase()) {
            case "menu" -> menuService.openMainMenu(player);
            case "ah" -> menuService.openAuction(player, 1);
            case "warp" -> {
                if (args.length == 0) { menuService.openWarps(player, 1); return true; }
                Location loc = warpManager.getWarp(args[0]);
                if (loc != null) {
                    player.teleport(loc);
                    player.sendMessage("§aТелепорт на варп '" + args[0] + "'.");
                } else {
                    player.sendMessage("§cВарп не найден.");
                }
            }
            case "setwarp" -> {
                if (player.hasPermission("custommenu.admin")) {
                    if (args.length == 0) {
                        player.sendMessage("§cИспользование: /setwarp <название>");
                    } else {
                        warpManager.setWarp(args[0], player.getLocation());
                        player.sendMessage("§aВарп сохранён.");
                    }
                }
            }
            case "delwarp" -> {
                if (player.hasPermission("custommenu.admin")) {
                    if (args.length == 0) {
                        player.sendMessage("§cИспользование: /delwarp <название>");
                    } else {
                        boolean ok = warpManager.deleteWarp(args[0]);
                        player.sendMessage(ok ? "§aВарп удалён." : "§cВарп не найден.");
                    }
                }
            }
        }
        return true;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof MenuHolder holder)) return;
        if (!(event.getWhoClicked() instanceof Player player)) return;

        event.setCancelled(true);

        int raw = event.getRawSlot();
        if (raw < 0 || raw >= event.getInventory().getSize()) return;

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) return;
        if (!clicked.hasItemMeta() || !clicked.getItemMeta().hasCustomModelData()) return;

        int cmd = clicked.getItemMeta().getCustomModelData();

        if (holder.getType() == MenuType.MAIN) {
            switch (cmd) {
                case 3001 -> menuService.openAuction(player, 1);
                case 3002 -> { /* заглушка */ }
                case 3003 -> menuService.openWarps(player, 1);
            }
            return;
        }

        if (holder.getType() == MenuType.WARPS && cmd == 2000) {
            String name = clicked.getItemMeta().getDisplayName().replace("§b", "");
            Location loc = warpManager.getWarp(name);
            if (loc != null) {
                player.closeInventory();
                player.teleport(loc);
                player.sendMessage("§aТелепорт на варп '" + name + "'.");
            }
            return;
        }

        if (holder.getType() == MenuType.AUCTION || holder.getType() == MenuType.WARPS) {
            switch (cmd) {
                case 1001 -> {
                    if (holder.getType() == MenuType.AUCTION) menuService.openAuction(player, holder.getPage());
                    else menuService.openWarps(player, holder.getPage());
                }
                case 1002 -> {
                    if (holder.getType() == MenuType.AUCTION) player.sendMessage("§eМои предметы (задел)");
                    else menuService.openMainMenu(player);
                }
                case 1003 -> {
                    if (holder.getType() == MenuType.AUCTION) menuService.openAuction(player, Math.max(1, holder.getPage() - 1));
                    else menuService.openWarps(player, Math.max(1, holder.getPage() - 1));
                }
                case 1004 -> {
                    if (holder.getType() == MenuType.AUCTION) menuService.openAuction(player, holder.getPage() + 1);
                    else menuService.openWarps(player, holder.getPage() + 1);
                }
                case 1005 -> { }
            }
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof MenuHolder) {
            event.setCancelled(true);
        }
    }
}
