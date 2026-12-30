package ru.lowsk.guests.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import ru.lowsk.guests.core.Guests;
import ru.lowsk.guests.utils.Debug;

import java.util.List;

/**
 * Команда помощи и доброты
 *
 * @author lowsk
 */
public final class ReloadCommand extends AbstractCommand {
    /**
     * Отправитель
     */
    public static final String NAME = "reload";

    /**
     * Описание команды
     */
    public static final String DESCRIPTION = "Перезагружает конфиги";
    /**
     * Сообщение при добавлении гостя
     */
    protected static List<String> getConfigReloadMessage() {
        return Guests.getPluginData().getFormattingConfig().getConfig().getStringList("ReloadCommand.config-reload-message");
    }
    /**
     * Сообщение использования
     */
    protected static String getMyUsageMessage() {
        return Guests.getPluginData().getFormattingConfig().getConfig().getString("Help.reload");
    }

    /**
     * Конструктор
     *
     * @param sender отправитель
     */
    public ReloadCommand(CommandSender sender) {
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

        try {
            Guests.getPluginData().getInstance().loadSettings();
            ru.lowsk.guests.data.InitEventsData.update();
            for (String file : List.of("players.yml", "config.yml", "formatting.yml", "listeners.yml"))
                Debug.print(getConfigReloadMessage(), sender::sendMessage, file);
        } catch (Exception error) {
            sender.sendMessage("Ошибка перезагрузки Guests. Проверьте консоль.");
            Guests.getPluginData().getInstance().getLogger().log(java.util.logging.Level.SEVERE, "Reload failed", error);
        }
    }
}
