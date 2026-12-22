package market.application.accounts;

import market.domain.*;

public class AccountValidator {
    public static void validate(Account account, String password) {
        if (!account.login().matches("[a-zA-Z0-9_]{3,30}") || account.login().equalsIgnoreCase("admin"))
            throw new MarketException("Логин занят или недопустим. Используйте 3–30 латинских букв, цифр или _.");
        if (account.name().isBlank() || account.name().length() > 60)
            throw new MarketException("Введите имя длиной до 60 символов.");
        if (account.id() == 0 || !password.isEmpty()) {
            if (password.isBlank() || password.length() < 6 || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
                throw new MarketException("Пароль должен содержать от 6 символов до 72 байт.");
        }
        if (account.role() == Role.ADMIN) throw new MarketException("Администратор уже существует.");
    }
}
