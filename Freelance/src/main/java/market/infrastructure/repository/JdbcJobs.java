package market.infrastructure.repository;

import java.sql.*;
import market.application.repository.Jobs;
import market.domain.*;
import market.domain.job.Job;
import market.domain.board.Board;
import market.domain.brief.Brief;

public class JdbcJobs implements Jobs {
    private static final String SELECT = """
            SELECT j.*, c.login client_login, c.name client_name, w.login worker_login, w.name worker_name
            FROM jobs j JOIN users c ON j.client_id=c.id
            LEFT JOIN users w ON j.worker_id=w.id
            """;

    private Job read(ResultSet row) throws SQLException {
        Account client = new Account(row.getInt("client_id"), row.getString("client_login"),
                row.getString("client_name"), Role.CLIENT);
        Account worker = row.getObject("worker_id") == null ? null :
                new Account(row.getInt("worker_id"), row.getString("worker_login"),
                        row.getString("worker_name"), Role.WORKER);
        Brief brief = new Brief(row.getString("title"), row.getString("category"),
                row.getString("description"), row.getInt("budget"));
        return new Job(row.getInt("id"), client, worker, brief,
                Status.valueOf(row.getString("status")), row.getInt("version"));
    }

    public Board load() {
        return new Board(Sql.query(SELECT + " ORDER BY j.id DESC", this::read));
    }

    public Job find(int id) {
        return Sql.query(SELECT + " WHERE j.id=?", this::read, id).stream().findFirst()
                .orElseThrow(() -> new MarketException("Заказ удалён."));
    }

    public void create(int client, Brief b) {
        Sql.execute("INSERT INTO jobs(client_id,title,category,description,budget) VALUES (?,?,?,?,?)",
                client, b.title(), b.category(), b.description(), b.budget());
    }

    public void update(Job job, Brief b) {
        Sql.execute("""
                UPDATE jobs SET title=?, category=?, description=?, budget=?, version=version+1
                WHERE id=? AND version=?
                """, b.title(), b.category(), b.description(), b.budget(), job.id(), job.version());
    }

    public void delete(Job job) {
        Sql.execute("DELETE FROM jobs WHERE id=? AND version=?", job.id(), job.version());
    }

    public void take(Job job, int worker) {
        Sql.execute("""
                UPDATE jobs SET worker_id=?, status='ACTIVE', version=version+1
                WHERE id=? AND version=? AND status='OPEN'
                """, worker, job.id(), job.version());
    }

    public void finish(Job job) {
        Sql.execute("""
                UPDATE jobs SET status='DONE', version=version+1
                WHERE id=? AND version=? AND status='ACTIVE'
                """, job.id(), job.version());
    }
}
