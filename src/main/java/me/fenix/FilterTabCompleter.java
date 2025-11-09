package me.fenix;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FilterTabCompleter implements TabCompleter {

    private final ItemManager itemManager;

    public FilterTabCompleter(ItemManager itemManager) {
        this.itemManager = itemManager;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (!(sender instanceof Player)) return null;

        List<String> list = new ArrayList<>();
        if (args.length == 1) {
            String entered = args[0].toLowerCase(Locale.ROOT);
            for (String name : itemManager.getAllNames()) {
                if (name.startsWith(entered)) {
                    String display = itemManager.getDisplay(name);
                    list.add(display);
                }
            }
        }
        return list;
    }
}
