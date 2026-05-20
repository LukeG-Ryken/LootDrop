package com.lootdrop.plugin.listeners;

import com.lootdrop.plugin.LootDropPlugin;
import com.lootdrop.plugin.items.CustomItems;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

/**
 * Sets the hit entity on fire when the attacker holds an Infernal Scythe.
 */
public class ScytheListener implements Listener {

    private final LootDropPlugin plugin;

    public ScytheListener(LootDropPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onScytheHit(EntityDamageByEntityEvent event) {
        // Attacker must be a player
        if (!(event.getDamager() instanceof Player attacker)) return;
        // Victim must be a living entity
        if (!(event.getEntity() instanceof LivingEntity victim)) return;

        ItemStack held = attacker.getInventory().getItemInMainHand();
        if (!CustomItems.isInfernalScythe(held, plugin)) return;

        int fireSeconds = plugin.getConfig().getInt("scythe.fire-seconds", 5);
        victim.setFireTicks(fireSeconds * 20); // convert seconds → ticks
    }
}