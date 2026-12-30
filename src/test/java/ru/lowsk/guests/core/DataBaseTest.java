package ru.lowsk.guests.core;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class DataBaseTest {
    @TempDir Path directory;
    private final YamlConfiguration config = new YamlConfiguration();

    @AfterEach
    void close() {
        DataBase.close();
    }

    @ParameterizedTest
    @ValueSource(strings = {"YAML", "SQLite"})
    void accessSurvivesRestartAndRevocation(String method) throws Exception {
        Path file = directory.resolve("players.yml");
        Files.writeString(file, "AllowedPlayers: []");
        config.set("method", method);
        DataBase.update(config, file);
        assertTrue(DataBase.setGuest("Steve", false));
        assertFalse(DataBase.setGuest("STEVE", false));
        assertTrue(DataBase.setGuest("Alex", false));
        DataBase.close();
        DataBase.update(config, file);
        assertFalse(DataBase.isGuest("steve"));
        assertTrue(DataBase.setGuest("Steve", true));
        DataBase.close();
        DataBase.update(config, file);
        assertTrue(DataBase.isGuest("Steve"));
        assertFalse(DataBase.isGuest("Alex"));
    }

    @Test
    void externalEditsSurviveAndFailedReloadKeepsAccess() throws Exception {
        Path file = directory.resolve("players.yml");
        Files.writeString(file, "AllowedPlayers: [Steve]");
        DataBase.update(config, file);
        String edited = "AllowedPlayers: [Steve, Alex]";
        Files.writeString(file, edited);
        assertThrows(IOException.class, () -> DataBase.setGuest("Bob", false));
        assertEquals(edited, Files.readString(file));
        assertTrue(DataBase.isGuest("Bob"));
        DataBase.update(config, file);
        Files.writeString(file, "AllowedPlayers: [");
        assertThrows(InvalidConfigurationException.class, () -> DataBase.update(config, file));
        assertFalse(DataBase.isGuest("Alex"));
    }
}
