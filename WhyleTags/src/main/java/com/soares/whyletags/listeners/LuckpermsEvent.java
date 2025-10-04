package com.soares.whyletags.listeners;

import com.soares.whyletags.Main;
import com.soares.whyletags.managers.DatabaseManager;
import com.soares.whyletags.managers.TagManager;
import com.soares.whyletags.team.TeamPackets;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.event.node.NodeAddEvent;
import net.luckperms.api.event.node.NodeRemoveEvent;
import net.luckperms.api.event.user.UserDataRecalculateEvent;
import net.luckperms.api.model.user.User;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class LuckpermsEvent {

    private final LuckPerms luckPerms;
    private final Main plugin;
    private final TagManager tagManager;
    private final DatabaseManager databaseManager;

    public LuckpermsEvent(LuckPerms luckPerms, Main plugin, TagManager tagManager, DatabaseManager databaseManager) {
        this.luckPerms = luckPerms;
        this.plugin = plugin;
        this.tagManager = tagManager;
        this.databaseManager = databaseManager;
    }

    public void registerEvent() {
        luckPerms.getEventBus().subscribe(plugin, NodeAddEvent.class, event -> {
            if (!(event.getTarget() instanceof User)) return;

            User user = (User) event.getTarget();
            handleTag(user);
        });

        luckPerms.getEventBus().subscribe(plugin, NodeRemoveEvent.class, event -> {
            if (!(event.getTarget() instanceof User)) return;

            User user = (User) event.getTarget();
            handleTag(user);
        });
    }


    private void handleTag(User user) {
        String bestTag = null;
        int bestPosition = Integer.MAX_VALUE;

        for (String tag : tagManager.getTags().getKeys(false)) {
            String perm = tagManager.getTags().getString(tag + ".permission");
            int position = tagManager.getTags().getInt(tag + ".position");

            if (perm == null || perm.isEmpty() || user.getCachedData().getPermissionData().checkPermission(perm).asBoolean()) {
                if (position < bestPosition) {
                    bestPosition = position;
                    bestTag = tag;
                }
            }
        }

        if (bestTag == null) {
            return;
        }

        Player player = Bukkit.getPlayer(user.getUniqueId());
        if (player == null) {
            return;
        }
        String prefix = ChatColor.translateAlternateColorCodes('&', tagManager.getTags().getString(bestTag + ".prefix"));
        String suffix = ChatColor.translateAlternateColorCodes('&', tagManager.getTags().getString(bestTag + ".suffix"));
        int pos = tagManager.getTags().getInt(bestTag + ".position");
        TeamPackets.sendTag(player, prefix, suffix, pos);
        databaseManager.setPlayerTag(player.getUniqueId(), bestTag);
    }
}
