package com.example.buyer;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.List;

public class BuyerTabCompleter implements TabCompleter {
    private final BuyerPlugin plugin;

    public BuyerTabCompleter(BuyerPlugin plugin) {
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
            plugin.getBuyerConfig().getCategories().values().forEach(cat ->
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
