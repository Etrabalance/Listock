package market.application.members;

import market.domain.Account;
import market.domain.job.Job;

final class Admin extends Member {
    Admin(Account account) { super(account); }

    public boolean sees(Job job) { return true; }
    public boolean canEdit(Job job) { return true; }
}
