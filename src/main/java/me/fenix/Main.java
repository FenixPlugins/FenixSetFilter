package me.fenix;

import org.bukkit.plugin.java.JavaPlugin;

public class Main extends JavaPlugin {

    private FilterManager filterManager;
    private ItemManager itemManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        filterManager = new FilterManager(this);
        itemManager = new ItemManager(this);

        FilterCommand commandExecutor = new FilterCommand(this, filterManager, itemManager);
        getCommand("setfilter").setExecutor(commandExecutor);
        getCommand("setfilter").setTabCompleter(new FilterTabCompleter(itemManager));

        getServer().getPluginManager().registerEvents(new DropListener(filterManager), this);

        printBanner();
    }

    @Override
    public void onDisable() {
        if (filterManager != null) {
            filterManager.saveFilters();
        }
        getLogger().info("⛔ SetFilter выключен. Все фильтры сохранены.");
    }

    private void printBanner() {
        String banner =
                "\n" +
                        "§b███████╗███████╗████████╗███████╗██╗     ██╗███████╗██████╗ \n" +
                        "§b██╔════╝██╔════╝╚══██╔══╝██╔════╝██║     ██║██╔════╝██╔══██╗\n" +
                        "§b███████╗█████╗     ██║   █████╗  ██║     ██║█████╗  ██████╔╝\n" +
                        "§b╚════██║██╔══╝     ██║   ██╔══╝  ██║     ██║██╔══╝  ██╔══██╗\n" +
                        "§b███████║███████╗   ██║   ███████╗███████╗██║███████╗██║  ██║\n" +
                        "§b╚══════╝╚══════╝   ╚═╝   ╚══════╝╚══════╝╚═╝╚══════╝╚═╝  ╚═╝\n" +
                        "§7-------------------------------------------------------------\n" +
                        "§fСделано: §aFenix__\n" +
                        "§fTelegram: §b@no_informati0ns\n" +
                        "§fДля: §dNestorLands\n" +
                        "§7-------------------------------------------------------------\n";
        getServer().getConsoleSender().sendMessage(banner);
    }
}
