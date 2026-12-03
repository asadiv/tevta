package ui;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

// provides reusable modern styling, high-contrast color schemes, and component decorators for Swing
public class UIUtils {
    // modern dashboard color palette with high contrast for maximum readability
    public static final Color COLOR_SIDEBAR = new Color(15, 23, 42);       // slate-900 dark navy
    public static final Color COLOR_SIDEBAR_HOVER = new Color(30, 41, 59); // slate-800
    public static final Color COLOR_SIDEBAR_ACTIVE = new Color(51, 65, 85);// slate-700
    public static final Color COLOR_BG = new Color(241, 245, 249);         // slate-100 clean light grey
    public static final Color COLOR_CARD_BG = Color.WHITE;
    public static final Color COLOR_PRIMARY = new Color(29, 78, 216);      // blue-700
    public static final Color COLOR_PRIMARY_HOVER = new Color(30, 64, 175);// blue-800
    public static final Color COLOR_SUCCESS = new Color(21, 128, 61);      // green-700
    public static final Color COLOR_DANGER = new Color(185, 28, 28);       // red-700
    public static final Color COLOR_WARNING = new Color(180, 83, 9);       // amber-700

    // deep dark charcoal colors for clear text visibility on white/light backgrounds
    public static final Color COLOR_TEXT_MAIN = new Color(15, 23, 42);     // deep slate-900 (black)
    public static final Color COLOR_TEXT_MUTED = new Color(51, 65, 85);    // slate-700 (dark grey)
    public static final Color COLOR_BORDER = new Color(203, 213, 225);     // slate-300

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_METRIC = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.BOLD, 11);

    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(COLOR_PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorder(new CompoundBorder(
                new LineBorder(COLOR_PRIMARY.darker(), 1, true),
                new EmptyBorder(8, 16, 8, 16)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(COLOR_PRIMARY_HOVER);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(COLOR_PRIMARY);
            }
        });
        return btn;
    }

    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setForeground(COLOR_TEXT_MAIN);
        btn.setBackground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(new CompoundBorder(
                new LineBorder(COLOR_BORDER, 1, true),
                new EmptyBorder(8, 14, 8, 14)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton createDangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(COLOR_DANGER);
        btn.setFocusPainted(false);
        btn.setBorder(new CompoundBorder(
                new LineBorder(COLOR_DANGER.darker(), 1, true),
                new EmptyBorder(8, 14, 8, 14)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton createSuccessButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(COLOR_SUCCESS);
        btn.setFocusPainted(false);
        btn.setBorder(new CompoundBorder(
                new LineBorder(COLOR_SUCCESS.darker(), 1, true),
                new EmptyBorder(8, 14, 8, 14)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(COLOR_CARD_BG);
        card.setForeground(COLOR_TEXT_MAIN);
        card.setBorder(new CompoundBorder(
                new LineBorder(COLOR_BORDER, 1, true),
                new EmptyBorder(16, 18, 16, 18)
        ));
        return card;
    }

    public static JPanel createMetricCard(String title, String value, Color accentColor, String footerText) {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(5, 5));
        card.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, accentColor),
                new EmptyBorder(12, 14, 12, 14)
        ));

        JLabel lblTitle = new JLabel(title.toUpperCase());
        lblTitle.setFont(FONT_SMALL);
        lblTitle.setForeground(COLOR_TEXT_MUTED);

        JLabel lblValue = new JLabel(value);
        lblValue.setFont(FONT_METRIC);
        lblValue.setForeground(COLOR_TEXT_MAIN);

        JLabel lblFooter = new JLabel(footerText);
        lblFooter.setFont(FONT_REGULAR);
        lblFooter.setForeground(COLOR_TEXT_MUTED);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);
        card.add(lblFooter, BorderLayout.SOUTH);

        return card;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(34);
        table.setFont(FONT_REGULAR);
        table.setForeground(COLOR_TEXT_MAIN);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(new Color(219, 234, 254)); // blue-100
        table.setSelectionForeground(COLOR_TEXT_MAIN);
        table.setShowGrid(true);
        table.setGridColor(new Color(226, 232, 240));

        // custom renderer forcing black text on every cell
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFoc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, isSel, hasFoc, row, col);
                c.setForeground(COLOR_TEXT_MAIN);
                if (!isSel) {
                    c.setBackground(Color.WHITE);
                }
                return c;
            }
        };

        table.setDefaultRenderer(Object.class, cellRenderer);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(new Color(241, 245, 249));
        header.setForeground(COLOR_TEXT_MAIN);
        header.setPreferredSize(new Dimension(header.getWidth(), 38));

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setHorizontalAlignment(JLabel.LEFT);
        headerRenderer.setForeground(COLOR_TEXT_MAIN);
        headerRenderer.setBackground(new Color(241, 245, 249));
        headerRenderer.setFont(FONT_BOLD);
        header.setDefaultRenderer(headerRenderer);
    }

    public static <T> void styleComboBox(JComboBox<T> combo) {
        combo.setFont(FONT_REGULAR);
        combo.setForeground(COLOR_TEXT_MAIN);
        combo.setBackground(Color.WHITE);
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                c.setForeground(COLOR_TEXT_MAIN);
                if (isSelected) {
                    c.setBackground(new Color(219, 234, 254));
                } else {
                    c.setBackground(Color.WHITE);
                }
                return c;
            }
        });
    }

    public static JLabel createBadge(String text, Color bg, Color fg) {
        JLabel badge = new JLabel(" " + text + " ");
        badge.setOpaque(true);
        badge.setBackground(bg);
        badge.setForeground(fg);
        badge.setFont(FONT_BOLD);
        badge.setBorder(new CompoundBorder(
                new LineBorder(bg.darker(), 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));
        return badge;
    }

    public static void styleInputField(JComponent comp) {
        comp.setFont(FONT_REGULAR);
        comp.setForeground(COLOR_TEXT_MAIN);
        comp.setBackground(Color.WHITE);
        comp.setBorder(new CompoundBorder(
                new LineBorder(COLOR_BORDER, 1, true),
                new EmptyBorder(6, 8, 6, 8)
        ));
    }
}
