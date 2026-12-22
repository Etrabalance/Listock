package market.application.catalog.statistics;

import java.util.*;
import market.domain.Status;
import market.domain.board.Board;

public class Statistics {
    public static Map<Status, Integer> count(Board board) {
        Map<Status, Integer> totals = new EnumMap<>(Status.class);
        for (Status status : Status.values()) totals.put(status, 0);
        for (var job : board.jobs()) totals.merge(job.status(), 1, Integer::sum);
        return totals;
    }
}
