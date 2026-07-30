package com.tejaslamba.vanillacore.features;

import com.tejaslamba.vanillacore.VanillaCorePlugin;
import com.tejaslamba.vanillacore.feature.BaseFeature;
import com.tejaslamba.vanillacore.feature.RoofFeature;
import com.tejaslamba.vanillacore.listener.RoofLimitListener;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class AntiOverworldRoofFeature extends BaseFeature implements RoofFeature {

    private static final int DEFAULT_MAX_Y = 256;
    private static final String DEFAULT_ACTION = "teleport";

    private RoofLimitListener listener;
    private int maxY = DEFAULT_MAX_Y;
    private String action = DEFAULT_ACTION;
    private boolean blockPlacement = true;

    @Override
    public void onEnable(VanillaCorePlugin plugin) {
        listener = new RoofLimitListener(plugin, AntiOverworldRoofFeature.class,
                World.Environment.NORMAL, "smp.bypass.overworldroof", "anti-overworld-roof.blocked");
        super.onEnable(plugin);
        loadSettings();
    }

    @Override
    public void reload() {
        super.reload();
        loadSettings();
    }

    private void loadSettings() {
        maxY = plugin.getConfigManager().get().getInt(getConfigPath() + ".max-y", DEFAULT_MAX_Y);
        action = plugin.getConfigManager().get().getString(getConfigPath() + ".action", DEFAULT_ACTION);
        blockPlacement = plugin.getConfigManager().get()
                .getBoolean(getConfigPath() + ".block-placement", true);
    }

    public int getMaxY() {
        return maxY;
    }

    @Override
    public String getAction() {
        return action;
    }

    @Override
    public boolean isBlockPlacement() {
        return blockPlacement;
    }

    // ponytail: the overworld has no vanilla ceiling exploit, so the limit is admin-set.
    @Override
    public int getCeiling(World world) {
        return maxY;
    }

    @Override
    public Listener getListener() {
        return listener;
    }

    @Override
    public int getDisplayOrder() {
        return 40;
    }

    @Override
    public String getName() {
        return "Anti Overworld Roof";
    }

    @Override
    public String getConfigPath() {
        return "features.anti-overworld-roof";
    }

    @Override
    public ItemStack getMenuItem() {
        return createMenuItem(Material.GRASS_BLOCK,
                plugin.getMessageManager().getRaw("feature-menus.anti-overworld-roof.name"),
                plugin.getMessageManager().getRaw("feature-menus.anti-overworld-roof.description"));
    }

    @Override
    public List<String> getMenuLore() {
        List<String> lore = new ArrayList<>();
        lore.add(plugin.getMessageManager().getRaw(enabled ? "feature.enabled" : "feature.disabled"));
        lore.add("");
        lore.add(plugin.getMessageManager().getRaw("feature-menus.anti-overworld-roof.max-y")
                .replace("<max_y>", String.valueOf(maxY)));
        lore.add(plugin.getMessageManager().getRaw("feature-menus.anti-overworld-roof.action")
                .replace("<action>", action));
        lore.add("");
        lore.add(plugin.getMessageManager().getRaw("feature-menus.shared.left-click-toggle"));
        return lore;
    }

    @Override
    public void onLeftClick(Player player) {
        toggleDefault(player);
    }
}
