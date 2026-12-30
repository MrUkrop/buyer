package com.example.shop.gui;

import com.example.shop.config.ShopConfig;
import com.example.shop.config.CategoryConfig;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class CategoryMenu {
    public static void open(Player player, ShopConfig config) {
        ShopHolder holder = new ShopHolder(ShopHolder.Type.CATEGORY, null);
        Inventory inv = Bukkit.createInventory(holder, config.getCategorySize(), config.getCategoryTitle());
        holder.setInventory(inv);

        for (CategoryConfig cat : config.getCategories().values()) {
            ItemStack icon = new ItemStack(cat.getIcon());
            ItemMeta meta = icon.getItemMeta();
            meta.setDisplayName(cat.getDisplayName());
            meta.setLore(List.of("§7Нажмите, чтобы открыть"));
            icon.setItemMeta(meta);
            inv.setItem(cat.getSlot(), icon);
        }

        player.openInventory(inv);
    }
}
