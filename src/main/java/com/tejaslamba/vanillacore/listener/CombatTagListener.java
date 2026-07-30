package com.tejaslamba.vanillacore.listener;

import com.tejaslamba.vanillacore.VanillaCorePlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class CombatTagListener implements Listener {

    public static final String COMBAT_TAG = "combat";

    private final VanillaCorePlugin plugin;

    public CombatTagListener(VanillaCorePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        long durationMillis = plugin.getConfigManager().get()
                .getLong("combat.tag-duration-seconds", 15L) * 1000L;
        if (durationMillis <= 0L) {
            return;
        }

        Player victim = resolvePlayer(event.getEntity());
        Player attacker = resolvePlayer(event.getDamager());

        if (victim == null || attacker == null || victim.equals(attacker)) {
            return;
        }

        plugin.getCooldownManager().setCooldown(victim, COMBAT_TAG, durationMillis);
        plugin.getCooldownManager().setCooldown(attacker, COMBAT_TAG, durationMillis);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        plugin.getCooldownManager().removeCooldown(event.getPlayer(), COMBAT_TAG);
    }

    private Player resolvePlayer(org.bukkit.entity.Entity entity) {
        if (entity instanceof Player player) {
            return player;
        }
        if (entity instanceof org.bukkit.entity.Projectile projectile
                && projectile.getShooter() instanceof Player shooter) {
            return shooter;
        }
        return null;
    }
}
