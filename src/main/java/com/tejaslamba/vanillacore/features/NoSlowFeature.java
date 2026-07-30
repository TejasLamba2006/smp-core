package com.tejaslamba.vanillacore.features;

import com.tejaslamba.vanillacore.VanillaCorePlugin;
import com.tejaslamba.vanillacore.feature.BaseFeature;
import com.tejaslamba.vanillacore.listener.NoSlowListener;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class NoSlowFeature extends BaseFeature {

    private static final double DEFAULT_MULTIPLIER = 5.0D;

    private NoSlowListener listener;
    private double speedMultiplier = DEFAULT_MULTIPLIER;
    private final Set<Material> affectedItems = EnumSet.noneOf(Material.class);
    private BukkitTask tickTask;

    @Override
    public void onEnable(VanillaCorePlugin plugin) {
        listener = new NoSlowListener(plugin);
        super.onEnable(plugin);
        loadSettings();
        tickTask = plugin.getServer().getScheduler().runTaskTimer(plugin, listener::tick, 2L, 2L);
    }

    @Override
    public void onDisable() {
        if (tickTask != null) {
            tickTask.cancel();
            tickTask = null;
        }
        if (listener != null) {
            listener.clearAllModifiers();
        }
        super.onDisable();
    }

    @Override
    public void reload() {
        if (listener != null) {
            listener.clearAllModifiers();
        }
        super.reload();
        loadSettings();
    }

    private void loadSettings() {
        speedMultiplier = plugin.getConfigManager().get()
                .getDouble(getConfigPath() + ".speed-multiplier", DEFAULT_MULTIPLIER);

        affectedItems.clear();
        List<String> configured = plugin.getConfigManager().get()
                .getStringList(getConfigPath() + ".affected-items");

        for (String name : configured) {
            Material material = Material.matchMaterial(name);
            if (material == null) {
                plugin.getLogger().warning("No Slow - Unknown material in affected-items: " + name);
                continue;
            }
            affectedItems.add(material);
        }
    }

    public double getSpeedMultiplier() {
        return speedMultiplier;
    }

    public boolean isAffectedItem(Material material) {
        return affectedItems.contains(material);
    }

    @Override
    public Listener getListener() {
        return listener;
    }

    @Override
    public int getDisplayOrder() {
        return 35;
    }

    @Override
    public String getName() {
        return "No Slow";
    }

    @Override
    public String getConfigPath() {
        return "features.no-slow";
    }

    @Override
    public ItemStack getMenuItem() {
        return createMenuItem(Material.SUGAR,
                plugin.getMessageManager().getRaw("feature-menus.no-slow.name"),
                plugin.getMessageManager().getRaw("feature-menus.no-slow.description"));
    }

    @Override
    public List<String> getMenuLore() {
        List<String> lore = new ArrayList<>();
        lore.add(plugin.getMessageManager().getRaw(enabled ? "feature.enabled" : "feature.disabled"));
        lore.add("");
        lore.add(plugin.getMessageManager().getRaw("feature-menus.no-slow.multiplier")
                .replace("<multiplier>", String.valueOf(speedMultiplier)));
        lore.add(plugin.getMessageManager().getRaw("feature-menus.no-slow.items")
                .replace("<count>", String.valueOf(affectedItems.size())));
        lore.add("");
        lore.add(plugin.getMessageManager().getRaw("feature-menus.shared.left-click-toggle"));
        return lore;
    }

    @Override
    public void onLeftClick(Player player) {
        toggleDefault(player);
    }
}
