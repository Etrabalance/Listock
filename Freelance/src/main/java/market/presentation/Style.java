package market.presentation;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.FontUIResource;
import java.awt.*;

class Style {
    static final Color INK = new Color(0x173A32);
    static final Color GREEN = new Color(0x087855);
    static final Color DARK = new Color(0x104936);
    static final Color MINT = new Color(0xDDF5E9);
    static final Color PAPER = new Color(0xF2F6F3);
    static final Color MUTED = new Color(0x536E65);
    static final Color RED = new Color(0xA63636);
    static final Color WHITE = Color.WHITE;

    static Font font(int size, boolean bold) {
        return new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size);
    }

    static void install() {
        for (Object key : UIManager.getDefaults().keySet().toArray())
            if (key.toString().endsWith(".font"))
                UIManager.put(key, new FontUIResource(font(14, false)));
        UIManager.put("OptionPane.okButtonText", "Сохранить");
        UIManager.put("OptionPane.cancelButtonText", "Отмена");
        UIManager.put("OptionPane.yesButtonText", "Да");
        UIManager.put("OptionPane.noButtonText", "Нет");
        UIManager.put("ComboBox.background", WHITE);
        UIManager.put("ComboBox.selectionBackground", GREEN);
        UIManager.put("ComboBox.selectionForeground", WHITE);
        UIManager.put("Button.select", MINT);
    }

    static EmptyBorder pad(int y, int x) { return new EmptyBorder(y, x, y, x); }

    static JPanel panel(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    static JPanel card(Color color, LayoutManager layout) {
        JPanel p = new JPanel(layout) {
            protected void paintComponent(Graphics g) {
                Graphics2D pen = (Graphics2D) g.create();
                pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                pen.setColor(color);
                pen.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                pen.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setBorder(pad(18, 22));
        return p;
    }

    static JPanel row(Component... items) {
        JPanel p = panel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        for (Component item : items) p.add(item);
        return p;
    }

    static JPanel column() {
        JPanel p = panel(null);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    static JLabel label(String text, int size, Color color, boolean bold) {
        JLabel label = new JLabel();
        label.putClientProperty("html.disable", true);
        label.setText(text);
        label.setFont(font(size, bold));
        label.setForeground(color);
        return label;
    }

    static JButton button(String text, Color bg, Color fg, Runnable click) {
        JButton b = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D pen = (Graphics2D) g.create();
                pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                pen.setColor(getModel().isRollover() ? bg.darker() : bg);
                pen.fillRoundRect(0, 0, getWidth(), getHeight(), 13, 13);
                pen.dispose();
                super.paintComponent(g);
            }
        };
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorder(pad(9, 15));
        b.setForeground(fg);
        b.setFont(font(14, true));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> click.run());
        return b;
    }

    static JButton primary(String text, Runnable click) { return button(text, GREEN, WHITE, click); }
    static JButton soft(String text, Runnable click) { return button(text, MINT, DARK, click); }

    static <T extends JComponent> T field(T control) {
        control.setBorder(new CompoundBorder(new LineBorder(new Color(0xC5D8D0)), pad(8, 10)));
        control.setFont(font(15, false));
        control.setForeground(INK);
        control.setBackground(WHITE);
        return control;
    }

    static void input(JPanel form, String title, JComponent control) {
        form.add(label(title, 13, MUTED, true));
        form.add(Box.createVerticalStrut(5));
        control.setAlignmentX(0);
        form.add(control);
        form.add(Box.createVerticalStrut(14));
    }

    static JScrollPane scroll(Component content) {
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(PAPER);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        return scroll;
    }
}
