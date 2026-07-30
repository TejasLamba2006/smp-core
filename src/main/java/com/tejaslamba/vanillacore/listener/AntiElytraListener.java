package com.tejaslamba.vanillacore.listener;

import com.tejaslamba.vanillacore.VanillaCorePlugin;
import com.tejaslamba.vanillacore.features.AntiElytraFeature;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityToggleGlideEvent;

public class AntiElytraListener implements Listener {

    private static final String BYPASS_PERMISSION = "smp.bypass.antielytra";

    private final VanillaCorePlugin plugin;

    public AntiElytraListener(VanillaCorePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityToggleGlide(EntityToggleGlideEvent event) {
        if (!event.isGliding()) {
            return;
        }

        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        AntiElytraFeature feature = plugin.getFeatureManager().getFeature(AntiElytraFeature.class);
        if (feature == null || !feature.isEnabled()) {
            return;
        }

        if (player.hasPermission(BYPASS_PERMISSION)) {
            return;
        }

        if (!shouldBlock(feature, player)) {
            return;
        }

        event.setCancelled(true);
        player.sendMessage(plugin.getMessageManager().get("anti-elytra.blocked"));
    }

    private boolean shouldBlock(AntiElytraFeature feature, Player player) {
        String mode = feature.getMode();

        if ("always".equalsIgnoreCase(mode)) {
            return true;
        }

        if ("worlds".equalsIgnoreCase(mode)) {
            return feature.getWorlds().contains(player.getWorld().getName());
        }

        return plugin.getCooldownManager().hasCooldown(player, CombatTagListener.COMBAT_TAG);
    }
}
