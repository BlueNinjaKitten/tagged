package me.blueninjakitten.tagged.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

import me.blueninjakitten.tagged.Tagged;

@DefaultQualifier(NonNull.class)
public final class ToggleDNITag implements CommandExecutor {
    private final Tagged plugin;
    public ToggleDNITag(Tagged plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Only players can use this command."));
            return true;
        }

        boolean enabled = plugin.ToggleTag(player.getUniqueId(), Tagged.DNI_TAG);
        sender.sendMessage(enabled ? Component.text("DNI enabled").color(NamedTextColor.AQUA) : Component.text("DNI disabled").color(NamedTextColor.GRAY));
        plugin.UpdateTags(player.getUniqueId());
        return true;
    }
}
