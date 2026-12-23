package com.example.custommenu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class MenuService {

    private final CustomMenuPlugin plugin;
    private final WarpManager warps;
    private final LegacyComponentSerializer legacy = LegacyComponentSerializer.legacySection();

    public MenuService(CustomMenuPlugin plugin, WarpManager warps) {
        this.plugin = plugin;
        this.warps = warps;
    }

    public void openMainMenu(Player player) {
        MenuHolder holder = new MenuHolder(MenuType.MAIN);
        Component title = legacy.deserialize(plugin.getConfig().getString("menu.main-title-glyphs", "\uE000"));
        Inventory inv = Bukkit.createInventory(holder, 27, title);
        holder.setInventory(inv);

        // Прозрачные маркеры на все 27 слотов:
        // 3001 — аукцион (колонки 0-2)
        // 3002 — заглушка (колонки 3-5)
        // 3003 — варпы (колонки 6-8)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int slot = row * 9 + col;
                int cmd = (col <= 2) ? 3001 : (col <= 5) ? 3002 : 3003;
                inv.setItem(slot, marker(cmd));
            }
        }

        player.openInventory(inv);
    }

    public void openAuction(Player player, int page) {
        MenuHolder holder = new MenuHolder(MenuType.AUCTION);
        Component title = legacy.deserialize(plugin.getConfig().getString("menu.ah-title-glyph", "\uE100"));
        Inventory inv = Bukkit.createInventory(holder, 54, title);
        holder.setInventory(inv);
        holder.setPage(Math.max(1, page));
        holder.setTotalPages(1);

        inv.setItem(45, marker(1001)); // refresh
        inv.setItem(46, marker(1002)); // my items
        inv.setItem(47, marker(1003)); // prev
        inv.setItem(49, marker(1005)); // page
        inv.setItem(51, marker(1004)); // next

        player.openInventory(inv);
    }

    public void openWarps(Player player, int page) {
        MenuHolder holder = new MenuHolder(MenuType.WARPS);
        Component title = legacy.deserialize(plugin.getConfig().getString("menu.warps-title-glyph", "\uE110"));
        Inventory inv = Bukkit.createInventory(holder, 54, title);
        holder.setInventory(inv);

        List<String> names = warps.getNames();
        int perPage = plugin.getConfig().getInt("warps.items-per-page", 45);
        int totalPages = Math.max(1, (int) Math.ceil(names.size() / (double) perPage));
        int safePage = Math.max(1, Math.min(page, totalPages));

        holder.setPage(safePage);
        holder.setTotalPages(totalPages);

        int start = (safePage - 1) * perPage;
        int end = Math.min(start + perPage, names.size());

        for (int i = start; i < end; i++) {
            String name = names.get(i);
            ItemStack item = new ItemStack(Material.ENDER_PEARL);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.displayName(Component.text("§b" + name));
                meta.setCustomModelData(2000);
                item.setItemMeta(meta);
            }
            inv.setItem(i - start, item);
        }

        inv.setItem(45, marker(1001)); // refresh
        inv.setItem(46, marker(1002)); // назад
        inv.setItem(47, marker(1003)); // prev
        inv.setItem(49, marker(1005)); // page
        inv.setItem(51, marker(1004)); // next

        player.openInventory(inv);
    }

    public void openDonate(Player player) {
        MenuHolder holder = new MenuHolder(MenuType.DONATE);
        Component title = legacy.deserialize(plugin.getConfig().getString("menu.donate-title-glyph", "\uE120"));
        Inventory inv = Bukkit.createInventory(holder, 27, title);
        holder.setInventory(inv);
        player.openInventory(inv);
    }

    private ItemStack marker(int cmd) {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(cmd);
            meta.displayName(Component.empty());
            item.setItemMeta(meta);
        }
        return item;
    }
}
