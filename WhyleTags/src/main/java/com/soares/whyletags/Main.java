package com.soares.whyletags;

import com.soares.whyletags.commands.TagCommand;
import com.soares.whyletags.listeners.InventoryEvent;
import com.soares.whyletags.listeners.JoinEvent;
import com.soares.whyletags.listeners.LuckpermsEvent;
import com.soares.whyletags.managers.*;
import com.soares.whyletags.utils.Reflection;
import com.zaxxer.hikari.HikariDataSource;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import com.soares.whyletags.metrics.Metrics;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class Main extends JavaPlugin {

    private DatabaseManager databaseManager;
    private TagManager tagManager;
    private MessageManager messageManager;
    private FileConfiguration config;
    private Permissions permissions;

    @Override
    public void onEnable() {
        Reflection.loadUtils();
        createConfig();
        messageManager = new MessageManager(this);
        databaseManager = new DatabaseManager(this);
        Metrics metrics = new Metrics(this, 27314);
        tagManager = new TagManager(this, messageManager);
        permissions = new Permissions(this, databaseManager, tagManager);
        databaseManager.connect();

        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            new Placeholders(databaseManager, tagManager).register();
            System.out.println("WhyleTags - Expansões ativadas");
        }

        getCommand("tag").setExecutor(new TagCommand(tagManager, databaseManager, this, messageManager, permissions));
        getServer().getPluginManager().registerEvents(new JoinEvent(databaseManager, tagManager), this);
        getServer().getPluginManager().registerEvents(new InventoryEvent(this, tagManager), this);
        getServer().getPluginManager().registerEvents(permissions, this);
        getLogger().info("WhyleTags ativado");
    }

    @Override
    public void onDisable() {
        databaseManager.close();
        getLogger().info("Finalizando");
    }

    public void createConfig() {
        try {
            File configFile = new File(getDataFolder(), "config.yml");
            if (!configFile.exists()){
                saveResource("config.yml", false);
            }

            config = YamlConfiguration.loadConfiguration(configFile);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public FileConfiguration getConfig() {
        return config;
    }
}