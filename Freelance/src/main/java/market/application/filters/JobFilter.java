package market.application.filters;

import java.util.function.Predicate;
import market.domain.job.Job;

// Условия можно объединять через and и or.
public interface JobFilter extends Predicate<Job> {
    static JobFilter byText(String text) {
        String query = text.strip().toLowerCase();
        return job -> (job.brief().title() + " " + job.brief().description() + " " +
                job.client().name()).toLowerCase().contains(query);
    }

    static JobFilter byCategory(String category) {
        return job -> category == null || category.equalsIgnoreCase(job.brief().category());
    }
}
