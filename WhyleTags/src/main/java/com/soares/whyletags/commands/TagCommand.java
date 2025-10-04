package com.soares.whyletags.commands;

import com.soares.whyletags.Main;
import com.soares.whyletags.managers.DatabaseManager;
import com.soares.whyletags.managers.MessageManager;
import com.soares.whyletags.managers.Permissions;
import com.soares.whyletags.managers.TagManager;
import com.soares.whyletags.team.TeamPackets;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class TagCommand implements CommandExecutor {

    private final TagManager tagManager;
    private final DatabaseManager databaseManager;
    private final Main plugin;
    private final MessageManager messageManager;
    private final Permissions permissions;

    public TagCommand(TagManager tagManager, DatabaseManager databaseManager, Main plugin, MessageManager messageManager, Permissions permissions) {
        this.tagManager = tagManager;
        this.databaseManager = databaseManager;
        this.plugin = plugin;
        this.messageManager = messageManager;
        this.permissions = permissions;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String s, String[] args) {
        if (!(sender instanceof Player)) {
            String commandNotPlayer = messageManager.getString("command_not_player");
            if (!commandNotPlayer.isEmpty()) {
                sender.sendMessage(commandNotPlayer);
            }
             return false;
        }

        Player player = (Player) sender;

        String permission = plugin.getConfig().getString("tag_permission");
        if (permission != null && !permission.isEmpty() && !player.hasPermission(permission)) {
            String commandNoPerm = messageManager.getString("command_no_perm");
            if (commandNoPerm != null && !commandNoPerm.isEmpty()) {
                player.sendMessage(commandNoPerm);
            }
            return false;
        }

        if (args.length == 0) {
            if (plugin.getConfig().getBoolean("tags_inventory.enable")) {
                tagManager.sendInventoryTags(player, 1);
            } else {
                tagManager.sendChatTags(player);
            }
            return true;
        }

        if (args.length > 1) {
            String wrong = messageManager.getString("wrong_command");
            if (!wrong.isEmpty()) {
                player.sendMessage(wrong);
            }
            return false;
        }

        String tagName = args[0].toLowerCase();

        if (!tagManager.getTags().contains(tagName)) {
            String noFoundTag = messageManager.getString("no_found_tag");
            if (noFoundTag != null && !noFoundTag.isEmpty()) {
                player.sendMessage(noFoundTag);
            }
            return false;
        }

        String perm = tagManager.getTags().getString(tagName + ".permission");
        if (perm == null || perm.isEmpty() || player.hasPermission(perm)) {
            String playerTag = databaseManager.getPlayerTag(player.getUniqueId());
            if (playerTag != null && playerTag.equals(tagName) ) {
                String displayTag = tagManager.getTags().getString(tagName + ".display_name");
                String tagAlreadyEquipped = messageManager.getString("tag_already_equipped");
                if (tagAlreadyEquipped != null && !tagAlreadyEquipped.isEmpty()) {
                    player.sendMessage(tagAlreadyEquipped.replace("{tag}", ChatColor.translateAlternateColorCodes('&', displayTag)));
                }
                return false;
            }
            String prefix = ChatColor.translateAlternateColorCodes('&', tagManager.getTags().getString(tagName + ".prefix"));
            String suffix = ChatColor.translateAlternateColorCodes('&', tagManager.getTags().getString(tagName + ".suffix"));
            int position = tagManager.getTags().getInt(tagName + ".position");
            String displayName = ChatColor.translateAlternateColorCodes('&', tagManager.getTags().getString(tagName + ".display_name"));
            List<String> extraPerms = tagManager.getTags().getStringList(tagName + ".extra_permissions");

            TeamPackets.sendTag(player, prefix, suffix, position);
            String equippedTag = messageManager.getString("tag_equipped");
            if (equippedTag != null && !equippedTag.isEmpty()) {
                player.sendMessage(equippedTag.replace("{tag}", ChatColor.translateAlternateColorCodes('&', displayName)));
            }
            databaseManager.setPlayerTag(player.getUniqueId(), tagName);
            permissions.applyPermissions(player, extraPerms);
        } else {
            String noPermMessage = messageManager.getString("no_perm_equip_tag");
            if (noPermMessage != null && !noPermMessage.isEmpty()) {
                player.sendMessage(noPermMessage);
            }
        }
        return true;
    }

}
