package com.soares.whyletags.managers;

import com.soares.whyletags.Main;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

public class MessageManager {

    private final Main plugin;
    private FileConfiguration message;

    public MessageManager(Main plugin) {
        this.plugin = plugin;

        try {
            String file = plugin.getConfig().getString("language");
            saveResource("messages/pt.yml");
            saveResource("messages/en.yml");

            File msFile = new File(plugin.getDataFolder(), "messages/" + file + ".yml");
            message = YamlConfiguration.loadConfiguration(msFile);
        } catch (DebugException e) {
            e.printStackTrace();
        }
    }

    private void saveResource(String resource) {
        File file = new File(plugin.getDataFolder(), resource);
        if (!file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }
        if (!file.exists()) {
            plugin.saveResource(resource, false);
        }
    }

    public String getString(String s) {
        String valor = message.getString(s);
        return ChatColor.translateAlternateColorCodes('&', valor);
    }
}
