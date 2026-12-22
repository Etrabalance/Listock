package market.infrastructure.repository;

import java.sql.*;
import java.util.*;
import market.domain.MarketException;
import market.infrastructure.datasource.Database;

class Sql {
    interface Mapper<T> {
        T map(ResultSet row) throws SQLException;
    }

    static <T> List<T> query(String sql, Mapper<T> mapper, Object... args) {
        try (Connection db = Database.getInstance().connect();
             PreparedStatement statement = db.prepareStatement(sql)) {
            bind(statement, args);
            try (ResultSet rows = statement.executeQuery()) {
                List<T> result = new ArrayList<>();
                while (rows.next()) result.add(mapper.map(rows));
                return result;
            }
        } catch (SQLException e) {
            throw error(e);
        }
    }

    static void execute(String sql, Object... args) {
        try (Connection db = Database.getInstance().connect();
             PreparedStatement statement = db.prepareStatement(sql)) {
            bind(statement, args);
            if (statement.executeUpdate() == 0)
                throw new MarketException("Запись изменилась или удалена. Обновите список.");
        } catch (SQLException e) {
            throw error(e);
        }
    }

    private static void bind(PreparedStatement statement, Object[] args) throws SQLException {
        for (int i = 0; i < args.length; i++) statement.setObject(i + 1, args[i]);
    }

    private static MarketException error(SQLException e) {
        String message = switch (String.valueOf(e.getSQLState())) {
            case "23505" -> "Этот логин уже занят.";
            case "P0010" -> "Выберите категорию из списка.";
            case "23503" -> "Проверьте связанные заказы и пользователей.";
            case "42P01", "42883" -> "Проверьте таблицы и расширение pgcrypto.";
            default -> "Ошибка PostgreSQL (" + e.getSQLState() + "). Проверьте подключение.";
        };
        return new MarketException(message, e);
    }
}
