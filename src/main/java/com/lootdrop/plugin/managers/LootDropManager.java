package com.lootdrop.plugin.managers;

import com.lootdrop.plugin.LootDropPlugin;
import com.lootdrop.plugin.items.CustomItems;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.Firework;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

/**
 * Handles spawning, populating and cleaning up loot drop chests.
 */
public class LootDropManager {

    private final LootDropPlugin plugin;
    private final List<Location> activeChests = new ArrayList<>();
    private final List<BukkitTask> activeTasks = new ArrayList<>();

    public LootDropManager(LootDropPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Starts a full loot-drop sequence at the given location:
     *  1. Broadcasts announcement.
     *  2. Launches fireworks for announce-delay seconds.
     *  3. Places and fills the chest.
     *  4. Removes the chest after chest-lifetime seconds.
     */
    public void startLootDrop(Location loc) {
        // Broadcast
        String rawMsg = plugin.getConfig().getString("lootdrop.broadcast-message",
                "&c&l⚔ LOOT DROP &r&7— A loot crate has fallen at &e{location}&7!");
        String coords = loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ();
        Component broadcast = LegacyComponentSerializer.legacyAmpersand()
                .deserialize(rawMsg.replace("{location}", coords));
        Bukkit.broadcast(broadcast);

        int announceDelay = plugin.getConfig().getInt("lootdrop.announce-delay", 10);
        int chestLifetime = plugin.getConfig().getInt("lootdrop.chest-lifetime", 120);

        // Firework loop during announce window
        BukkitTask[] selfRef = new BukkitTask[1];
        int[] ticks = {0};
        int maxTicks = announceDelay * 20;

        BukkitTask preTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (ticks[0] % 40 == 0) spawnFirework(loc);
            ticks[0] += 5;
        }, 0L, 5L);
        activeTasks.add(preTask);

        // After announce delay: place chest and schedule removal
        BukkitTask placeTask = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            preTask.cancel();
            placeChest(loc);
            BukkitTask removeTask = Bukkit.getScheduler().runTaskLater(plugin,
                    () -> removeChest(loc), (long) chestLifetime * 20);
            activeTasks.add(removeTask);
        }, (long) announceDelay * 20);
        activeTasks.add(placeTask);
    }

    // ── Chest ────────────────────────────────────────────────────────────────

    private void placeChest(Location loc) {
        Block block = loc.getBlock();
        block.setType(Material.CHEST);
        activeChests.add(loc.clone());

        if (block.getState() instanceof Chest chest) {
            populateChest(chest.getInventory());
        }

        loc.getWorld().spawnParticle(Particle.FLAME,
                loc.clone().add(0.5, 1, 0.5), 60, 0.4, 0.4, 0.4, 0.05);
        loc.getWorld().playSound(loc, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1f, 0.8f);
    }

    private void populateChest(Inventory inv) {
        double scytheChance = plugin.getConfig().getDouble("lootdrop.scythe-chance", 0.15);
        Random rng = new Random();

        inv.setItem(0,  new ItemStack(Material.GOLDEN_APPLE, 3));
        inv.setItem(1,  CustomItems.createBloodApple());
        inv.setItem(2,  CustomItems.createSoulTotem());
        inv.setItem(3,  CustomItems.createInfernalChestplate());
        inv.setItem(4,  CustomItems.createHellBow(plugin));
        inv.setItem(9,  new ItemStack(Material.GOLDEN_APPLE, 5));
        inv.setItem(10, new ItemStack(Material.ENDER_PEARL, 4));
        inv.setItem(11, new ItemStack(Material.EXPERIENCE_BOTTLE, 8));
        inv.setItem(12, new ItemStack(Material.DIAMOND, 6));
        inv.setItem(13, new ItemStack(Material.NETHERITE_INGOT, 2));

        if (rng.nextDouble() < scytheChance) {
            inv.setItem(22, CustomItems.createInfernalScythe(plugin));
        }
    }

    private void removeChest(Location loc) {
        Block block = loc.getBlock();
        if (block.getType() == Material.CHEST) {
            block.setType(Material.AIR);
            loc.getWorld().spawnParticle(Particle.SMOKE,
                    loc.clone().add(0.5, 0.5, 0.5), 30, 0.3, 0.3, 0.3, 0.02);
        }
        activeChests.remove(loc);
    }

    // ── Firework ─────────────────────────────────────────────────────────────

    private void spawnFirework(Location loc) {
        Firework fw = loc.getWorld().spawn(loc.clone().add(0, 1, 0), Firework.class);
        FireworkMeta meta = fw.getFireworkMeta();
        meta.addEffect(FireworkEffect.builder()
                .with(FireworkEffect.Type.BURST)
                .withColor(Color.RED, Color.ORANGE)
                .withFade(Color.YELLOW)
                .withFlicker()
                .build());
        meta.setPower(1);
        fw.setFireworkMeta(meta);
        Bukkit.getScheduler().runTaskLater(plugin, fw::detonate, 2L);
    }

    // ── Cleanup ──────────────────────────────────────────────────────────────

    public void cleanup() {
        activeTasks.forEach(BukkitTask::cancel);
        activeTasks.clear();
        new ArrayList<>(activeChests).forEach(this::removeChest);
    }
}