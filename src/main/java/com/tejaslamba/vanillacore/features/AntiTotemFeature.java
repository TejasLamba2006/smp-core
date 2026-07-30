package com.tejaslamba.vanillacore.features;

import com.tejaslamba.vanillacore.VanillaCorePlugin;
import com.tejaslamba.vanillacore.feature.BaseFeature;
import com.tejaslamba.vanillacore.listener.AntiTotemListener;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class AntiTotemFeature extends BaseFeature {

    private static final String DEFAULT_MODE = "combat-only";
    private static final int DEFAULT_MAX_PER_LIFE = 1;

    private AntiTotemListener listener;
    private String mode = DEFAULT_MODE;
    private int maxPerLife = DEFAULT_MAX_PER_LIFE;

    @Override
    public void onEnable(VanillaCorePlugin plugin) {
        listener = new AntiTotemListener(plugin);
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
        mode = plugin.getConfigManager().get().getString(getConfigPath() + ".mode", DEFAULT_MODE);
        maxPerLife = plugin.getConfigManager().get()
                .getInt(getConfigPath() + ".max-per-life", DEFAULT_MAX_PER_LIFE);
    }

    public String getMode() {
        return mode;
    }

    public int getMaxPerLife() {
        return maxPerLife;
    }

    @Override
    public Listener getListener() {
        return listener;
    }

    @Override
    public int getDisplayOrder() {
        return 38;
    }

    @Override
    public String getName() {
        return "Anti Totem";
    }

    @Override
    public String getConfigPath() {
        return "features.anti-totem";
    }

    @Override
    public ItemStack getMenuItem() {
        return createMenuItem(Material.TOTEM_OF_UNDYING,
                plugin.getMessageManager().getRaw("feature-menus.anti-totem.name"),
                plugin.getMessageManager().getRaw("feature-menus.anti-totem.description"));
    }

    @Override
    public List<String> getMenuLore() {
        List<String> lore = new ArrayList<>();
        lore.add(plugin.getMessageManager().getRaw(enabled ? "feature.enabled" : "feature.disabled"));
        lore.add("");
        lore.add(plugin.getMessageManager().getRaw("feature-menus.anti-totem.mode")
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
