package ru.lowsk.guests.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import ru.lowsk.guests.core.Guests;
import ru.lowsk.guests.utils.Debug;

import java.util.Map;

/**
 * Команда помощи и доброты
 *
 * @author lowsk
 */
public final class HelpCommand extends AbstractCommand {
    /**
     * Отправитель
     */
    public static final String NAME = "help";

    /**
     * Описание команды
     */
    public static final String DESCRIPTION = "Выводит помогающую информацию";
    /**
     * The help messages
     */
    protected static Map<String, Object> getHelpMessages() {
        return Guests.getPluginData().getFormattingConfig().getConfig().getConfigurationSection("Help").getValues(false);
    }
    /**
     * Сообщение об использовании
     */
    protected static String getMyUsageMessage() {
        return Guests.getPluginData().getFormattingConfig().getConfig().getString("Help.help");
    }

    /**
     * Конструктор
     *
     * @param sender отправитель
     */
    public HelpCommand(CommandSender sender) {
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
        if (!this.hasPermission()) {
            Debug.print(getNoPermissionsMessage(), sender::sendMessage);
            return;
        }

        getHelpMessages().forEach((key, value) -> {
            if (sender.hasPermission("guests." + key))
                Debug.print(value.toString(), sender::sendMessage);
        });
    }
}
