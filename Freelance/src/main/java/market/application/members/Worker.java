package market.application.members;

import market.domain.*;
import market.domain.job.Job;

final class Worker extends Member {
    Worker(Account account) { super(account); }

    public boolean sees(Job job) {
        return job.status() == Status.OPEN || job.worker().id() == account().id();
    }

    public boolean canEdit(Job job) { return false; }
}
