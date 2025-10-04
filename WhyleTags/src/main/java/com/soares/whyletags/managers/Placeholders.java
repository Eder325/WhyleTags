package com.soares.whyletags.managers;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class Placeholders extends PlaceholderExpansion {

    private final DatabaseManager databaseManager;
    private final TagManager tagManager;

    public Placeholders(DatabaseManager databaseManager, TagManager tagManager) {
        this.databaseManager = databaseManager;
        this.tagManager = tagManager;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "whyletags";
    }

    @Override
    public @NotNull String getAuthor() {
        return "Eder";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.1";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public boolean canRegister() {
        return true;
    }

    @Override
    public String onPlaceholderRequest(Player player, @NotNull String params) {
        if (player == null) return "";

        String tag = databaseManager.getPlayerTag(player.getUniqueId());
        if (tag == null) return "";

        switch (params.toLowerCase()) {
            case "tag":
                return tag;
            case "prefix":
                return ChatColor.translateAlternateColorCodes('&', tagManager.getTags().getString(tag + ".prefix"));
            case "suffix":
                return ChatColor.translateAlternateColorCodes('&', tagManager.getTags().getString(tag + ".suffix"));
            case "display_name":
                return ChatColor.translateAlternateColorCodes('&', tagManager.getTags().getString(tag + ".display_name"));
            case "position":
                return String.valueOf(tagManager.getTags().getInt(tag + ".position"));
            default:
                return null;
        }
    }
}
