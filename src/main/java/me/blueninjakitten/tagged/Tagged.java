package me.blueninjakitten.tagged;

import me.blueninjakitten.tagged.commands.ToggleAFKTag;
import me.blueninjakitten.tagged.commands.ToggleDNITag;
import me.blueninjakitten.tagged.commands.ToggleLiveTag;
import me.blueninjakitten.tagged.commands.ToggleRolePlayTag;
import me.blueninjakitten.tagged.listeners.JoinListener;
import me.blueninjakitten.tagged.listeners.TaggedChatListener;
import me.neznamy.tab.api.TabAPI;
import me.neznamy.tab.api.TabPlayer;
import me.neznamy.tab.api.nametag.NameTagManager;
import me.neznamy.tab.api.tablist.TabListFormatManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@DefaultQualifier(NonNull.class)
public final class Tagged extends JavaPlugin {
  private File dataFile;
  private YamlConfiguration dataConfig;
  private final Map<UUID, Set<String>> taggedPlayers = new HashMap<>();
  public static final String LIVE_TAG = " &c[LIVE]&r";
  public static final String ROLEPLAY_TAG = " &b[RP]&r";
  public static final String AFK_TAG = " &7[AFK]&r";
  public static final String DNI_TAG = " &8[DNI]&r";
  public static final Map<String, Component> tagComponents = Map.of(
    LIVE_TAG, Component.text("[LIVE] ").color(NamedTextColor.RED),
    ROLEPLAY_TAG, Component.text("[RP] ").color(NamedTextColor.AQUA),
    AFK_TAG, Component.text("[AFK] ").color(NamedTextColor.GRAY),
    DNI_TAG, Component.text("[DNI] ").color(NamedTextColor.DARK_GRAY)
  );
  private static final Set<String> compatibleTags = Set.of(LIVE_TAG, ROLEPLAY_TAG);

  @Override
  public void onEnable() {
    this.dataFile = new File(this.getDataFolder(), "data.yml");
    this.loadData();
    getCommand("live").setExecutor(new ToggleLiveTag(this));
    getCommand("roleplay").setExecutor(new ToggleRolePlayTag(this));
    getCommand("afk").setExecutor(new ToggleAFKTag(this));
    getCommand("dni").setExecutor(new ToggleDNITag(this));
    getServer().getPluginManager().registerEvents(new TaggedChatListener(taggedPlayers), this);
    getServer().getPluginManager().registerEvents(new JoinListener(this),this);
    getLogger().info("Tagged enabled.");
  }

  @Override
  public void onDisable() {
    this.saveData();
    this.getLogger().info("Tagged disabled.");
  }

  public void AddTag(UUID playerId, String tag) {
    Set<String> tags = new HashSet<>();
    Set<String> currentTags = taggedPlayers.get(playerId);
    tags.add(tag);
    if (currentTags != null && compatibleTags.contains(tag)) {
        for (String currentTag : currentTags) {
            if (compatibleTags.contains(currentTag)) {
                tags.add(currentTag);
            }
        }
    }

    taggedPlayers.put(playerId, tags);
  }

  public void RemoveTag(UUID playerId, String tag) {
    Set<String> tags = taggedPlayers.get(playerId);
    if (tags != null) {
        tags.remove(tag);
        if (tags.isEmpty()) {
            taggedPlayers.remove(playerId);
        }
    }
  }

  public boolean ToggleTag(UUID playerId, String tag) {
    Set<String> tags = taggedPlayers.getOrDefault(playerId, Set.of());
    if (tags.contains(tag)) {
      RemoveTag(playerId, tag);
      return false;
    } else {
      AddTag(playerId, tag);
      return true;
    }
  }

  public void UpdateTags(UUID playerId) {
    Set<String> tags = taggedPlayers.get(playerId);
    NameTagManager nameTagManager = TabAPI.getInstance().getNameTagManager();
    TabListFormatManager tabListFormatManager = TabAPI.getInstance().getTabListFormatManager();
    TabPlayer tabPlayer = TabAPI.getInstance().getPlayer(playerId);
  
    nameTagManager.setSuffix(tabPlayer, tags == null ? "" : String.join("", tags));
    tabListFormatManager.setSuffix(tabPlayer, tags == null ? "" : String.join("", tags));
  }
  
  private void loadData() {
    if (!dataFile.exists()) {
        getDataFolder().mkdirs();

        try {
            dataFile.createNewFile();
        } catch (IOException e) {
            getLogger().warning("Could not create data.yml: " + e.getMessage());
        }
    }

    this.dataConfig = YamlConfiguration.loadConfiguration(this.dataFile);

    ConfigurationSection players = dataConfig.getConfigurationSection("players");
    if (players == null) {
      return;
    }

    for (String uuid : players.getKeys(false)) {
      try {
        taggedPlayers.put(UUID.fromString(uuid), new HashSet<>(dataConfig.getStringList("players." + uuid)));
      } catch (IllegalArgumentException var4) {
      }
    }
  }

  private void saveData() {
    dataConfig.set("players", null);

    for (Map.Entry<UUID, Set<String>> player : taggedPlayers.entrySet()) {
        dataConfig.set(
            "players." + player.getKey(),
            new ArrayList<>(player.getValue())
        );
    }

    try {
        dataConfig.save(dataFile);
    } catch (IOException e) {
        getLogger().warning("Could not save data.yml: " + e.getMessage());
    }
  }
}
