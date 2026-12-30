package ru.lowsk.guests.core;

import lombok.Getter;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import ru.lowsk.guests.data.InitEventsData;
import ru.lowsk.guests.data.PluginData;
import ru.lowsk.guests.data.ServerData;
import ru.lowsk.guests.hooks.PlaceHolderHook;
import ru.lowsk.guests.utils.Config;
import ru.lowsk.guests.utils.Debug;

import java.io.InputStreamReader;
import java.util.List;
import java.util.Objects;

/**
 * Мейн плагина
 *
 * @author lowsk
 */
public final class Guests extends JavaPlugin {
    /**
     * Тута храним всю инфу плагина (инстанс, конфиги и тд)
     */
    @Getter
    private static PluginData pluginData;
    /**
     * Сообщение при загрузке плагина
     */
    protected static List<String> getLoadedMessage() {
        return pluginData.getFormattingConfig().getConfig().getStringList("Guests.loaded-message");
    }
    /**
     * Сообщение при включении плагина
     */
    protected static List<String> getEnabledMessage() {
        return pluginData.getFormattingConfig().getConfig().getStringList("Guests.enabled-message");
    }
    /**
     * Сообщение при выключении плагина
     */
    protected static List<String> getDisabledMessage() {
        return pluginData.getFormattingConfig().getConfig().getStringList("Guests.disabled-message");
    }
    /**
     * Тута храним всю инфу сервера (сервер, плагин менеджер и тд)
     */
    @Getter
    private static ServerData serverData;

    /**
     * До загрузки мира уже инициализируем конфиги и инстанс
     */
    public void loadSettings() throws java.sql.SQLException, java.io.IOException, org.bukkit.configuration.InvalidConfigurationException {
        if (!getDataFolder().exists())
            getDataFolder().mkdir();

        PluginData next = PluginData.builder()
                .instance(this)
                .mainConfig(new Config("config.yml", this))
                .formattingConfig(new Config("formatting.yml", this))
                .listenersConfig(new Config("listeners.yml", this))
                .configDataBase(new Config("players.yml", this))
                .backendPluginInfo(Objects.requireNonNull(YamlConfiguration.loadConfiguration(
                        new InputStreamReader(Objects.requireNonNull(getResource("plugin.yml"))))))
                .build();

        InitEventsData.validate(next.getListenersConfig().getConfig());
        DataBase.update(next.getMainConfig().getConfig(), next.getConfigDataBase().getConfigFile().toPath());
        pluginData = next;

        if (getLoadedMessage() != null && !getLoadedMessage().isEmpty())
            Debug.msg(getLoadedMessage(), Debug.LogLevel.INFO);
    }

    @Override
    public void onEnable() {
        try {
            loadSettings();
        } catch (Exception error) {
            throw new IllegalStateException("Guests configuration failed", error);
        }
        serverData = ServerData.builder()
                .server(this.getServer())
                .pluginManager(this.getServer().getPluginManager())
                .scheduler(this.getServer().getScheduler())
                .build();

        InitEventsData.update();

        Objects.requireNonNull(this.getCommand("guests")).setExecutor(new CommandHandler());
        Objects.requireNonNull(this.getCommand("guests")).setTabCompleter(new CompleterHandler());

        if (getServerData().getPluginManager().getPlugin("PlaceholderAPI") != null)
            new PlaceHolderHook().register();

        if (getEnabledMessage() != null && !getEnabledMessage().isEmpty())
            Debug.msg(getEnabledMessage(), Debug.LogLevel.INFO);
    }

    /**
     * Освобождаем обработчики и соединение с базой данных.
     */
    @Override
    public void onDisable() {
        if (pluginData == null) return;
        if (getDisabledMessage() != null && !getDisabledMessage().isEmpty())
            Debug.msg(getDisabledMessage(), Debug.LogLevel.INFO);

        InitEventsData.unregister();
        DataBase.close();

        pluginData = null;
        serverData = null;
    }
}
