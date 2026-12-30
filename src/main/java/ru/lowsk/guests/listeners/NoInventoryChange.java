package ru.lowsk.guests.listeners;

import com.destroystokyo.paper.event.player.PlayerPickupExperienceEvent;
import io.papermc.paper.event.player.PlayerPickItemEvent;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.event.player.PlayerAttemptPickupItemEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import ru.lowsk.guests.core.DataBase;
import ru.lowsk.guests.core.Guests;

/**
 * Класс запрета взаимодействия с блоками
 *
 * @author lowsk
 */
public final class NoInventoryChange extends Template implements Listener {
    private final boolean blockDrag;
    private final boolean blockSwap;

    public NoInventoryChange(ConfigurationSection section) {
        blockDrag = section.getBoolean("settings.blockDrag", true);
        blockSwap = section.getBoolean("settings.blockSwap", false);
    }

    /**
     * Сообщение взаимодействия с блоком
     */
    protected static String getChangeMessage() {
        return Guests.getPluginData().getFormattingConfig().getConfig().getString("NoInventoryChange.on-change-message");
    }

    /**
     * Сообщение взаимодействия с exp
     */
    protected static String getExpMessage() {
        return Guests.getPluginData().getFormattingConfig().getConfig().getString("NoInventoryChange.on-exp-message");
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (blockDrag && event.getWhoClicked() instanceof Player player && DataBase.isGuest(player))
            event.setCancelled(true);
    }

    @EventHandler
    public void onSwap(PlayerSwapHandItemsEvent event) {
        if (blockSwap && DataBase.isGuest(event.getPlayer()))
            event.setCancelled(true);
    }

    @EventHandler
    public void onSlot(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player))
            return;

        Player guest;
        if (!DataBase.isGuest(guest = player))
            return;

        if (getChangeMessage() != null && !getChangeMessage().isEmpty())
            sendTemplate(getChangeMessage(), guest::sendMessage, false);

        event.setCancelled(true);
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        Player guest;
        if (!DataBase.isGuest(guest = event.getPlayer()))
            return;

        if (getChangeMessage() != null && !getChangeMessage().isEmpty())
            sendTemplate(getChangeMessage(), guest::sendMessage, false);

        event.setCancelled(true);
    }

    @EventHandler
    public void onPick(PlayerPickItemEvent event) {
        Player guest;
        if (!DataBase.isGuest(guest = event.getPlayer()))
            return;

        if (getChangeMessage() != null && !getChangeMessage().isEmpty())
            sendTemplate(getChangeMessage(), guest::sendMessage, false);

        event.setCancelled(true);
    }

    @EventHandler
    public void onPickup(PlayerAttemptPickupItemEvent event) {
        Player guest;
        if (!DataBase.isGuest(guest = event.getPlayer()))
            return;

        if (getChangeMessage() != null && !getChangeMessage().isEmpty())
            sendTemplate(getChangeMessage(), guest::sendMessage, false);

        event.setCancelled(true);
    }

    @EventHandler
    public void onExp(PlayerPickupExperienceEvent event) {
        Player guest;
        if (!DataBase.isGuest(guest = event.getPlayer()))
            return;

        if (getExpMessage() != null && !getExpMessage().isEmpty())
            sendTemplate(getExpMessage(), guest::sendMessage, false);

        event.setCancelled(true);
    }
}
