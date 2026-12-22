package market.application.catalog.orders;

import java.util.*;
import market.domain.job.Job;
import market.domain.board.Board;

public class JobList {
    public static List<Job> sorted(Board board, boolean byBudget) {
        List<Job> result = new ArrayList<>(board.jobs());
        if (byBudget) result.sort(Comparator.comparingInt((Job j) -> j.brief().budget()).reversed());
        return result;
    }
}
