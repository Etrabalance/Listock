package market.domain.search;

import java.util.function.Predicate;
import market.domain.job.Job;
import market.domain.board.Board;

public class Search {
    public static Board apply(Board board, Predicate<Job> filter) {
        return new Board(board.jobs().stream().filter(filter).toList());
    }
}
