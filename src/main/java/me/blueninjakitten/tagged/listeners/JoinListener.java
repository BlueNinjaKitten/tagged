package me.blueninjakitten.tagged.listeners;

import me.blueninjakitten.tagged.Tagged;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class JoinListener implements Listener {
    private final Tagged plugin;

    public JoinListener(Tagged plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Bukkit.getScheduler().runTask(plugin, () ->
            plugin.UpdateTags(event.getPlayer().getUniqueId())
        );
    }
}