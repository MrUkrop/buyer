package com.example.buyer.gui;

import com.example.buyer.config.BuyerConfig;
import com.example.buyer.config.CategoryConfig;
import com.example.buyer.config.ItemConfig;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ItemMenu {
    private static final int PAGE_SIZE = 45;

    public static void open(Player player, BuyerConfig config, CategoryConfig category, int page) {
        List<ItemConfig> all = new ArrayList<>(category.getItems().values());
        all.sort(Comparator.comparingDouble(ItemConfig::getPrice));

        int totalPages = Math.max(1, (int) Math.ceil(all.size() / (double) PAGE_SIZE));
        page = Math.max(0, Math.min(page, totalPages - 1));

        String title = config.getItemTitle().replace("%category%", category.getTitle())
                + " §7(" + (page + 1) + "/" + totalPages + ")";
        BuyerHolder holder = new BuyerHolder(BuyerHolder.Type.ITEM, category.getId());
        holder.setPage(page);
        Inventory inv = Bukkit.createInventory(holder, config.getItemSize(), title);
        holder.setInventory(inv);

        int start = page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, all.size());

        for (int i = start; i < end; i++) {
            ItemConfig item = all.get(i);
            ItemStack stack = new ItemStack(item.getMaterial());
            ItemMeta meta = stack.getItemMeta();
            meta.setDisplayName(item.getDisplayName());
            meta.setLore(List.of(
                    "§7Цена продажи: §e" + item.getPrice() + " монет",
                    "§7Нажмите, чтобы продать всё"
            ));
            stack.setItemMeta(meta);
            inv.setItem(i - start, stack);
        }

        if (page > 0) inv.setItem(config.getPrevSlot(), createButton(Material.ARROW, "§aПредыдущая страница"));
        if (page < totalPages - 1) inv.setItem(config.getNextSlot(), createButton(Material.ARROW, "§aСледующая страница"));
        inv.setItem(config.getBackSlot(), createButton(Material.BARRIER, "§cНазад к категориям"));
        inv.setItem(config.getPageInfoSlot(), createButton(Material.PAPER, "§7Страница " + (page + 1) + "/" + totalPages));

        player.openInventory(inv);
    }

    public static ItemStack createButton(Material mat, String name) {
        ItemStack stack = new ItemStack(mat);
        ItemMeta meta = stack.getItemMeta();
        meta.setDisplayName(name);
        stack.setItemMeta(meta);
        return stack;
    }
}
