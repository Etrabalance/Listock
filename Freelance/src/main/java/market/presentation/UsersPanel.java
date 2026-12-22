package market.presentation;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import market.domain.*;
import static market.presentation.Style.*;

class UsersPanel extends JPanel {
    UsersPanel(Window window, List<Account> users) {
        super(new BorderLayout(0, 18));
        setOpaque(false);
        DefaultTableModel model = new DefaultTableModel(new String[]{"Имя", "Логин", "Роль"}, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        for (Account user : users) model.addRow(new Object[]{user.name(), user.login(), user.role()});
        JTable table = new JTable(model);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(42);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(MINT);
        table.setSelectionForeground(INK);
        table.setForeground(INK);
        table.setGridColor(PAPER);
        table.setShowVerticalLines(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setFont(font(14, true));
        add(scroll(table));

        JButton edit = soft("Изменить", () -> Forms.account(window, selected(table, users), window::users));
        JButton delete = button("Удалить", WHITE, RED, () -> {
            Account user = selected(table, users);
            if (Forms.confirm(window, "Удалить аккаунт @" + user.login() + "?"))
                window.change(() -> window.market.deleteUser(user.id()), window::users);
        });
        edit.setEnabled(false);
        delete.setEnabled(false);
        table.getSelectionModel().addListSelectionListener(e -> {
            boolean allowed = table.getSelectedRow() >= 0 && selected(table, users).role() != Role.ADMIN;
            edit.setEnabled(allowed);
            delete.setEnabled(allowed);
        });
        JPanel top = panel(new BorderLayout());
        top.add(label("Пользователи · " + users.size(), 23, INK, true), BorderLayout.WEST);
        top.add(row(edit, delete, primary("+ Добавить", () ->
                Forms.account(window, null, window::users))), BorderLayout.EAST);
        add(top, BorderLayout.NORTH);
    }

    private Account selected(JTable table, List<Account> users) {
        return users.get(table.convertRowIndexToModel(table.getSelectedRow()));
    }
}
