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

public class AntiNetherRoofFeature extends BaseFeature implements RoofFeature {

    private static final String DEFAULT_ACTION = "teleport";

    private RoofLimitListener listener;
    private String action = DEFAULT_ACTION;
    private boolean blockPlacement = true;

    @Override
    public void onEnable(VanillaCorePlugin plugin) {
        listener = new RoofLimitListener(plugin, AntiNetherRoofFeature.class,
                World.Environment.NETHER, "smp.bypass.netherroof", "anti-nether-roof.blocked");
        super.onEnable(plugin);
        loadSettings();
    }

    @Override
    public void reload() {
        super.reload();
        loadSettings();
    }

    private void loadSettings() {
        action = plugin.getConfigManager().get().getString(getConfigPath() + ".action", DEFAULT_ACTION);
        blockPlacement = plugin.getConfigManager().get()
                .getBoolean(getConfigPath() + ".block-placement", true);
    }

    @Override
    public String getAction() {
        return action;
    }

    @Override
    public boolean isBlockPlacement() {
        return blockPlacement;
    }

    // ponytail: the nether ceiling is the world's own logical height, no config knob needed.
    @Override
    public int getCeiling(World world) {
        return world.getLogicalHeight();
    }

    @Override
    public Listener getListener() {
        return listener;
    }

    @Override
    public int getDisplayOrder() {
        return 39;
    }

    @Override
    public String getName() {
        return "Anti Nether Roof";
    }

    @Override
    public String getConfigPath() {
        return "features.anti-nether-roof";
    }

    @Override
    public ItemStack getMenuItem() {
        return createMenuItem(Material.NETHERRACK,
                plugin.getMessageManager().getRaw("feature-menus.anti-nether-roof.name"),
                plugin.getMessageManager().getRaw("feature-menus.anti-nether-roof.description"));
    }

    @Override
    public List<String> getMenuLore() {
        List<String> lore = new ArrayList<>();
        lore.add(plugin.getMessageManager().getRaw(enabled ? "feature.enabled" : "feature.disabled"));
        lore.add("");
        lore.add(plugin.getMessageManager().getRaw("feature-menus.anti-nether-roof.action")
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
