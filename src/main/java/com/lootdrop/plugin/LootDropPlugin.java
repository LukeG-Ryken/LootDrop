package com.lootdrop.plugin;

import com.lootdrop.plugin.commands.GiveScytheCommand;
import com.lootdrop.plugin.commands.LootDropCommand;
import com.lootdrop.plugin.listeners.ScytheListener;
import com.lootdrop.plugin.managers.LootDropManager;
import org.bukkit.plugin.java.JavaPlugin;

public class LootDropPlugin extends JavaPlugin {

    private static LootDropPlugin instance;
    private LootDropManager lootDropManager;

    @Override
    public void onEnable() {
        instance = this;

        // Save default config
        saveDefaultConfig();

        // Initialize managers
        lootDropManager = new LootDropManager(this);

        // Register commands
        LootDropCommand lootDropCommand = new LootDropCommand(this);
        getCommand("lootdrop").setExecutor(lootDropCommand);
        getCommand("lootdrop").setTabCompleter(lootDropCommand);

        GiveScytheCommand giveScytheCommand = new GiveScytheCommand(this);
        getCommand("givescythe").setExecutor(giveScytheCommand);
        getCommand("givescythe").setTabCompleter(giveScytheCommand);

        // Register listeners
        getServer().getPluginManager().registerEvents(new ScytheListener(this), this);

        getLogger().info("LootDrop plugin enabled! Ready to rain loot.");
    }

    @Override
    public void onDisable() {
        if (lootDropManager != null) {
            lootDropManager.cleanup();
        }
        getLogger().info("LootDrop plugin disabled.");
    }

    public static LootDropPlugin getInstance() {
        return instance;
    }

    public LootDropManager getLootDropManager() {
        return lootDropManager;
    }
}