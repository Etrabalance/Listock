package market.application.repository;

import market.domain.Account;

public interface Authentication {
    Account login(String login, String password);
    void create(Account account, String password);
}
