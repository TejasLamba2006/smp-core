package com.tejaslamba.vanillacore.listener;

import com.tejaslamba.vanillacore.VanillaCorePlugin;
import com.tejaslamba.vanillacore.features.NoSlowFeature;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlotGroup;

public class NoSlowListener implements Listener {

    private static final String MODIFIER_KEY = "vanillacore_no_slow";

    private final VanillaCorePlugin plugin;
    private final NamespacedKey modifierKey;

    public NoSlowListener(VanillaCorePlugin plugin) {
        this.plugin = plugin;
        this.modifierKey = new NamespacedKey(plugin, MODIFIER_KEY);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        removeModifier(event.getPlayer());
    }

    public void tick() {
        NoSlowFeature feature = plugin.getFeatureManager().getFeature(NoSlowFeature.class);
        if (feature == null || !feature.isEnabled()) {
            return;
        }

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (shouldApply(player, feature)) {
                applyModifier(player, feature.getSpeedMultiplier());
            } else {
                removeModifier(player);
            }
        }
    }

    private boolean shouldApply(Player player, NoSlowFeature feature) {
        return player.hasActiveItem() && feature.isAffectedItem(player.getActiveItem().getType());
    }

    private void applyModifier(Player player, double multiplier) {
        AttributeInstance attribute = player.getAttribute(Attribute.MOVEMENT_SPEED);
        if (attribute == null) {
            return;
        }

        if (findModifier(attribute) != null) {
            return;
        }

        double amount = Math.max(0.0D, multiplier - 1.0D);
        attribute.addModifier(new AttributeModifier(
                modifierKey,
                amount,
                AttributeModifier.Operation.MULTIPLY_SCALAR_1,
                EquipmentSlotGroup.ANY));

        if (plugin.isVerbose()) {
            plugin.getLogger().info("[VERBOSE] No Slow - Applied speed modifier to " + player.getName());
        }
    }

    private void removeModifier(Player player) {
        AttributeInstance attribute = player.getAttribute(Attribute.MOVEMENT_SPEED);
        if (attribute == null) {
            return;
        }

        AttributeModifier existing = findModifier(attribute);
        if (existing != null) {
            attribute.removeModifier(existing);
        }
    }

    private AttributeModifier findModifier(AttributeInstance attribute) {
        return attribute.getModifiers().stream()
                .filter(modifier -> modifierKey.equals(modifier.getKey()))
                .findFirst()
                .orElse(null);
    }

    public void clearAllModifiers() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            removeModifier(player);
        }
    }
}
