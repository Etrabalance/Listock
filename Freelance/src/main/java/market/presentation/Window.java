package market.presentation;

import java.awt.*;
import javax.swing.*;
import java.util.function.*;
import market.application.members.Member;
import market.application.catalog.statistics.Statistics;
import market.application.service.Market;
import market.domain.*;
import market.presentation.background.DatabaseThread;
import market.presentation.background.DatabaseTask;
import static market.presentation.Style.*;

class Window extends JFrame {
    final Market market;
    Member member;
    private final JPanel body = new JPanel(new BorderLayout(22, 0));
    private Status section = Status.OPEN;
    private java.util.Map<Status, Integer> counts;

    Window(Market market) {
        super("Листок  /  Биржа фриланса");
        this.market = market;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setSize(1120, 740);
        setLocationRelativeTo(null);
        body.setBackground(PAPER);
        body.setBorder(pad(22, 22));
        setContentPane(body);
        login();
    }

    private void busy() {
        setEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
    }

    private void ready() {
        setEnabled(true);
        setCursor(Cursor.getDefaultCursor());
        toFront();
    }

    private void showError(RuntimeException error) {
        ready();
        JOptionPane.showMessageDialog(this, error.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    <T> void request(Supplier<T> query, Consumer<T> success) {
        busy();
        new DatabaseThread<>(query, result -> {
            ready();
            success.accept(result);
        }, this::showError).start();
    }

    void change(Runnable action, Runnable after) {
        busy();
        DatabaseTask task = new DatabaseTask(action, () -> {
            ready();
            after.run();
        }, this::showError);
        new Thread(task, "database-write").start();
    }

    private void login() {
        market.logout();
        member = null;
        section = Status.OPEN;
        body.removeAll();
        getRootPane().setDefaultButton(null);
        JPanel center = panel(new GridBagLayout());
        JPanel box = card(WHITE, new GridLayout(1, 2, 30, 0));
        JPanel intro = card(DARK, new BorderLayout());
        intro.add(label("Листок", 33, WHITE, true), BorderLayout.NORTH);
        JPanel phrase = column();
        phrase.add(label("Найдите проект", 24, MINT, true));
        phrase.add(label("или исполнителя", 24, MINT, true));
        phrase.add(Box.createVerticalStrut(14));
        phrase.add(label("Дизайн, код, тексты и видео", 15, WHITE, false));
        JPanel middle = panel(new GridBagLayout());
        middle.add(phrase);
        intro.add(middle);
        intro.add(label("Биржа фриланса", 14, MINT, false), BorderLayout.SOUTH);
        box.add(intro);

        JPanel form = column();
        form.setBorder(pad(28, 15));
        form.add(label("Вход", 26, INK, true));
        form.add(Box.createVerticalStrut(20));
        JTextField login = field(new JTextField(20));
        JPasswordField password = field(new JPasswordField(20));
        input(form, "Логин", login);
        input(form, "Пароль", password);
        JButton enter = primary("Войти", () -> {
            String name = login.getText();
            String secret = new String(password.getPassword());
            request(() -> market.login(name, secret), user -> {
                member = user;
                getRootPane().setDefaultButton(null);
                jobs();
            });
        });
        enter.setMaximumSize(new Dimension(400, 42));
        form.add(enter);
        form.add(Box.createVerticalStrut(10));
        JButton signup = soft("Создать аккаунт", () -> Forms.account(this, null, () ->
                JOptionPane.showMessageDialog(this, "Теперь можно войти.", "Регистрация", JOptionPane.PLAIN_MESSAGE)));
        signup.setMaximumSize(new Dimension(400, 42));
        form.add(signup);
        box.add(form);
        center.add(box);
        body.add(center);
        getRootPane().setDefaultButton(enter);
        body.revalidate();
        body.repaint();
    }

    private JButton tab(String title, boolean selected, Runnable action) {
        JButton button = button(title, selected ? DARK : WHITE, selected ? WHITE : INK, action);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        button.setAlignmentX(0);
        return button;
    }

    private void page(JPanel content) {
        body.removeAll();
        JPanel nav = card(WHITE, new BorderLayout());
        nav.setBorder(pad(22, 14));
        nav.setPreferredSize(new Dimension(202, 0));
        JPanel links = column();
        JLabel brand = label("Листок", 27, GREEN, true);
        brand.setBorder(pad(0, 14));
        links.add(brand);
        links.add(Box.createVerticalStrut(32));
        for (Status status : Status.values()) {
            String title = switch (status) {
                case OPEN -> "Открытые";
                case ACTIVE -> "В работе";
                case DONE -> "История";
            };
            JButton link = tab(title, section == status, () -> jobs(status));
            link.setLayout(new BorderLayout());
            link.add(label(counts.get(status).toString(), 13, section == status ? MINT : GREEN, true),
                    BorderLayout.EAST);
            links.add(link);
            links.add(Box.createVerticalStrut(6));
        }
        Account user = member.account();
        if (user.role() == Role.ADMIN) {
            links.add(tab("Пользователи", section == null, this::users));
        }
        nav.add(links, BorderLayout.NORTH);
        JPanel profile = column();
        profile.setBorder(pad(0, 12));
        profile.add(label("@" + user.login(), 16, INK, true));
        profile.add(label(user.role().toString(), 13, MUTED, false));
        profile.add(Box.createVerticalStrut(14));
        profile.add(soft("Выйти", this::login));
        nav.add(profile, BorderLayout.SOUTH);
        body.add(nav, BorderLayout.WEST);
        body.add(content);
        body.revalidate();
        body.repaint();
    }

    void jobs() { jobs(section); }

    void jobs(Status status) {
        request(market::board, board -> {
            section = status;
            counts = Statistics.count(board);
            page(new JobsPanel(this, board, status));
        });
    }

    void users() {
        request(market::users, users -> {
            section = null;
            page(new UsersPanel(this, users));
        });
    }
}
