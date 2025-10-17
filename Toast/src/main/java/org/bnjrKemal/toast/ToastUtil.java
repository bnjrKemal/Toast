package org.bnjrKemal.toast;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.advancement.Advancement;
import org.bukkit.advancement.AdvancementProgress;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class ToastUtil {

    private final JavaPlugin plugin;

    public ToastUtil(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void sendToast(Player player, String title, String description, Material icon) {
        NamespacedKey key = new NamespacedKey(plugin, "toast_" + System.nanoTime());

        String json = """
            {
              "criteria": { "impossible": { "trigger": "minecraft:impossible" } },
              "display": {
                "icon": { "id": "%s" },
                "title": { "text": "%s" },
                "description": { "text": "%s" },
                "announce_to_chat": false,
                "show_toast": true,
                "hidden": true
              }
            }
            """.formatted(icon.getKey().toString(), title, description);

        Advancement adv = Bukkit.getUnsafe().loadAdvancement(key, json);
        if (adv == null) return;

        AdvancementProgress progress = player.getAdvancementProgress(adv);
        progress.getRemainingCriteria().forEach(progress::awardCriteria);

        Bukkit.getScheduler().runTaskLater(plugin, () ->
                Bukkit.getUnsafe().removeAdvancement(key), 40L);
    }

}
