package ru.lowsk.guests.data;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import ru.lowsk.guests.core.Guests;
import ru.lowsk.guests.listeners.*;

import java.util.Map;
import java.util.function.Function;
import org.bukkit.configuration.ConfigurationSection;
import ru.lowsk.guests.utils.Debug;

public final class InitEventsData {
    private static final Map<String, Function<ConfigurationSection, Listener>> LISTENERS = Map.of(
            "AdventureOnJoin", section -> new AdventureOnJoin(),
            "NoBlockInteraction", section -> new NoBlockInteraction(),
            "NoInteractions", NoInteractions::new,
            "CancelMobsEvents", section -> new CancelMobsEvents(),
            "NoInventoryChange", NoInventoryChange::new,
            "CancelSculkMechanics", section -> new CancelSculkMechanics(),
            "CancelHits", CancelHits::new,
            "MessageOnJoin", section -> new MessageOnJoin(),
            "RemoveCollision", section -> new RemoveCollision(),
            "NoHunger", section -> new NoHunger());

    public static void validate(FileConfiguration settings) {
        for (String key : settings.getKeys(false)) {
            if (!LISTENERS.containsKey(key)) continue;
            if (!settings.isBoolean(key + ".enableListener"))
                throw new IllegalArgumentException("Invalid listeners.yml: " + key);
            var options = settings.getConfigurationSection(key + ".settings");
            if (options != null) {
                for (String option : options.getKeys(false)) {
                    if (!options.isBoolean(option))
                        throw new IllegalArgumentException("Invalid listeners.yml: " + key + ".settings." + option);
                }
            }
        }
    }

    public static void update() {
        unregister();
        var data = Guests.getPluginData();
        var settings = data.getListenersConfig().getConfig();
        var messages = data.getFormattingConfig().getConfig();
        for (String key : settings.getKeys(false)) {
            if (!LISTENERS.containsKey(key)) continue;
            var section = settings.getConfigurationSection(key);
            boolean enabled = section.getBoolean("enableListener");
            String message = enabled ? "listener-start-message" : "listener-skip-message";
            Debug.msg(messages.getStringList("InitEventsData." + message), Debug.LogLevel.INFO, key);
            if (!enabled) continue;
            var options = section.getConfigurationSection("settings");
            if (options != null) {
                var lines = messages.getStringList("InitEventsData.settings-parse-message");
                options.getValues(false).forEach((option, value) ->
                        Debug.msg(lines, Debug.LogLevel.INFO, option, value));
            }
            Listener listener = LISTENERS.get(key).apply(section);
            Guests.getServerData().getPluginManager().registerEvents(listener, data.getInstance());
        }
    }

    public static void unregister() {
        HandlerList.unregisterAll(Guests.getPluginData().getInstance());
    }
}
