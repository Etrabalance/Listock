package market.presentation;

import javax.swing.*;
import java.util.List;
import market.application.catalog.categories.Categories;
import market.domain.*;
import market.domain.job.Job;
import market.domain.brief.Brief;
import static market.presentation.Style.*;

class Forms {
    static boolean confirm(Window window, String message) {
        return JOptionPane.showConfirmDialog(window, message, "Подтверждение",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private static boolean save(Window window, JPanel form, String title) {
        return JOptionPane.showConfirmDialog(window, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    static void account(Window window, Account old, Runnable after) {
        JTextField name = field(new JTextField(24));
        JTextField login = field(new JTextField(24));
        JPasswordField password = field(new JPasswordField(24));
        JComboBox<Role> role = new JComboBox<>(new Role[]{Role.CLIENT, Role.WORKER});
        if (old != null) {
            name.setText(old.name());
            login.setText(old.login());
            role.setSelectedItem(old.role());
            role.setEnabled(false);
        }
        JPanel form = column();
        input(form, "Имя", name);
        input(form, "Логин", login);
        input(form, old == null ? "Пароль (от 6 символов)" : "Новый пароль (можно пропустить)", password);
        input(form, "Роль", role);
        if (!save(window, form, old == null ? "Новый аккаунт" : "Изменение аккаунта")) return;
        Account account = new Account(old == null ? 0 : old.id(), login.getText().strip(),
                name.getText().strip(), (Role) role.getSelectedItem());
        String secret = new String(password.getPassword());
        window.change(() -> window.market.saveAccount(account, secret), after);
    }

    static void job(Window window, Job old) {
        if (old == null && window.member.account().role() == Role.ADMIN) {
            window.request(window.market::users, users -> jobForm(window, null,
                    users.stream().filter(u -> u.role() == Role.CLIENT).toList()));
        } else jobForm(window, old, List.of(old == null ? window.member.account() : old.client()));
    }

    private static void jobForm(Window window, Job old, List<Account> clients) {
        if (clients.isEmpty()) {
            JOptionPane.showMessageDialog(window, "Сначала добавьте клиента.");
            return;
        }
        JPanel form = column();
        JComboBox<Account> client = new JComboBox<>(clients.toArray(Account[]::new));
        JTextField title = field(new JTextField(29));
        JComboBox<String> category = new JComboBox<>(Categories.ALL.toArray(String[]::new));
        category.setEditable(false);
        category.setMaximumRowCount(10);
        category.setSelectedIndex(-1);
        JTextArea description = field(new JTextArea(5, 29));
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        JTextField budget = field(new JTextField());
        if (old != null) {
            Brief b = old.brief();
            title.setText(b.title());
            category.setSelectedItem(b.category());
            description.setText(b.description());
            budget.setText(String.valueOf(b.budget()));
        }
        if (clients.size() > 1) input(form, "Клиент", client);
        input(form, "Название", title);
        input(form, "Категория", category);
        input(form, "Описание", new JScrollPane(description));
        input(form, "Бюджет, ₸", budget);
        while (save(window, form, old == null ? "Новый заказ" : "Изменение заказа")) {
            try {
                String choice = (String) category.getSelectedItem();
                if (choice == null) throw new MarketException("Выберите категорию из списка.");
                Brief b = new Brief(title.getText(), choice, description.getText(),
                        Integer.parseInt(budget.getText().strip()));
                int id = ((Account) client.getSelectedItem()).id();
                if (old == null) window.change(() -> window.market.publish(id, b), window::jobs);
                else window.change(() -> window.market.edit(old, b), window::jobs);
                return;
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(window, "Введите бюджет целым числом.");
            } catch (MarketException e) {
                JOptionPane.showMessageDialog(window, e.getMessage());
            }
        }
    }
}
