package market.infrastructure.repository;

import java.util.List;
import java.sql.*;
import market.domain.*;
import market.application.repository.*;

public class JdbcAccounts implements Accounts, Authentication {
    private Account read(ResultSet row) throws SQLException {
        return new Account(row.getInt("id"), row.getString("login"),
                row.getString("name"), Role.valueOf(row.getString("role")));
    }

    public Account login(String login, String password) {
        return Sql.query("""
                SELECT id, login, name, role FROM users
                WHERE lower(login)=lower(?) AND password_hash=crypt(?, password_hash)
                """, this::read, login, password).stream().findFirst()
                .orElseThrow(() -> new MarketException("Неверный логин или пароль."));
    }

    public List<Account> all() {
        return Sql.query("SELECT id, login, name, role FROM users ORDER BY id", this::read);
    }

    public void create(Account user, String password) {
        Sql.execute("""
                INSERT INTO users(login, name, role, password_hash)
                VALUES (?, ?, ?, crypt(?, gen_salt('bf', 10)))
                """, user.login(), user.name(), user.role().name(), password);
    }

    public void update(Account user, String password) {
        Sql.execute("""
                UPDATE users SET login=?, name=?,
                password_hash=CASE WHEN ?='' THEN password_hash ELSE crypt(?, gen_salt('bf', 10)) END
                WHERE id=? AND role=? AND role <> 'ADMIN'
                """, user.login(), user.name(), password, password, user.id(), user.role().name());
    }

    public void delete(int id) {
        Sql.execute("DELETE FROM users WHERE id=? AND role <> 'ADMIN'", id);
    }
}
