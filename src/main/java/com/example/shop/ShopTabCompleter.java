package com.example.shop;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.List;

public class ShopTabCompleter implements TabCompleter {
    private final Shop plugin;

    public ShopTabCompleter(Shop plugin) {
        this.plugin = plugin;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> suggestions = new ArrayList<>();
        if (args.length == 1) {
            suggestions.add("search");
            if (sender.hasPermission("buyer.admin")) suggestions.add("reload");
        } else if (args.length == 2 && args[0].equalsIgnoreCase("search")) {
            String partial = args[1].toLowerCase();
            plugin.getShopConfig().getCategories().values().forEach(cat ->
                cat.getItems().values().forEach(item -> {
                    String name = item.getDisplayName().replaceAll("§[0-9a-fk-or]", "");
                    if (name.toLowerCase().contains(partial)) {
                        suggestions.add(name);
                    }
                })
            );
        }
        return suggestions;
    }
}
