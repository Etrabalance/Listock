package market.application.members;

import market.domain.*;
import market.domain.job.Job;

final class Client extends Member {
    Client(Account account) { super(account); }

    public boolean sees(Job job) { return job.client().id() == account().id(); }
    public boolean canEdit(Job job) { return sees(job) && job.status() == Status.OPEN; }
}
