package me.fenix;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;

public class DropListener implements Listener {

    private final FilterManager filterManager;

    public DropListener(FilterManager filterManager) {
        this.filterManager = filterManager;
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if (!(event.getEntity().getKiller() instanceof Player)) return;

        Player player = event.getEntity().getKiller();

        event.getDrops().removeIf(item -> {
            if (item == null) return false;
            return filterManager.isFiltered(player.getUniqueId(), item.getType());
        });
    }
}
