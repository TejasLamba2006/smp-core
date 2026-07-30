package com.tejaslamba.vanillacore.listener;

import com.tejaslamba.vanillacore.VanillaCorePlugin;
import com.tejaslamba.vanillacore.feature.RoofFeature;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

public class RoofLimitListener implements Listener {

    private static final double ROOF_DAMAGE = 4.0D;

    private final VanillaCorePlugin plugin;
    private final Class<? extends RoofFeature> featureClass;
    private final World.Environment environment;
    private final String bypassPermission;
    private final String messageKey;

    public RoofLimitListener(VanillaCorePlugin plugin, Class<? extends RoofFeature> featureClass,
            World.Environment environment, String bypassPermission, String messageKey) {
        this.plugin = plugin;
        this.featureClass = featureClass;
        this.environment = environment;
        this.bypassPermission = bypassPermission;
        this.messageKey = messageKey;
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {
        if (event.getFrom().getBlockY() == event.getTo().getBlockY()) {
            return;
        }

        handle(event.getPlayer(), event.getTo());
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        handle(event.getPlayer(), event.getTo());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        RoofFeature feature = activeFeature();
        if (feature == null || !feature.isBlockPlacement()) {
            return;
        }

        Player player = event.getPlayer();
        if (!isAboveCeiling(feature, event.getBlock().getLocation()) || isExempt(player)) {
            return;
        }

        event.setCancelled(true);
        player.sendMessage(plugin.getMessageManager().get(messageKey));
    }

    private void handle(Player player, Location destination) {
        RoofFeature feature = activeFeature();
        if (feature == null || !isAboveCeiling(feature, destination) || isExempt(player)) {
            return;
        }

        if ("damage".equalsIgnoreCase(feature.getAction())) {
            player.damage(ROOF_DAMAGE);
        } else {
            player.teleport(findSafeLocation(feature, destination));
        }

        player.sendMessage(plugin.getMessageManager().get(messageKey));

        if (plugin.isVerbose()) {
            plugin.getLogger().info("[VERBOSE] " + feature.getName() + " - Removed " + player.getName()
                    + " from above Y=" + feature.getCeiling(destination.getWorld()));
        }
    }

    private Location findSafeLocation(RoofFeature feature, Location origin) {
        World world = origin.getWorld();

        for (int y = Math.min(feature.getCeiling(world), world.getMaxHeight()) - 1; y > world.getMinHeight(); y--) {
            Block candidate = world.getBlockAt(origin.getBlockX(), y, origin.getBlockZ());

            if (candidate.getType().isSolid() && candidate.getRelative(0, 1, 0).isEmpty()
                    && candidate.getRelative(0, 2, 0).isEmpty()) {
                return new Location(world, origin.getX(), y + 1.0D, origin.getZ(),
                        origin.getYaw(), origin.getPitch());
            }
        }

        return world.getSpawnLocation();
    }

    private RoofFeature activeFeature() {
        RoofFeature feature = plugin.getFeatureManager().getFeature(featureClass);
        return feature != null && feature.isEnabled() ? feature : null;
    }

    private boolean isAboveCeiling(RoofFeature feature, Location location) {
        World world = location.getWorld();
        if (world == null || world.getEnvironment() != environment) {
            return false;
        }

        return location.getY() >= feature.getCeiling(world);
    }

    private boolean isExempt(Player player) {
        return player.hasPermission(bypassPermission)
                || player.getGameMode() == GameMode.CREATIVE
                || player.getGameMode() == GameMode.SPECTATOR;
    }
}
