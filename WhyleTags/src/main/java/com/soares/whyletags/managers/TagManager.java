package com.soares.whyletags.managers;

import com.soares.whyletags.Main;
import com.soares.whyletags.utils.MaterialUtils;
import net.md_5.bungee.api.chat.*;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.File;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class TagManager {

    private final Main plugin;
    private FileConfiguration tags;
    private final MessageManager messageManager;

    private final Map<UUID, Integer> playerPages = new HashMap<>();

    public TagManager(Main plugin, MessageManager messageManager) {
        this.plugin = plugin;
        this.messageManager = messageManager;

        createTags();
    }

    public void createTags() {
        try {
            File tagsFile = new File(plugin.getDataFolder(), "tags.yml");
            if (!tagsFile.exists()){
                plugin.saveResource("tags.yml", false);
            }

            tags = YamlConfiguration.loadConfiguration(tagsFile);
        } catch (DebugException e) {
            throw new RuntimeException(e);
        }
    }

    public FileConfiguration getTags() {
        return tags;
    }

    public void sendInventoryTags(Player player, int page) {
        List<String> sortedTags = getTags().getKeys(false).stream()
                .filter(tag -> getTags().getBoolean(tag + ".icon_visible", true))
                .sorted(Comparator.comparingInt(tag -> getTags().getInt(tag + ".position")))
                .collect(Collectors.toList());

        List<Integer> validSlots = new ArrayList<>();
        for (int row = 1; row <= 4; row++) {
            for (int col = 1; col <= 7; col++) {
                validSlots.add(row * 9 + col);
            }
        }

        int tagsPerPage = validSlots.size();
        int totalPages = (int) Math.ceil((double) sortedTags.size() / tagsPerPage);

        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;

        playerPages.put(player.getUniqueId(), page);

        Inventory inventory = Bukkit.createInventory(null, 54,
                ChatColor.translateAlternateColorCodes('&', plugin.getConfig().getString("tags_inventory.title")));

        int startIndex = (page - 1) * tagsPerPage;
        int endIndex = Math.min(startIndex + tagsPerPage, sortedTags.size());

        int slotIndex = 0;
        for (int i = startIndex; i < endIndex; i++) {
            String tag = sortedTags.get(i);
            String prefix = ChatColor.translateAlternateColorCodes('&', getTags().getString(tag + ".prefix"));
            String suffix = ChatColor.translateAlternateColorCodes('&', getTags().getString(tag + ".suffix"));
            String perm = getTags().getString(tag + ".permission");
            String displayName = ChatColor.translateAlternateColorCodes('&', getTags().getString(tag + ".display_name"));
            String iconName  = getTags().getString(tag + ".icon");

                String noPermIcon = plugin.getConfig().getString("tags_inventory.no_perm_icon");
                if (perm != null && !perm.isEmpty() && !player.hasPermission(perm)) {
                    if (noPermIcon != null && !noPermIcon.isEmpty()) {
                        iconName = noPermIcon;
                    }
            }

            ItemStack icon = MaterialUtils.get(iconName);

            if (icon == null || iconName.isEmpty()) {
                icon = new ItemStack(Material.BARRIER);
            }

            List<String> lore = this.getStringList(tag + ".preview").stream().map(line -> line.
                    replace("{prefix}", prefix).
                    replace("{player}", player.getName()).
                    replace("{suffix}", suffix)).collect(Collectors.toList());

            ItemMeta meta = icon.getItemMeta();
            meta.setDisplayName(displayName);
            meta.setLore(lore);
            icon.setItemMeta(meta);

            inventory.setItem(validSlots.get(slotIndex), icon);
            slotIndex++;
        }

        if (page < totalPages) {
            String nextIconName = plugin.getConfig().getString("tags_inventory.next_page_icon");
            ItemStack nextPage = MaterialUtils.get(nextIconName);
            if (nextPage == null || nextIconName.isEmpty()) {
                nextPage = new ItemStack(Material.BARRIER);
            }
                ItemMeta meta = nextPage.getItemMeta();
                meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', plugin.getConfig().getString("tags_inventory.next_page_name")));
                nextPage.setItemMeta(meta);
                inventory.setItem(53, nextPage);
        }

        if (page > 1) {
            String prevIconName = plugin.getConfig().getString("tags_inventory.previous_page_icon");
            ItemStack prevPage = MaterialUtils.get(prevIconName);
            if (prevPage == null || prevIconName.isEmpty()) {
                prevPage = new ItemStack(Material.BARRIER);
            }
                ItemMeta meta = prevPage.getItemMeta();
                meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', plugin.getConfig().getString("tags_inventory.previous_page_name")));
                prevPage.setItemMeta(meta);
                inventory.setItem(45, prevPage);

        }

        player.openInventory(inventory);
    }

    public void sendChatTags(Player player) {
        List<String> availableTags = new ArrayList<>();

        for (String tag : getTags().getKeys(false)) {
            String permission = getTags().getString(tag + ".permission");
            if (permission == null || permission.isEmpty() || player.hasPermission(permission)) {
                availableTags.add(tag);
            }
        }

        if (availableTags.isEmpty()) {
            String noTagsChat = messageManager.getString("no_tags_chat");
            if (noTagsChat != null && !noTagsChat.isEmpty()) {
                player.sendMessage(noTagsChat);
            }
            return;
        }

        availableTags.sort(Comparator.comparingInt(tag -> getTags().getInt(tag + ".position")));

        TextComponent main = new TextComponent(messageManager.getString("your_tags_chat") + " ");

        for (int i = 0; i < availableTags.size(); i++) {
            String tag = availableTags.get(i);

            String display = ChatColor.translateAlternateColorCodes('&', getTags().getString(tag + ".display_name"));
            String prefix = ChatColor.translateAlternateColorCodes('&', getTags().getString(tag + ".prefix"));
            String suffix = ChatColor.translateAlternateColorCodes('&', getTags().getString(tag + ".suffix"));

            TextComponent tagComponent = new TextComponent(display);

            List<String> loreList = getStringList(tag + ".preview").stream()
                    .map(line -> line.replace("{player}", player.getName()).
                            replace("{prefix}", prefix).
                            replace("{suffix}", suffix))
                    .collect(Collectors.toList());

            tagComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                    new ComponentBuilder(String.join("\n", loreList)).create()));

            tagComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/tag " + tag));

            main.addExtra(tagComponent);
            if (i < availableTags.size() - 1) {
                main.addExtra(new TextComponent(" "));
            }
        }
        player.spigot().sendMessage(main);
    }

    public String getTagByDisplay(String displayName) {
        for (String tag : getTags().getKeys(false)) {
            String display = ChatColor.translateAlternateColorCodes('&', getTags().getString(tag + ".display_name"));
            if (displayName.equals(display)) {
                return tag;
            }
        }
        return null;
    }

    public int getPlayerPage(UUID uuid) {
        return playerPages.getOrDefault(uuid, 1);
    }

    public void removePlayerPage(UUID uuid) {
        playerPages.remove(uuid);
    }

    public List<String> getStringList(String s) {
        return getTags().getStringList(s).stream().map
                (str -> ChatColor.translateAlternateColorCodes('&', str)).
                collect(Collectors.toList());
    }
}
