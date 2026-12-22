package market.application.repository;

import java.util.List;
import market.domain.Account;

public interface Accounts {
    List<Account> all();
    void update(Account account, String password);
    void delete(int id);
}
