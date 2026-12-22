package market.presentation;

import java.awt.*;
import javax.swing.*;
import market.application.catalog.categories.Categories;
import market.application.catalog.orders.JobList;
import market.application.filters.JobFilter;
import market.domain.*;
import market.domain.job.Job;
import market.domain.board.Board;
import market.domain.search.Search;
import static market.presentation.Style.*;

class JobsPanel extends JPanel {
    private final Window window;
    private final Board board;
    private final JTextField query = field(new JTextField(13));
    private final JComboBox<String> category = new JComboBox<>();
    private final JComboBox<String> order = new JComboBox<>(new String[]{"Сначала новые", "Сначала дорогие"});
    private final JPanel list = column();
    private final JScrollPane feed = scroll(list);

    JobsPanel(Window window, Board all, Status section) {
        super(new BorderLayout(0, 16));
        this.window = window;
        this.board = Search.apply(all, job -> job.status() == section);
        setOpaque(false);
        JPanel header = panel(new BorderLayout(0, 14));
        JPanel banner = card(DARK, new BorderLayout());
        Role role = window.member.account().role();
        String title = switch (section) {
            case OPEN -> "Открытые заказы";
            case ACTIVE -> "Заказы в работе";
            case DONE -> "История завершённых заказов";
        };
        banner.add(label(title, 23, WHITE, true));
        JPanel actions = row(button("Обновить", WHITE, INK, window::jobs));
        if (section == Status.OPEN && role != Role.WORKER)
            actions.add(soft("+ Заказ", () -> Forms.job(window, null)));
        banner.add(actions, BorderLayout.EAST);
        header.add(banner, BorderLayout.NORTH);

        category.addItem("Все категории");
        Categories.ALL.forEach(category::addItem);
        category.setPreferredSize(new Dimension(156, 36));
        order.setPreferredSize(new Dimension(165, 36));
        category.addActionListener(e -> showJobs());
        order.addActionListener(e -> showJobs());
        query.addActionListener(e -> showJobs());
        query.setToolTipText("Название, описание или имя клиента");
        JPanel tools = panel(new BorderLayout(6, 0));
        tools.add(query);
        tools.add(row(soft("Найти", this::showJobs), category, order), BorderLayout.EAST);
        header.add(tools);
        add(header, BorderLayout.NORTH);
        feed.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(feed);
        showJobs();
    }

    private void showJobs() {
        list.removeAll();
        String group = category.getSelectedIndex() == 0 ? null : (String) category.getSelectedItem();
        var filter = JobFilter.byText(query.getText()).and(JobFilter.byCategory(group));
        Board result = Search.apply(board, filter);
        for (Job job : JobList.sorted(result, order.getSelectedIndex() == 1)) {
            list.add(jobCard(job));
            list.add(Box.createVerticalStrut(12));
        }
        if (result.jobs().isEmpty()) {
            String message = board.jobs().isEmpty() ? "В этом разделе пока нет заказов" : "По вашему запросу ничего не найдено";
            JPanel empty = card(WHITE, new GridBagLayout());
            empty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 145));
            empty.add(label(message, 16, MUTED, false));
            list.add(empty);
        }
        list.revalidate();
        list.repaint();
        SwingUtilities.invokeLater(() -> feed.getVerticalScrollBar().setValue(0));
    }

    private JPanel jobCard(Job job) {
        var b = job.brief();
        JPanel card = card(WHITE, new BorderLayout(12, 8));
        card.setMinimumSize(new Dimension(0, 172));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 172));
        card.setPreferredSize(new Dimension(600, 172));
        JPanel heading = panel(new BorderLayout(14, 0));
        JLabel title = label(b.title(), 19, INK, true);
        title.setToolTipText(b.title());
        heading.add(title);
        heading.add(label(String.format("%,d ₸", b.budget()), 19, GREEN, true), BorderLayout.EAST);
        card.add(heading, BorderLayout.NORTH);
        JPanel info = panel(new GridLayout(2, 1, 0, 3));
        String people = "Клиент — " + job.client().name();
        if (job.worker() != null) people += "     Исполнитель — " + job.workerName();
        info.add(label(b.description().replace('\n', ' '), 14, MUTED, false));
        info.add(label(people, 13, INK, false));
        card.add(info);
        JPanel bottom = panel(new BorderLayout(10, 0));
        JLabel group = label(b.category(), 13, GREEN, true);
        group.setToolTipText(b.category());
        bottom.add(group);
        JPanel actions = row(soft("Подробнее", () -> details(job)));
        if (window.member.canEdit(job)) {
            actions.add(button("Изменить", PAPER, INK, () -> Forms.job(window, job)));
            actions.add(button("Удалить", PAPER, RED, () -> {
                if (Forms.confirm(window, "Удалить заказ № " + job.id() + "?"))
                    window.change(() -> window.market.delete(job), window::jobs);
            }));
        }
        if (window.member.account().role() == Role.WORKER) {
            if (job.status() == Status.OPEN) actions.add(primary("Взять заказ", () ->
                    window.change(() -> window.market.take(job), () -> window.jobs(Status.ACTIVE))));
        } else if (job.status() == Status.ACTIVE) {
            actions.add(primary("Завершить", () -> {
                if (Forms.confirm(window, "Подтвердить выполнение заказа?"))
                    window.change(() -> window.market.finish(job), () -> window.jobs(Status.DONE));
            }));
        }
        bottom.add(actions, BorderLayout.EAST);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private void details(Job job) {
        var b = job.brief();
        JTextArea info = field(new JTextArea(13, 38));
        info.setEditable(false);
        info.setLineWrap(true);
        info.setWrapStyleWord(true);
        info.setText(b.title() + "\n" + b.category() + "  ·  " + b.budget() + " ₸  ·  " + job.status()
                + "\n\n" + b.description() + "\n\nКлиент — " + job.client()
                + "\nИсполнитель — " + (job.worker() == null ? job.workerName() : job.worker()));
        info.setCaretPosition(0);
        JOptionPane.showOptionDialog(window, new JScrollPane(info), "Заказ № " + job.id(),
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, new String[]{"Закрыть"}, null);
    }
}
