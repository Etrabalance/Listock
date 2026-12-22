package market.domain.board;

import java.util.List;
import market.domain.job.Job;

public record Board(List<Job> jobs) {
    public Board {
        jobs = List.copyOf(jobs);
    }
}
