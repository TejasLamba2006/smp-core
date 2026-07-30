package com.tejaslamba.vanillacore.listener;

import com.tejaslamba.vanillacore.VanillaCorePlugin;
import com.tejaslamba.vanillacore.features.BoatFlyFeature;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.event.vehicle.VehicleMoveEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class BoatFlyListener implements Listener {

    private static final String BYPASS_PERMISSION = "smp.bypass.boatfly";
    private static final double DESCENT_TOLERANCE = 0.01D;

    private final VanillaCorePlugin plugin;
    private final Map<UUID, Integer> airborneTicks = new ConcurrentHashMap<>();
    private final Map<UUID, Location> lastGroundedLocation = new ConcurrentHashMap<>();

    public BoatFlyListener(VanillaCorePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onVehicleMove(VehicleMoveEvent event) {
        BoatFlyFeature feature = plugin.getFeatureManager().getFeature(BoatFlyFeature.class);
        if (feature == null || !feature.isEnabled()) {
            return;
        }

        Vehicle vehicle = event.getVehicle();
        if (!(vehicle instanceof Boat)) {
            return;
        }

        Player pilot = findPilot(vehicle);
        if (pilot == null || pilot.hasPermission(BYPASS_PERMISSION)
                || pilot.getGameMode() == GameMode.CREATIVE
                || pilot.getGameMode() == GameMode.SPECTATOR) {
            return;
        }

        UUID vehicleId = vehicle.getUniqueId();

        if (isSupported(vehicle.getLocation())) {
            airborneTicks.remove(vehicleId);
            lastGroundedLocation.put(vehicleId, vehicle.getLocation().clone());
            return;
        }

        if (isDescending(event.getFrom(), event.getTo())) {
            airborneTicks.remove(vehicleId);
            return;
        }

        int ticks = airborneTicks.merge(vehicleId, 1, Integer::sum);
        if (ticks < feature.getAirborneTicksThreshold()) {
            return;
        }

        airborneTicks.remove(vehicleId);
        punish(feature, vehicle, pilot, vehicleId);
    }

    private void punish(BoatFlyFeature feature, Vehicle vehicle, Player pilot, UUID vehicleId) {
        if ("eject".equalsIgnoreCase(feature.getAction())) {
            vehicle.eject();
        } else {
            Location fallback = lastGroundedLocation.get(vehicleId);
            if (fallback != null && vehicle.getWorld().equals(fallback.getWorld())) {
                vehicle.teleport(fallback);
            } else {
                vehicle.eject();
            }
        }

        pilot.sendMessage(plugin.getMessageManager().get("boat-fly.blocked"));

        if (plugin.isVerbose()) {
            plugin.getLogger().info("[VERBOSE] Boat Fly - Blocked boat flight by " + pilot.getName());
        }
    }

    private boolean isDescending(Location from, Location to) {
        return to.getY() < from.getY() - DESCENT_TOLERANCE;
    }

    private boolean isSupported(Location location) {
        Block at = location.getBlock();
        if (at.isLiquid()) {
            return true;
        }

        Block below = at.getRelative(0, -1, 0);
        return below.isLiquid() || below.getType().isSolid();
    }

    private Player findPilot(Vehicle vehicle) {
        for (Entity passenger : vehicle.getPassengers()) {
            if (passenger instanceof Player player) {
                return player;
            }
        }
        return null;
    }

    // ponytail: EntityRemoveEvent covers destroy too; exit leaves no pilot so nothing accumulates.
    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntityRemove(EntityRemoveEvent event) {
        if (event.getEntity() instanceof Boat) {
            forget(event.getEntity().getUniqueId());
        }
    }

    private void forget(UUID vehicleId) {
        airborneTicks.remove(vehicleId);
        lastGroundedLocation.remove(vehicleId);
    }

    public void reset() {
        airborneTicks.clear();
        lastGroundedLocation.clear();
    }
}
