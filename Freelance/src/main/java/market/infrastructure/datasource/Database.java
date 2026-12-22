package market.infrastructure.datasource;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.Properties;
import market.domain.MarketException;

public final class Database {
    private static final Database INSTANCE = new Database();
    private DatabaseBuilder.Settings settings;

    private Database() {}

    private InputStream openConfig() throws IOException {
        // В IDE читаем исходный файл, в собранном приложении — ресурс.
        Path path = Path.of("src", "main", "resources", "db.properties");
        if (Files.isRegularFile(path)) return Files.newInputStream(path);

        InputStream resource = Database.class.getResourceAsStream("/db.properties");
        if (resource == null)
            throw new MarketException("Не найден db.properties. Проверьте путь: " + path.toAbsolutePath());
        return resource;
    }

    private DatabaseBuilder.Settings loadSettings() {
        Properties config = new Properties();
        try (InputStream file = openConfig()) {
            config.load(new InputStreamReader(file, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new MarketException("Не удалось прочитать db.properties.", e);
        }

        // Для учебной базы Run.cmd передаёт свои настройки.
        var env = System.getenv();
        return new DatabaseBuilder()
                .url(env.getOrDefault("DB_URL", config.getProperty("db.url")))
                .user(env.getOrDefault("DB_USER", config.getProperty("db.username")))
                .password(env.getOrDefault("DB_PASSWORD", config.getProperty("db.password")))
                .build();
    }

    public static Database getInstance() { return INSTANCE; }

    public synchronized Connection connect() throws SQLException {
        if (settings == null) settings = loadSettings();
        return DriverManager.getConnection(settings.url(), settings.user(), settings.password());
    }
}
