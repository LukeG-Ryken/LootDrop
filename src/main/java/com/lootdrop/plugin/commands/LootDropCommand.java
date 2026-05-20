package com.lootdrop.plugin.commands;

import com.lootdrop.plugin.LootDropPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.stream.Collectors;

/**
 * /lootdrop [player]
 * Spawns a loot drop at the sender's feet, or at a named player's feet.
 */
public class LootDropCommand implements CommandExecutor, TabCompleter {

    private final LootDropPlugin plugin;

    public LootDropCommand(LootDropPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Location target;

        if (args.length >= 1) {
            // Drop at named player
            Player targetPlayer = Bukkit.getPlayerExact(args[0]);
            if (targetPlayer == null) {
                sender.sendMessage(Component.text("Player not found: " + args[0])
                        .color(NamedTextColor.RED));
                return true;
            }
            target = targetPlayer.getLocation();
        } else {
            // Drop at sender
            if (!(sender instanceof Player senderPlayer)) {
                sender.sendMessage(Component.text("Specify a player when using from console.")
                        .color(NamedTextColor.RED));
                return true;
            }
            target = senderPlayer.getLocation();
        }

        plugin.getLootDropManager().startLootDrop(target);
        sender.sendMessage(Component.text("Loot drop triggered at " +
                        target.getBlockX() + ", " + target.getBlockY() + ", " + target.getBlockZ() + "!")
                .color(NamedTextColor.GREEN));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command,
                                      String label, String[] args) {
        if (args.length == 1) {
            String partial = args[0].toLowerCase();
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase().startsWith(partial))
                    .collect(Collectors.toList());
        }
        return List.of();
    }
}