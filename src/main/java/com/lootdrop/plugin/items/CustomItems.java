package com.lootdrop.plugin.items;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

/**
 * Factory for all custom LootDrop items.
 * Items are identified by a PersistentDataContainer tag so they survive restarts.
 */
public class CustomItems {

    public static final String SCYTHE_KEY = "infernal_scythe";

    // ── Infernal Scythe ──────────────────────────────────────────────────────

    /**
     * Netherite sword dressed up as a scythe.
     * Fire-on-hit behaviour is handled by ScytheListener.
     */
    public static ItemStack createInfernalScythe(JavaPlugin plugin) {
        ItemStack scythe = new ItemStack(Material.NETHERITE_SWORD);
        ItemMeta meta = scythe.getItemMeta();

        meta.displayName(
                Component.text("⚔ Infernal Scythe")
                        .color(NamedTextColor.DARK_RED)
                        .decorate(TextDecoration.BOLD)
                        .decoration(TextDecoration.ITALIC, false)
        );

        meta.lore(List.of(
                Component.empty(),
                Component.text("Forged in the depths of the Nether,")
                        .color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                Component.text("this blade scorches the soul of any")
                        .color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                Component.text("who dares stand against its bearer.")
                        .color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                Component.empty(),
                Component.text("✦ Sets enemies ablaze on hit")
                        .color(NamedTextColor.RED).decoration(TextDecoration.ITALIC, false),
                Component.text("✦ Unbreakable")
                        .color(NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false)
        ));

        meta.addEnchant(Enchantment.SHARPNESS, 5, true);
        meta.addEnchant(Enchantment.FIRE_ASPECT, 2, true);
        meta.addEnchant(Enchantment.LOOTING, 3, true);
        meta.addEnchant(Enchantment.UNBREAKING, 10, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.setUnbreakable(true);

        NamespacedKey key = new NamespacedKey(plugin, SCYTHE_KEY);
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);

        scythe.setItemMeta(meta);
        return scythe;
    }

    // ── Extra loot pool items ────────────────────────────────────────────────

    public static ItemStack createBloodApple() {
        ItemStack apple = new ItemStack(Material.ENCHANTED_GOLDEN_APPLE);
        ItemMeta meta = apple.getItemMeta();
        meta.displayName(Component.text("Blood Apple")
                .color(NamedTextColor.DARK_RED).decorate(TextDecoration.BOLD)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(Component.text("Restores vitality and grants brief godhood.")
                .color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)));
        apple.setItemMeta(meta);
        return apple;
    }

    public static ItemStack createHellBow(JavaPlugin plugin) {
        ItemStack bow = new ItemStack(Material.BOW);
        ItemMeta meta = bow.getItemMeta();
        meta.displayName(Component.text("Hellfire Bow")
                .color(NamedTextColor.GOLD).decorate(TextDecoration.BOLD)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.text("Arrows fly fast, arrows fly true —")
                        .color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                Component.text("each one dipped in eternal flame.")
                        .color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)
        ));
        meta.addEnchant(Enchantment.POWER, 5, true);
        meta.addEnchant(Enchantment.FLAME, 1, true);
        meta.addEnchant(Enchantment.PUNCH, 2, true);
        meta.addEnchant(Enchantment.INFINITY, 1, true);
        meta.setUnbreakable(true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        NamespacedKey key = new NamespacedKey(plugin, "hellfire_bow");
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        bow.setItemMeta(meta);
        return bow;
    }

    public static ItemStack createSoulTotem() {
        ItemStack totem = new ItemStack(Material.TOTEM_OF_UNDYING);
        ItemMeta meta = totem.getItemMeta();
        meta.displayName(Component.text("Soul Totem")
                .color(NamedTextColor.YELLOW).decorate(TextDecoration.BOLD)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(Component.text("Clings to life even as death reaches out.")
                .color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)));
        totem.setItemMeta(meta);
        return totem;
    }

    public static ItemStack createInfernalChestplate() {
        ItemStack chest = new ItemStack(Material.NETHERITE_CHESTPLATE);
        ItemMeta meta = chest.getItemMeta();
        meta.displayName(Component.text("Infernal Breastplate")
                .color(NamedTextColor.DARK_RED).decorate(TextDecoration.BOLD)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(Component.text("Cooled lava poured into the mold of a warrior.")
                .color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)));
        meta.addEnchant(Enchantment.PROTECTION, 4, true);
        meta.addEnchant(Enchantment.FIRE_PROTECTION, 4, true);
        meta.addEnchant(Enchantment.UNBREAKING, 3, true);
        meta.addEnchant(Enchantment.MENDING, 1, true);
        meta.setUnbreakable(true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        chest.setItemMeta(meta);
        return chest;
    }

    // ── Helper ───────────────────────────────────────────────────────────────

    public static boolean isInfernalScythe(ItemStack item, JavaPlugin plugin) {
        if (item == null || !item.hasItemMeta()) return false;
        NamespacedKey key = new NamespacedKey(plugin, SCYTHE_KEY);
        return item.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }
}