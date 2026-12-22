package market.application.service;

import java.util.List;
import market.application.catalog.categories.Categories;
import market.application.accounts.AccountValidator;
import market.application.members.Member;
import market.application.repository.*;
import market.domain.*;
import market.domain.job.Job;
import market.domain.board.Board;
import market.domain.brief.Brief;
import market.domain.search.Search;

public class Market {
    private final Authentication auth;
    private final Accounts accounts;
    private final Jobs jobs;
    private Member member;

    public Market(Authentication auth, Accounts accounts, Jobs jobs) {
        this.auth = auth;
        this.accounts = accounts;
        this.jobs = jobs;
    }

    public Member login(String login, String password) {
        member = null;
        if (password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            throw new MarketException("Слишком длинный пароль.");
        member = Member.from(auth.login(login.strip(), password));
        return member;
    }

    public void logout() { member = null; }

    private void require(boolean allowed) {
        if (!allowed) throw new MarketException("Действие недоступно.");
    }

    private Account me() {
        require(member != null);
        return member.account();
    }

    public void saveAccount(Account account, String password) {
        AccountValidator.validate(account, password);
        if (account.id() == 0) auth.create(account, password);
        else {
            require(me().role() == Role.ADMIN);
            accounts.update(account, password);
        }
    }

    public List<Account> users() {
        require(me().role() == Role.ADMIN);
        return accounts.all();
    }

    public void deleteUser(int id) {
        require(me().role() == Role.ADMIN && id != me().id());
        accounts.delete(id);
    }

    public Board board() {
        me();
        return Search.apply(jobs.load(), member::sees);
    }

    public void publish(int clientId, Brief brief) {
        Account user = me();
        require(user.role() == Role.ADMIN || user.role() == Role.CLIENT && user.id() == clientId);
        Categories.validate(brief.category());
        jobs.create(clientId, brief);
    }

    // Перед изменением сверяем версию с базой.
    private Job current(Job selected) {
        me();
        Job job = jobs.find(selected.id());
        if (job.version() != selected.version())
            throw new MarketException("Заказ уже изменён. Обновите список.");
        require(member.sees(job));
        return job;
    }

    public void edit(Job selected, Brief brief) {
        Job job = current(selected);
        require(member.canEdit(job));
        Categories.validate(brief.category());
        jobs.update(job, brief);
    }

    public void delete(Job selected) {
        Job job = current(selected);
        require(member.canEdit(job));
        jobs.delete(job);
    }

    public void take(Job selected) {
        Job job = current(selected);
        require(me().role() == Role.WORKER && job.status() == Status.OPEN);
        jobs.take(job, me().id());
    }

    public void finish(Job selected) {
        Job job = current(selected);
        require(job.status() == Status.ACTIVE && me().role() != Role.WORKER);
        jobs.finish(job);
    }
}
