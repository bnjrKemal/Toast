package org.bnjrKemal.toast;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.Kit;
import com.earth2me.essentials.Kits;
import com.earth2me.essentials.User;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

public final class Toast extends JavaPlugin {

    private int taskId = -1;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        Objects.requireNonNull(getCommand("toastreload")).setExecutor(this);
        Objects.requireNonNull(getCommand("toastnow")).setExecutor(this);
        startQueue();


    }

    private void startQueue() {
        if (taskId != -1) {
            Bukkit.getScheduler().cancelTask(taskId);
        }

        int interval = getConfig().getInt("toasts.interval", 60);
        List<?> messages = getConfig().getList("toasts.messages");

        if (messages == null || messages.isEmpty()) {
            getLogger().warning("config.yml içinde hiç toast mesajı yok!");
            return;
        }

        AtomicInteger index = new AtomicInteger(0);

        taskId = Bukkit.getScheduler().scheduleSyncRepeatingTask(this, () -> {
            int i = index.getAndIncrement() % messages.size();
            ConfigurationSection section = getConfig().getConfigurationSection("toasts.messages." + i);

            if (section != null) {
                String title = section.getString("title", "DUYURU");
                String description = section.getString("description", "");
                String iconName = section.getString("icon", "BELL");

                Material icon = Material.matchMaterial(iconName.toUpperCase());
                if (icon == null) icon = Material.BELL;

                for (Player player : Bukkit.getOnlinePlayers()) {
                    new ToastUtil(this).sendToast(player, title, description, icon);
                }
            }
        }, 0L, interval * 20L);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, Command command, @NotNull String label, String @NotNull [] args) {
        if (command.getName().equalsIgnoreCase("toastreload")) {
            reloadConfig();
            startQueue();
            sender.sendMessage("§aConfig yeniden yüklendi ve toast kuyruğu sıfırlandı.");
            return true;
        }

        if (command.getName().equalsIgnoreCase("toastnow")) {
            if (args.length < 3) {
                sender.sendMessage("§cKullanım: /toastnow <oyuncu> <title> <description> [icon]");
                return true;
            }

            Player target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
                sender.sendMessage("§cOyuncu bulunamadı: " + args[0]);
                return true;
            }

            String title = args[1];
            String description = args[2];
            String iconName = args.length >= 4 ? args[3] : "BELL";

            Material icon = Material.matchMaterial(iconName.toUpperCase());
            if (icon == null) icon = Material.BELL;

            new ToastUtil(this).sendToast(target, title, description, icon);

            sender.sendMessage("§aToast gönderildi → §e" + target.getName() + " §7(" + title + ")");
            return true;
        }

        return false;
    }
}
