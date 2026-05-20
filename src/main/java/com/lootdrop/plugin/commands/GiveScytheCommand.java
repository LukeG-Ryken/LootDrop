package com.lootdrop.plugin.commands;

import com.lootdrop.plugin.LootDropPlugin;
import com.lootdrop.plugin.items.CustomItems;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.stream.Collectors;

/**
 * /givescythe [player]
 * Gives the Infernal Scythe to the sender or a named player.
 */
public class GiveScytheCommand implements CommandExecutor, TabCompleter {

    private final LootDropPlugin plugin;

    public GiveScytheCommand(LootDropPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Player recipient;

        if (args.length >= 1) {
            recipient = Bukkit.getPlayerExact(args[0]);
            if (recipient == null) {
                sender.sendMessage(Component.text("Player not found: " + args[0])
                        .color(NamedTextColor.RED));
                return true;
            }
        } else {
            if (!(sender instanceof Player senderPlayer)) {
                sender.sendMessage(Component.text("Specify a player when using from console.")
                        .color(NamedTextColor.RED));
                return true;
            }
            recipient = senderPlayer;
        }

        recipient.getInventory().addItem(CustomItems.createInfernalScythe(plugin));
        recipient.sendMessage(Component.text("You received the ⚔ Infernal Scythe!")
                .color(NamedTextColor.DARK_RED));

        if (!sender.equals(recipient)) {
            sender.sendMessage(Component.text("Gave Infernal Scythe to " + recipient.getName() + ".")
                    .color(NamedTextColor.GREEN));
        }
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