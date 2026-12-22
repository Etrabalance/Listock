package market.presentation.background;

import javax.swing.SwingUtilities;
import java.util.function.Consumer;
import java.util.function.Supplier;

// Чтение данных для окна.
public class DatabaseThread<T> extends Thread {
    private final Supplier<T> query;
    private final Consumer<T> success;
    private final Consumer<RuntimeException> failure;

    public DatabaseThread(Supplier<T> query, Consumer<T> success, Consumer<RuntimeException> failure) {
        super("database-read");
        this.query = query;
        this.success = success;
        this.failure = failure;
    }

    @Override
    public void run() {
        try {
            T result = query.get();
            SwingUtilities.invokeLater(() -> success.accept(result));
        } catch (RuntimeException error) {
            SwingUtilities.invokeLater(() -> failure.accept(error));
        }
    }
}
