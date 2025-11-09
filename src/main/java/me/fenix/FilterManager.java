package me.fenix;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class FilterManager {

    private final JavaPlugin plugin;
    private final Map<UUID, Set<Material>> playerFilters = new HashMap<>();
    private File file;
    private FileConfiguration config;

    public FilterManager(JavaPlugin plugin) {
        this.plugin = plugin;
        loadFilters();
        startAutoSave();
    }

    // 🔁 Добавление/удаление предмета из фильтра
    public boolean toggleFilter(UUID uuid, Material material) {
        playerFilters.putIfAbsent(uuid, new HashSet<>());
        Set<Material> filters = playerFilters.get(uuid);
        boolean added;

        if (filters.contains(material)) {
            filters.remove(material);
            added = false;
        } else {
            filters.add(material);
            added = true;
        }

        saveFilters();
        return added;
    }

    // ✅ Проверка — фильтруется ли предмет
    public boolean isFiltered(UUID uuid, Material material) {
        return playerFilters.containsKey(uuid) && playerFilters.get(uuid).contains(material);
    }

    // 📂 Загрузка фильтров из файла
    public void loadFilters() {
        file = new File(plugin.getDataFolder(), "filters.yml");
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        config = YamlConfiguration.loadConfiguration(file);
        playerFilters.clear();

        for (String uuidStr : config.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(uuidStr);
                List<String> list = config.getStringList(uuidStr);
                Set<Material> materials = new HashSet<>();

                for (String name : list) {
                    Material mat = Material.matchMaterial(name);
                    if (mat != null) {
                        materials.add(mat);
                    }
                }

                playerFilters.put(uuid, materials);
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("[SetFilter] Ошибка при чтении UUID: " + uuidStr);
            }
        }

        plugin.getLogger().info("[SetFilter] 🔁 Загружено фильтров игроков: " + playerFilters.size());
    }

    // 💾 Сохранение фильтров в файл
    public void saveFilters() {
        for (UUID uuid : playerFilters.keySet()) {
            Set<Material> set = playerFilters.get(uuid);
            List<String> list = new ArrayList<>();
            for (Material mat : set) {
                list.add(mat.name());
            }
            config.set(uuid.toString(), list);
        }

        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ⏱ Автосохранение каждые 5 минут
    private void startAutoSave() {
        plugin.getServer().getScheduler().runTaskTimerAsynchronously(plugin, this::saveFilters, 6000L, 6000L);
    }
}
