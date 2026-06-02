package br.com.legacyjs.welcome;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class LegacyJSWelcome extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("LegacyJSWelcome ativado com sucesso!");
    }

    @Override
    public void onDisable() {
        getLogger().info("LegacyJSWelcome desativado.");
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        if (getConfig().getBoolean("settings.join-message-enabled", true)) {
            String message = format(getConfig().getString("messages.join", "&a%player% entrou!"), player);
            event.setJoinMessage(message);
        }

        if (getConfig().getBoolean("settings.title-enabled", true)) {
            String title = format(getConfig().getString("title.main", "&b&lBEM-VINDO"), player);
            String subtitle = format(getConfig().getString("title.subtitle", "&f%player%"), player);

            int fadeIn = getConfig().getInt("title.fade-in", 10);
            int stay = getConfig().getInt("title.stay", 50);
            int fadeOut = getConfig().getInt("title.fade-out", 20);

            player.sendTitle(title, subtitle, fadeIn, stay, fadeOut);
        }

        if (getConfig().getBoolean("settings.sound-enabled", true)) {
            try {
                Sound sound = Sound.valueOf(getConfig().getString("sound.name", "ENTITY_PLAYER_LEVELUP"));
                float volume = (float) getConfig().getDouble("sound.volume", 1.0);
                float pitch = (float) getConfig().getDouble("sound.pitch", 1.0);
                player.playSound(player.getLocation(), sound, volume, pitch);
            } catch (Exception ignored) {
                getLogger().warning("Som inválido na config.yml!");
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        if (!getConfig().getBoolean("settings.quit-message-enabled", true)) return;

        Player player = event.getPlayer();
        String message = format(getConfig().getString("messages.quit", "&c%player% saiu!"), player);
        event.setQuitMessage(message);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("legacywelcome")) return false;

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("legacywelcome.admin")) {
                sender.sendMessage(color(getConfig().getString("messages.no-permission", "&cSem permissão.")));
                return true;
            }

            reloadConfig();
            sender.sendMessage(color(getConfig().getString("messages.reload", "&aConfig recarregada!")));
            return true;
        }

        sender.sendMessage(color("&b&lLegacyJSWelcome &8- &fComandos:"));
        sender.sendMessage(color("&7/legacywelcome reload &8- &fRecarrega a configuração."));
        return true;
    }

    private String format(String text, Player player) {
        if (text == null) return "";
        return color(text.replace("%player%", player.getName()));
    }

    private String color(String text) {
        if (text == null) return "";
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
