package com.tejaslamba.vanillacore.features;

import com.tejaslamba.vanillacore.VanillaCorePlugin;
import com.tejaslamba.vanillacore.feature.BaseFeature;
import com.tejaslamba.vanillacore.listener.BoatFlyListener;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class BoatFlyFeature extends BaseFeature {

    private static final int DEFAULT_AIRBORNE_TICKS = 20;
    private static final String DEFAULT_ACTION = "teleport";

    private BoatFlyListener listener;
    private int airborneTicksThreshold = DEFAULT_AIRBORNE_TICKS;
    private String action = DEFAULT_ACTION;

    @Override
    public void onEnable(VanillaCorePlugin plugin) {
        listener = new BoatFlyListener(plugin);
        super.onEnable(plugin);
        loadSettings();
    }

    @Override
    public void onDisable() {
        if (listener != null) {
            listener.reset();
        }
        super.onDisable();
    }

    @Override
    public void reload() {
        if (listener != null) {
            listener.reset();
        }
        super.reload();
        loadSettings();
    }

    private void loadSettings() {
        airborneTicksThreshold = plugin.getConfigManager().get()
                .getInt(getConfigPath() + ".airborne-ticks", DEFAULT_AIRBORNE_TICKS);
        action = plugin.getConfigManager().get()
                .getString(getConfigPath() + ".action", DEFAULT_ACTION);
    }

    public int getAirborneTicksThreshold() {
        return airborneTicksThreshold;
    }

    public String getAction() {
        return action;
    }

    @Override
    public Listener getListener() {
        return listener;
    }

    @Override
    public int getDisplayOrder() {
        return 36;
    }

    @Override
    public String getName() {
        return "Boat Fly";
    }

    @Override
    public String getConfigPath() {
        return "features.boat-fly";
    }

    @Override
    public ItemStack getMenuItem() {
        return createMenuItem(Material.OAK_BOAT,
                plugin.getMessageManager().getRaw("feature-menus.boat-fly.name"),
                plugin.getMessageManager().getRaw("feature-menus.boat-fly.description"));
    }

    @Override
    public List<String> getMenuLore() {
        List<String> lore = new ArrayList<>();
        lore.add(plugin.getMessageManager().getRaw(enabled ? "feature.enabled" : "feature.disabled"));
        lore.add("");
        lore.add(plugin.getMessageManager().getRaw("feature-menus.boat-fly.action")
                .replace("<action>", action));
        lore.add(plugin.getMessageManager().getRaw("feature-menus.boat-fly.ticks")
                .replace("<ticks>", String.valueOf(airborneTicksThreshold)));
        lore.add("");
        lore.add(plugin.getMessageManager().getRaw("feature-menus.shared.left-click-toggle"));
        return lore;
    }

    @Override
    public void onLeftClick(Player player) {
        toggleDefault(player);
    }
}
