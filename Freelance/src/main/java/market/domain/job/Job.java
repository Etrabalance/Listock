package market.domain.job;

import market.domain.*;
import market.domain.brief.Brief;

public record Job(int id, Account client, Account worker, Brief brief, Status status, int version) {
    public String workerName() {
        return worker == null ? "Пока не назначен" : worker.name();
    }
}
