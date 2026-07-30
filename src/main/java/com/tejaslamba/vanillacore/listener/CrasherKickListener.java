package com.tejaslamba.vanillacore.listener;

import com.tejaslamba.vanillacore.VanillaCorePlugin;
import com.tejaslamba.vanillacore.features.CrasherKickFeature;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.inventory.InventoryCreativeEvent;
import org.bukkit.event.player.PlayerEditBookEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;

// ponytail: API-visible payload vectors only (book/creative/sign). Raw packet-level
// crashers need ProtocolLib — same dependency the anti-seed-cracking and health
// indicator TODOs are blocked on. Add a packet listener there when ProtocolLib lands.
public class CrasherKickListener implements Listener {

    private static final String BYPASS_PERMISSION = "smp.bypass.crasherkick";

    private final VanillaCorePlugin plugin;

    public CrasherKickListener(VanillaCorePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onPlayerEditBook(PlayerEditBookEvent event) {
        CrasherKickFeature feature = activeFeature(event.getPlayer());
        if (feature == null) {
            return;
        }

        BookMeta meta = event.getNewBookMeta();
        int size = 0;
        for (Component page : meta.pages()) {
            size += PlainTextComponentSerializer.plainText().serialize(page).length();
        }

        if (size <= feature.getMaxPayloadBytes()) {
            return;
        }

        event.setCancelled(true);
        act(feature, event.getPlayer(), "book", size);
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onInventoryCreative(InventoryCreativeEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        CrasherKickFeature feature = activeFeature(player);
        if (feature == null) {
            return;
        }

        ItemStack cursor = event.getCursor();
        if (cursor == null || cursor.getItemMeta() == null) {
            return;
        }

        int size = cursor.getItemMeta().getAsString().length();
        if (size <= feature.getMaxPayloadBytes()) {
            return;
        }

        event.setCancelled(true);
        act(feature, player, "creative-item", size);
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onSignChange(SignChangeEvent event) {
        CrasherKickFeature feature = activeFeature(event.getPlayer());
        if (feature == null) {
            return;
        }

        int size = 0;
        for (Component line : event.lines()) {
            if (line != null) {
                size += PlainTextComponentSerializer.plainText().serialize(line).length();
            }
        }

        if (size <= feature.getMaxPayloadBytes()) {
            return;
        }

        event.setCancelled(true);
        act(feature, event.getPlayer(), "sign", size);
    }

    private CrasherKickFeature activeFeature(Player player) {
        CrasherKickFeature feature = plugin.getFeatureManager().getFeature(CrasherKickFeature.class);
        if (feature == null || !feature.isEnabled() || player.hasPermission(BYPASS_PERMISSION)) {
            return null;
        }
        return feature;
    }

    private void act(CrasherKickFeature feature, Player player, String vector, int size) {
        plugin.getLogger().warning("Crasher Kick - Oversized " + vector + " payload (" + size
                + " bytes) from " + player.getName());

        if (feature.isKickPlayer()) {
            player.kick(plugin.getMessageManager().get("crasher-kick.kicked"));
        } else {
            player.sendMessage(plugin.getMessageManager().get("crasher-kick.blocked"));
        }
    }
}
