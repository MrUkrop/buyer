package com.example.shop.gui;

import com.example.shop.config.ShopConfig;
import com.example.shop.config.CategoryConfig;
import com.example.shop.config.ItemConfig;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SearchMenu {
    private static final int PAGE_SIZE = 45;

    public static void open(Player player, ShopConfig config, String query, int page) {
        List<Match> matches = new ArrayList<>();
        String lower = query.toLowerCase();

        for (CategoryConfig cat : config.getCategories().values()) {
            for (ItemConfig item : cat.getItems().values()) {
                String name = item.getDisplayName().toLowerCase();
                String mat = item.getMaterial().name().toLowerCase();
                if (name.contains(lower) || mat.contains(lower)) {
                    matches.add(new Match(item, cat.getId()));
                }
            }
        }

        matches.sort(Comparator.comparingDouble(m -> m.item.getPrice()));

        int totalPages = Math.max(1, (int) Math.ceil(matches.size() / (double) PAGE_SIZE));
        page = Math.max(0, Math.min(page, totalPages - 1));

        String title = "§8Поиск: " + query + " §7(" + (page + 1) + "/" + totalPages + ")";
        ShopHolder holder = new ShopHolder(ShopHolder.Type.SEARCH, null, query);
        holder.setPage(page);
        Inventory inv = Bukkit.createInventory(holder, 54, title);
        holder.setInventory(inv);

        int start = page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, matches.size());

        for (int i = start; i < end; i++) {
            Match match = matches.get(i);
            ItemStack stack = new ItemStack(match.item.getMaterial());
            ItemMeta meta = stack.getItemMeta();
            meta.setDisplayName(match.item.getDisplayName());
            meta.setLore(List.of(
                    "§7Цена: §e" + match.item.getPrice() + " монет",
                    "§7Категория: §f" + match.categoryId,
                    "§7Нажмите, чтобы продать всё"
            ));
            stack.setItemMeta(meta);
            inv.setItem(i - start, stack);
        }

        if (page > 0) inv.setItem(45, ItemMenu.createButton(Material.ARROW, "§aПредыдущая страница"));
        if (page < totalPages - 1) inv.setItem(48, ItemMenu.createButton(Material.ARROW, "§aСледующая страница"));
        inv.setItem(49, ItemMenu.createButton(Material.BARRIER, "§cНазад к категориям"));
        inv.setItem(53, ItemMenu.createButton(Material.PAPER, "§7Страница " + (page + 1) + "/" + totalPages));

        player.openInventory(inv);
    }

    public record Match(ItemConfig item, String categoryId) {}
}
