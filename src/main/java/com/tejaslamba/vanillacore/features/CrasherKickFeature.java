package com.tejaslamba.vanillacore.features;

import com.tejaslamba.vanillacore.VanillaCorePlugin;
import com.tejaslamba.vanillacore.feature.BaseFeature;
import com.tejaslamba.vanillacore.listener.CrasherKickListener;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class CrasherKickFeature extends BaseFeature {

    private static final int DEFAULT_MAX_PAYLOAD_BYTES = 32_000;
    private static final boolean DEFAULT_KICK = true;

    private CrasherKickListener listener;
    private int maxPayloadBytes = DEFAULT_MAX_PAYLOAD_BYTES;
    private boolean kickPlayer = DEFAULT_KICK;

    @Override
    public void onEnable(VanillaCorePlugin plugin) {
        listener = new CrasherKickListener(plugin);
        super.onEnable(plugin);
        loadSettings();
    }

    @Override
    public void reload() {
        super.reload();
        loadSettings();
    }

    private void loadSettings() {
        maxPayloadBytes = plugin.getConfigManager().get()
                .getInt(getConfigPath() + ".max-payload-bytes", DEFAULT_MAX_PAYLOAD_BYTES);
        kickPlayer = plugin.getConfigManager().get()
                .getBoolean(getConfigPath() + ".kick", DEFAULT_KICK);
    }

    public int getMaxPayloadBytes() {
        return maxPayloadBytes;
    }

    public boolean isKickPlayer() {
        return kickPlayer;
    }

    @Override
    public Listener getListener() {
        return listener;
    }

    @Override
    public int getDisplayOrder() {
        return 41;
    }

    @Override
    public String getName() {
        return "Crasher Kick";
    }

    @Override
    public String getConfigPath() {
        return "features.crasher-kick";
    }

    @Override
    public ItemStack getMenuItem() {
        return createMenuItem(Material.BARRIER,
                plugin.getMessageManager().getRaw("feature-menus.crasher-kick.name"),
                plugin.getMessageManager().getRaw("feature-menus.crasher-kick.description"));
    }

    @Override
    public List<String> getMenuLore() {
        List<String> lore = new ArrayList<>();
        lore.add(plugin.getMessageManager().getRaw(enabled ? "feature.enabled" : "feature.disabled"));
        lore.add("");
        lore.add(plugin.getMessageManager().getRaw("feature-menus.crasher-kick.max-payload")
                .replace("<bytes>", String.valueOf(maxPayloadBytes)));
        lore.add("");
        lore.add(plugin.getMessageManager().getRaw("feature-menus.shared.left-click-toggle"));
        return lore;
    }

    @Override
    public void onLeftClick(Player player) {
        toggleDefault(player);
    }
}
