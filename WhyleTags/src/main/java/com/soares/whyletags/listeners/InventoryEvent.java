package com.soares.whyletags.listeners;

import com.soares.whyletags.Main;
import com.soares.whyletags.managers.TagManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class InventoryEvent implements Listener {

    private final Main plugin;
    private final TagManager tagManager;

    public InventoryEvent(Main plugin, TagManager tagManager) {
        this.plugin = plugin;
        this.tagManager = tagManager;
    }

    @EventHandler
    public void onInventory(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        if (!plugin.getConfig().getBoolean("tags_inventory.enable")) {
            return;
        }

        String title = event.getInventory().getTitle();
        String configTitle = ChatColor.translateAlternateColorCodes('&', plugin.getConfig().getString("tags_inventory.title"));

        if (!title.equals(configTitle)) {
            return;
        }

        event.setCancelled(true);

        Player player = (Player) event.getWhoClicked();

        ItemStack stack = event.getCurrentItem();
        if (stack == null || stack.getType() == Material.AIR) {
            return;
        }

        ItemMeta meta = stack.getItemMeta();
        if (!meta.hasDisplayName()) {
            return;
        }

        String nextIconName = ChatColor.translateAlternateColorCodes('&', plugin.getConfig().getString("tags_inventory.next_page_name"));
        String previousIconName = ChatColor.translateAlternateColorCodes('&', plugin.getConfig().getString("tags_inventory.previous_page_name"));

        String displayName = ChatColor.translateAlternateColorCodes('&', meta.getDisplayName());
        int currentPage = tagManager.getPlayerPage(player.getUniqueId());

        if (displayName.equals((nextIconName))) {
            tagManager.sendInventoryTags(player, currentPage + 1);
            return;
        } else if (displayName.equals(previousIconName)) {
            tagManager.sendInventoryTags(player, currentPage - 1);
            return;
        }

        String tagName = tagManager.getTagByDisplay(displayName);

        if (tagName == null) {
            return;
        }

        player.performCommand("tag " + tagName);
        player.closeInventory();
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player)) return;
        Player player = (Player) event.getPlayer();

        String title = event.getInventory().getTitle();
        String configTitle = ChatColor.translateAlternateColorCodes('&', plugin.getConfig().getString("tags_inventory.title"));
        if (!title.equals(configTitle)) return;

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (player.getOpenInventory() == null || !player.getOpenInventory().getTitle().equals(configTitle)) {
                tagManager.removePlayerPage(player.getUniqueId());
            }
        }, 5L);
    }
}
