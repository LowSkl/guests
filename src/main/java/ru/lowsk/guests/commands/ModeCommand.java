package ru.lowsk.guests.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.lowsk.guests.core.DataBase;
import ru.lowsk.guests.core.Guests;
import ru.lowsk.guests.utils.Debug;

import java.util.List;

/**
 * Команда помощи и доброты
 *
 * @author lowsk
 */
public final class ModeCommand extends AbstractCommand {
    /**
     * Отправитель
     */
    public static final String NAME = "mode";

    /**
     * Описание команды
     */
    public static final String DESCRIPTION = "Смена режима игрока";
    /**
     * Сообщение при добавлении гостя
     */
    protected static String getMyUsageMessage() {
        return Guests.getPluginData().getFormattingConfig().getConfig().getString("Help.mode");
    }
    /**
     * Сообщение при добавлении гостя
     */
    protected static List<String> getSetGuestMessage() {
        return Guests.getPluginData().getFormattingConfig().getConfig().getStringList("ModeCommand.set-guest-message");
    }
    /**
     * Сообщение при удалении гостя
     */
    protected static List<String> getRemoveGuestMessage() {
        return Guests.getPluginData().getFormattingConfig().getConfig().getStringList("ModeCommand.remove-guest-message");
    }
    /**
     * Сообщение если человек уже гость
     */
    protected static List<String> getAlreadyGuestMessage() {
        return Guests.getPluginData().getFormattingConfig().getConfig().getStringList("ModeCommand.already-guest-message");
    }
    /**
     * Сообщение если человек уже не гость
     */
    protected static List<String> getAlreadyNotGuestMessage() {
        return Guests.getPluginData().getFormattingConfig().getConfig().getStringList("ModeCommand.already-not-guest-message");
    }
    /**
     * Конструктор
     *
     * @param sender отправитель
     */
    public ModeCommand(CommandSender sender) {
        super(sender, NAME, DESCRIPTION, getMyUsageMessage());
    }

    /**
     * Запустить команду
     *
     * @param sender  отправитель
     * @param command команда
     * @param label   имя команды
     * @param args    аргументики
     */
    @Override
    public void execute(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 3 || !(args[1].equals("set") || args[1].equals("remove"))) {
            sendUsage();
            return;
        }
        if (!hasPermission(args[1])) {
            Debug.print(getNoPermissionsMessage(), sender::sendMessage);
            return;
        }
        boolean guest = args[1].equals("set");
        for (int i = 2; i < args.length; i++) {
            String name = args[i];
            try {
                if (!DataBase.setGuest(name, guest)) {
                    Debug.print(guest ? getAlreadyGuestMessage() : getAlreadyNotGuestMessage(), sender::sendMessage, name);
                    continue;
                }
            } catch (Exception error) {
                Guests.getPluginData().getInstance().getLogger().log(java.util.logging.Level.SEVERE,
                        "Ошибка сохранения списка игроков", error);
                sender.sendMessage("Не удалось сохранить статус " + name);
                continue;
            }
            Player player = Bukkit.getPlayerExact(name);
            if (player != null && !guest) {
                player.setCollidable(true);
                var world = Bukkit.getWorld("world");
                if (world == null) world = Bukkit.getWorlds().getFirst();
                player.teleport(world.getSpawnLocation());
            }
            Debug.print(guest ? getSetGuestMessage() : getRemoveGuestMessage(), sender::sendMessage, name);
        }
    }
}
