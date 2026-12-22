package market.application.members;

import market.domain.*;
import market.domain.job.Job;

public abstract class Member {
    private final Account account;

    protected Member(Account account) { this.account = account; }

    public Account account() { return account; }
    public abstract boolean sees(Job job);
    public abstract boolean canEdit(Job job);

    public static Member from(Account account) {
        return switch (account.role()) {
            case ADMIN -> new Admin(account);
            case CLIENT -> new Client(account);
            case WORKER -> new Worker(account);
        };
    }
}
