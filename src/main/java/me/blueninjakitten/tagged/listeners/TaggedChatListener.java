package me.blueninjakitten.tagged.listeners;

import io.papermc.paper.chat.ChatRenderer;
import io.papermc.paper.event.player.AsyncChatEvent;
import me.blueninjakitten.tagged.Tagged;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public final class TaggedChatListener implements Listener {
   private Map<UUID, Set<String>> taggedPlayers = new HashMap<>();

   public TaggedChatListener(Map<UUID, Set<String>> taggedPlayers) {
      this.taggedPlayers = taggedPlayers;
   }

   @EventHandler
   public void onChat(AsyncChatEvent event) {
      Set<String> tags = taggedPlayers.getOrDefault(event.getPlayer().getUniqueId(), Set.of());
      if (!tags.isEmpty()) {
         ChatRenderer msg = event.renderer();
         event.renderer((source, sourceDisplayName, message, viewer) -> {
            Component component = Component.empty();
            for (String tag : tags) {
               if (Tagged.tagComponents.containsKey(tag)) {
                  component = component.append(Tagged.tagComponents.get(tag));
               }
            }
            return component.append(msg.render(source, sourceDisplayName, message, viewer));
         });
      }
   }
}