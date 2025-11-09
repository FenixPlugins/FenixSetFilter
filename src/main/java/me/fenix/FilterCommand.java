package me.fenix;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class FilterCommand implements CommandExecutor {

    private final Main plugin;
    private final FilterManager filterManager;
    private final ItemManager itemManager;

    public FilterCommand(Main plugin, FilterManager filterManager, ItemManager itemManager) {
        this.plugin = plugin;
        this.filterManager = filterManager;
        this.itemManager = itemManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Эту команду можно использовать только в игре!");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("setfilter.use")) {
            player.sendMessage(ChatColor.RED + "У вас нет прав на использование этой команды!");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.YELLOW + "Использование: /setfilter <предмет> или /setfilter reload");
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            if (player.isOp() || player.hasPermission("setfilter.reload")) {
                Plugin pluginToReload = Bukkit.getPluginManager().getPlugin("SetFilter");

                if (pluginToReload != null) {
                    Bukkit.getPluginManager().disablePlugin(pluginToReload);
                    Bukkit.getPluginManager().enablePlugin(pluginToReload);
                    player.sendMessage(ChatColor.GREEN + "✅ Плагин SetFilter полностью перезагружен!");
                    Bukkit.getConsoleSender().sendMessage(ChatColor.AQUA + "[SetFilter] 🔄 Перезагружен администратором " + player.getName());
                } else {
                    player.sendMessage(ChatColor.RED + "❌ Плагин SetFilter не найден!");
                }
            } else {
                player.sendMessage(ChatColor.RED + "У вас нет прав на /setfilter reload");
            }
            return true;
        }

        String itemName = args[0].toLowerCase();
        Material material = itemManager.getMaterial(itemName);

        if (material == null) {
            player.sendMessage(ChatColor.RED + "❌ Неизвестный предмет: " + itemName);
            return true;
        }

        if (filterManager.toggleFilter(player.getUniqueId(), material)) {
            player.sendMessage(ChatColor.GREEN + "✅ Предмет " + itemManager.getDisplay(itemName) + " добавлен в фильтр.");
        } else {
            player.sendMessage(ChatColor.YELLOW + "❎ Предмет " + itemManager.getDisplay(itemName) + " удалён из фильтра.");
        }

        return true;
    }
}
