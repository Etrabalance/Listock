package market.presentation.background;

import javax.swing.SwingUtilities;
import java.util.function.Consumer;

// Добавление, изменение и удаление записей.
public record DatabaseTask(Runnable action, Runnable success,
                           Consumer<RuntimeException> failure) implements Runnable {
    @Override
    public void run() {
        try {
            action.run();
            SwingUtilities.invokeLater(success);
        } catch (RuntimeException error) {
            SwingUtilities.invokeLater(() -> failure.accept(error));
        }
    }
}
