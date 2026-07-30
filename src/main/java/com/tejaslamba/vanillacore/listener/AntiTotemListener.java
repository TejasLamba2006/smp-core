package com.tejaslamba.vanillacore.listener;

import com.tejaslamba.vanillacore.VanillaCorePlugin;
import com.tejaslamba.vanillacore.features.AntiTotemFeature;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AntiTotemListener implements Listener {

    private static final String BYPASS_PERMISSION = "smp.bypass.antitotem";

    private final VanillaCorePlugin plugin;
    private final Map<UUID, Integer> usesThisLife = new ConcurrentHashMap<>();

    public AntiTotemListener(VanillaCorePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEntityResurrect(EntityResurrectEvent event) {
        if (event.isCancelled() || event.getHand() == null) {
            return;
        }

        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        AntiTotemFeature feature = plugin.getFeatureManager().getFeature(AntiTotemFeature.class);
        if (feature == null || !feature.isEnabled()) {
            return;
        }

        if (player.hasPermission(BYPASS_PERMISSION)) {
            return;
        }

        String mode = feature.getMode();

        if ("limit-per-life".equalsIgnoreCase(mode)) {
            int used = usesThisLife.getOrDefault(player.getUniqueId(), 0);
            if (used < feature.getMaxPerLife()) {
                usesThisLife.put(player.getUniqueId(), used + 1);
                return;
            }
        } else if (!"always".equalsIgnoreCase(mode)
                && !plugin.getCooldownManager().hasCooldown(player, CombatTagListener.COMBAT_TAG)) {
            return;
        }

        event.setCancelled(true);
        player.sendMessage(plugin.getMessageManager().get("anti-totem.blocked"));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        usesThisLife.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        usesThisLife.remove(event.getPlayer().getUniqueId());
    }

    public void reset() {
        usesThisLife.clear();
    }
}
