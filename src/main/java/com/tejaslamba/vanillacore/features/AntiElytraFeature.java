package com.tejaslamba.vanillacore.features;

import com.tejaslamba.vanillacore.VanillaCorePlugin;
import com.tejaslamba.vanillacore.feature.BaseFeature;
import com.tejaslamba.vanillacore.listener.AntiElytraListener;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class AntiElytraFeature extends BaseFeature {

    private static final String DEFAULT_MODE = "combat-only";

    private AntiElytraListener listener;
    private String mode = DEFAULT_MODE;
    private List<String> worlds = new ArrayList<>();

    @Override
    public void onEnable(VanillaCorePlugin plugin) {
        listener = new AntiElytraListener(plugin);
        super.onEnable(plugin);
        loadSettings();
    }

    @Override
    public void reload() {
        super.reload();
        loadSettings();
    }

    private void loadSettings() {
        mode = plugin.getConfigManager().get().getString(getConfigPath() + ".mode", DEFAULT_MODE);
        worlds = plugin.getConfigManager().get().getStringList(getConfigPath() + ".worlds");
    }

    public String getMode() {
        return mode;
    }

    public List<String> getWorlds() {
        return worlds;
    }

    @Override
    public Listener getListener() {
        return listener;
    }

    @Override
    public int getDisplayOrder() {
        return 37;
    }

    @Override
    public String getName() {
        return "Anti Elytra";
    }

    @Override
    public String getConfigPath() {
        return "features.anti-elytra";
    }

    @Override
    public ItemStack getMenuItem() {
        return createMenuItem(Material.ELYTRA,
                plugin.getMessageManager().getRaw("feature-menus.anti-elytra.name"),
                plugin.getMessageManager().getRaw("feature-menus.anti-elytra.description"));
    }

    @Override
    public List<String> getMenuLore() {
        List<String> lore = new ArrayList<>();
        lore.add(plugin.getMessageManager().getRaw(enabled ? "feature.enabled" : "feature.disabled"));
        lore.add("");
        lore.add(plugin.getMessageManager().getRaw("feature-menus.anti-elytra.mode")
                .replace("<mode>", mode));
        lore.add("");
        lore.add(plugin.getMessageManager().getRaw("feature-menus.shared.left-click-toggle"));
        return lore;
    }

    @Override
    public void onLeftClick(Player player) {
        toggleDefault(player);
    }
}
