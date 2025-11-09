package me.fenix;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class ItemManager {

    private final JavaPlugin plugin;
    private final Map<String, ItemData> items = new HashMap<>();
    private File itemsFile;
    private FileConfiguration itemsConfig;

    public ItemManager(JavaPlugin plugin) {
        this.plugin = plugin;
        loadItems();
    }

    public void loadItems() {
        itemsFile = new File(plugin.getDataFolder(), "items.yml");
        if (!itemsFile.exists()) {
            plugin.saveResource("items.yml", false);
        }

        itemsConfig = YamlConfiguration.loadConfiguration(itemsFile);
        items.clear();

        if (!itemsConfig.contains("items")) {
            plugin.getLogger().warning("[SetFilter] ⚠️ Файл items.yml пуст или отсутствует секция 'items'.");
            return;
        }

        for (String key : itemsConfig.getConfigurationSection("items").getKeys(false)) {
            String matName = itemsConfig.getString("items." + key + ".material");
            String display = itemsConfig.getString("items." + key + ".display", key);

            Material material = Material.matchMaterial(matName != null ? matName.toUpperCase() : "");
            if (material == null) {
                plugin.getLogger().warning("[SetFilter] Неверный материал в items.yml: " + key + " (" + matName + ")");
                continue;
            }

            items.put(key, new ItemData(material, display));
        }

        plugin.getLogger().info("[SetFilter] ✅ Загружено предметов: " + items.size());
    }

    public void reloadItems() {
        loadItems();
    }

    public Set<String> getAllNames() {
        return items.keySet();
    }

    public Material getMaterial(String key) {
        ItemData data = items.get(key);
        return data != null ? data.material() : null;
    }

    public String getDisplay(String key) {
        ItemData data = items.get(key);
        return data != null ? data.display() : key;
    }

    public void saveItems() {
        try {
            itemsConfig.save(itemsFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private record ItemData(Material material, String display) {}
}
