package com.soares.whyletags.managers;

import com.soares.whyletags.Main;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.permissions.PermissionAttachment;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Permissions implements Listener {

    private final Main plugin;
    private final DatabaseManager databaseManager;
    private final TagManager tagManager;
    private final Map<UUID, PermissionAttachment> attachments = new HashMap<>();

    public Permissions(Main plugin, DatabaseManager databaseManager, TagManager tagManager) {
        this.plugin = plugin;
        this.databaseManager = databaseManager;
        this.tagManager = tagManager;
    }

    public void applyPermissions(Player player, List<String> permissions) {
        clearPermissions(player);

        if (permissions == null || permissions.isEmpty()) {
            return;
        }
        PermissionAttachment attachment = player.addAttachment(plugin);
        for (String perm : permissions) {
            attachment.setPermission(perm.toLowerCase(), true);
        }

        attachments.put(player.getUniqueId(), attachment);
    }

    private void clearPermissions(Player player) {
        PermissionAttachment old = attachments.remove(player.getUniqueId());
        if (old != null) {
            player.removeAttachment(old);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        String equippedTag = databaseManager.getPlayerTag(event.getPlayer().getUniqueId());
        if (equippedTag == null) {
            return;
        }

        List<String> extraPerms = tagManager.getTags().getStringList(equippedTag + ".extra_permissions");
        if (extraPerms == null || extraPerms.isEmpty()) {
            return;
        }

        applyPermissions(event.getPlayer(), extraPerms);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        clearPermissions(event.getPlayer());
    }
}
