package market.presentation;

import javax.swing.*;
import market.application.service.Market;
import market.infrastructure.repository.*;

public class Start {
    public static void launch() {
        SwingUtilities.invokeLater(() -> {
            Style.install();
            JdbcAccounts users = new JdbcAccounts();
            Market market = new Market(users, users, new JdbcJobs());
            new Window(market).setVisible(true);
        });
    }
}
