package ru.lowsk.guests.listeners;

import io.papermc.paper.event.player.PlayerItemFrameChangeEvent;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.*;
import ru.lowsk.guests.core.DataBase;
import ru.lowsk.guests.core.Guests;

/**
 * Класс запрета взаимодействия с блоками
 *
 * @author lowsk
 */
public final class NoInteractions extends Template implements Listener {
    private final ConfigurationSection settings;

    public NoInteractions(ConfigurationSection settings) {
        this.settings = settings;
    }

    private boolean allow(String key) {
        return settings.getBoolean("settings." + key, true);
    }

    /**
     * Сообщение взаимодействия с блоком
     */
    protected static String getInteractMessage() {
        return Guests.getPluginData().getFormattingConfig().getConfig().getString("NoInteractions.on-interaction-message");
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player guest;
        if (!DataBase.isGuest(guest = event.getPlayer()))
            return;

        Block block = event.getClickedBlock();
        if (block == null) {
            if (allow("allowAir")) return;
        } else if (allows(event.getAction(), block.getType())) {
            return;
        }

        event.setCancelled(true);
        if (getInteractMessage() != null && !getInteractMessage().isEmpty())
            sendTemplate(getInteractMessage(), guest::sendMessage, false);
    }

    boolean allows(Action action, Material type) {
        String name = type.name();
        if (action == Action.PHYSICAL)
            return name.endsWith("_PRESSURE_PLATE") && allow("allowPressurePlates");
        if (action == Action.RIGHT_CLICK_BLOCK) {
            if (name.endsWith("_TRAPDOOR")) return allow("allowTrapdoors");
            if (name.endsWith("_DOOR")) return allow("allowDoors");
            if (name.equals("CHEST") || name.endsWith("_CHEST")) return allow("allowChests");
            if (name.equals("BARREL")) return allow("allowBarrels");
            if (name.equals("LECTERN")) return allow("allowLecterns");
        }
        return allow("allowOrdinaryBlocks") && !type.asBlockType().isInteractable();
    }

    @EventHandler
    public void onEntityInteract(PlayerInteractEntityEvent event) {
        Player guest;
        if (!DataBase.isGuest(guest = event.getPlayer()))
            return;

        if (event.getRightClicked() instanceof Player)
            return;

        if (getInteractMessage() != null && !getInteractMessage().isEmpty())
            sendTemplate(getInteractMessage(), guest::sendMessage, false);

        event.setCancelled(true);
    }

    @EventHandler
    public void atEntityInteract(PlayerInteractAtEntityEvent event) {
        Player guest;
        if (!DataBase.isGuest(guest = event.getPlayer()))
            return;

        if (event.getRightClicked() instanceof Player)
            return;

        if (getInteractMessage() != null && !getInteractMessage().isEmpty())
            sendTemplate(getInteractMessage(), guest::sendMessage, false);

        event.setCancelled(true);
    }

    @EventHandler
    public void onFrameInteract(PlayerItemFrameChangeEvent event) {
        Player guest;
        if (!DataBase.isGuest(guest = event.getPlayer()))
            return;

        if (getInteractMessage() != null && !getInteractMessage().isEmpty())
            sendTemplate(getInteractMessage(), guest::sendMessage, false);

        event.setCancelled(true);
    }

    @EventHandler
    public void onLecternBookInteract(PlayerTakeLecternBookEvent event) {
        Player guest;
        if (!DataBase.isGuest(guest = event.getPlayer()))
            return;

        if (getInteractMessage() != null && !getInteractMessage().isEmpty())
            sendTemplate(getInteractMessage(), guest::sendMessage, false);

        event.setCancelled(true);
    }

    @EventHandler
    public void onBucketFill(PlayerBucketFillEvent event) {
        Player guest;
        if (!DataBase.isGuest(guest = event.getPlayer()))
            return;

        if (getInteractMessage() != null && !getInteractMessage().isEmpty())
            sendTemplate(getInteractMessage(), guest::sendMessage, false);

        event.setCancelled(true);
    }

    @EventHandler
    public void onBucketEmpty(PlayerBucketEmptyEvent event) {
        Player guest;
        if (!DataBase.isGuest(guest = event.getPlayer()))
            return;

        if (getInteractMessage() != null && !getInteractMessage().isEmpty())
            sendTemplate(getInteractMessage(), guest::sendMessage, false);

        event.setCancelled(true);
    }
}
