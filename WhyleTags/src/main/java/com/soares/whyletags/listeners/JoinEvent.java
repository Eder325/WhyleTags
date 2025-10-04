package com.soares.whyletags.listeners;

import com.soares.whyletags.managers.DatabaseManager;
import com.soares.whyletags.managers.TagManager;
import com.soares.whyletags.team.TeamPackets;
import com.soares.whyletags.utils.MojangUtils;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.UUID;

public class JoinEvent implements Listener {

    private final DatabaseManager databaseManager;
    private final TagManager tagManager;

    public JoinEvent(DatabaseManager databaseManager, TagManager tagManager) {
        this.databaseManager = databaseManager;
        this.tagManager = tagManager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
            TeamPackets.sendAllTags(event.getPlayer());

            String playerTag = databaseManager.getPlayerTag(event.getPlayer().getUniqueId());

            if (playerTag != null && tagManager.getTags().contains(playerTag)) {
                applyTag(event.getPlayer(), playerTag);
                return;
            }

            int bestPosition = Integer.MAX_VALUE;
                for (String tag : tagManager.getTags().getKeys(false)) {
                    String perm = tagManager.getTags().getString(tag + ".permission");
                    int position = tagManager.getTags().getInt(tag + ".position");

                    if (perm == null || perm.isEmpty() || event.getPlayer().hasPermission(perm)) {
                        if (position < bestPosition) {
                            bestPosition = position;
                            playerTag = tag;
                        }
                    }
                }

                if (playerTag != null) {
                    applyTag(event.getPlayer(), playerTag);
                    databaseManager.setPlayerTag(event.getPlayer().getUniqueId(), playerTag);
                }

    }

    private void applyTag(Player player, String tag) {
        String prefix = ChatColor.translateAlternateColorCodes('&', tagManager.getTags().getString(tag + ".prefix"));
        String suffix = ChatColor.translateAlternateColorCodes('&', tagManager.getTags().getString(tag + ".suffix"));
        int position = tagManager.getTags().getInt(tag + ".position");
        TeamPackets.sendTag(player, prefix, suffix, position);
    }
}