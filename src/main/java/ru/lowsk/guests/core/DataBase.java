package ru.lowsk.guests.core;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.configuration.InvalidConfigurationException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

public final class DataBase {
    private static volatile Set<String> allowed = Set.of();
    private static Connection connection;
    private static Path yamlFile;
    private static String loadedYaml;

    public static void update(FileConfiguration settings, Path file) throws SQLException, IOException, InvalidConfigurationException {
        String method = settings.getString("method", "YAML").toUpperCase(Locale.ROOT);
        String name = settings.getString("name", "players");
        Connection next = switch (method) {
            case "YAML" -> null;
            case "SQLITE" -> DriverManager.getConnection("jdbc:sqlite:" + file.resolveSibling(name + ".db"));
            case "MYSQL" -> DriverManager.getConnection("jdbc:mysql://" + settings.getString("address") + "/" + name,
                    settings.getString("user-name"), settings.getString("user-password"));
            default -> throw new IllegalArgumentException("Unknown database method: " + method);
        };
        TreeSet<String> names = new TreeSet<>();
        String snapshot = null;
        if (next == null) {
            YamlConfiguration players = new YamlConfiguration();
            snapshot = Files.readString(file);
            players.loadFromString(snapshot);
            if (!players.isList("AllowedPlayers"))
                throw new IllegalArgumentException("Missing AllowedPlayers list");
            for (String player : players.getStringList("AllowedPlayers"))
                names.add(player.toLowerCase(Locale.ROOT));
        } else {
            try (var statement = next.createStatement()) {
                statement.executeUpdate("CREATE TABLE IF NOT EXISTS players (name TEXT NOT NULL)");
                try (var rows = statement.executeQuery("SELECT name FROM players")) {
                    while (rows.next()) names.add(rows.getString(1).toLowerCase(Locale.ROOT));
                }
            } catch (SQLException error) {
                next.close();
                throw error;
            }
        }
        closeConnection();
        connection = next;
        yamlFile = file;
        loadedYaml = snapshot;
        allowed = Set.copyOf(names);
    }

    private static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException error) {
                Guests.getPluginData().getInstance().getLogger().warning(error.getMessage());
            }
            connection = null;
        }
    }

    public static void close() {
        closeConnection();
        loadedYaml = null;
        allowed = Set.of();
    }

    public static boolean setGuest(String player, boolean guest) throws SQLException, IOException {
        String name = player.toLowerCase(Locale.ROOT);
        if (connection == null && !Files.readString(yamlFile).equals(loadedYaml))
            throw new IOException("players.yml changed on disk. Run /gs reload before editing.");
        TreeSet<String> updated = new TreeSet<>(allowed);
        boolean changed = guest ? updated.remove(name) : updated.add(name);
        if (!changed) return false;

        if (connection == null) {
            YamlConfiguration data = new YamlConfiguration();
            try {
                data.loadFromString(loadedYaml);
            } catch (InvalidConfigurationException error) {
                throw new IOException(error);
            }
            data.set("AllowedPlayers", java.util.List.copyOf(updated));
            Path temp = Files.createTempFile(yamlFile.getParent(), "players", ".tmp");
            try {
                String saved = data.saveToString();
                Files.writeString(temp, saved);
                if (!Files.readString(yamlFile).equals(loadedYaml))
                    throw new IOException("players.yml changed while saving. Run /gs reload.");
                Files.move(temp, yamlFile, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                loadedYaml = saved;
            } finally {
                Files.deleteIfExists(temp);
            }
        } else {
            String sql = guest ? "DELETE FROM players WHERE LOWER(name) = ?" : "INSERT INTO players (name) VALUES (?)";
            try (var statement = connection.prepareStatement(sql)) {
                statement.setString(1, name);
                statement.executeUpdate();
            }
        }
        allowed = Set.copyOf(updated);
        return true;
    }

    public static boolean isGuest(Player player) {
        return isGuest(player.getName());
    }

    public static boolean isGuest(String player) {
        return !allowed.contains(player.toLowerCase(Locale.ROOT));
    }
}
