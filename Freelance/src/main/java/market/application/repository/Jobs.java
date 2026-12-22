package market.application.repository;

import market.domain.job.Job;
import market.domain.board.Board;
import market.domain.brief.Brief;

public interface Jobs {
    Board load();
    Job find(int id);
    void create(int client, Brief brief);
    void update(Job job, Brief brief);
    void delete(Job job);
    void take(Job job, int worker);
    void finish(Job job);
}
