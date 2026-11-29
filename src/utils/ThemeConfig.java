package utils;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Hệ thống màu sắc, font chữ và cấu hình FlatLaf dùng chung cho toàn bộ giao diện.
 */
public final class ThemeConfig {
    // Bảng màu chuẩn
    public static final Color PRIMARY = new Color(0x1E3A8A);       // Deep Indigo / Slate Blue
    public static final Color PRIMARY_HOVER = new Color(0x2563EB); // Gradient / Hover
    public static final Color PRIMARY_DARK = new Color(0x172554);  // Sidebar bottom gradient
    public static final Color SIDEBAR_DEEP = new Color(0x0F172A);  // Login gradient bottom

    public static final Color ACCENT_AMBER = new Color(0xD97706);  // Điểm nhấn / Đặt trước / Cảnh báo nhẹ
    public static final Color ACCENT_EMERALD = new Color(0x059669);// Thành công / Thêm mới / Lưu / Xuất CSV
    public static final Color ACCENT_CYAN = new Color(0x38BDF8);   // Vạch sáng active sidebar
    public static final Color INFO = new Color(0x0284C7);          // Tác vụ phụ / In / Xem chi tiết
    public static final Color PURPLE = new Color(0x7C3AED);        // Gia hạn / Dự kiến
    public static final Color NEUTRAL = new Color(0x475569);       // Nút trung tính / Làm mới
    public static final Color DANGER = new Color(0xDC2626);        // Đăng xuất / Thanh lý / Hủy / Phục hồi

    public static final Color BG_MAIN = new Color(0xF8FAFC);       // Nền chính
    public static final Color SURFACE = Color.WHITE;               // Nền card / bảng / form
    public static final Color TABLE_HEADER_BG = new Color(0xF1F5F9);
    public static final Color TABLE_ZEBRA_BG = new Color(0xF8FAFC);
    public static final Color TABLE_SELECT_BG = new Color(0xDBEAFE);
    public static final Color BORDER = new Color(0xE2E8F0);        // Viền card / input / đường kẻ bảng

    public static final Color TEXT_PRIMARY = new Color(0x0F172A);
    public static final Color TEXT_SECONDARY = new Color(0x64748B);

    // Badge colors
    public static final Color BADGE_GREEN_BG = new Color(0xD1FAE5);
    public static final Color BADGE_GREEN_FG = new Color(0x065F46);
    public static final Color BADGE_AMBER_BG = new Color(0xFEF3C7);
    public static final Color BADGE_AMBER_FG = new Color(0x92400E);
    public static final Color BADGE_BLUE_BG = new Color(0xDBEAFE);
    public static final Color BADGE_BLUE_FG = new Color(0x1E3A8A);
    public static final Color BADGE_RED_BG = new Color(0xFEE2E2);
    public static final Color BADGE_RED_FG = new Color(0x991B1B);
    public static final Color BADGE_GRAY_BG = new Color(0xF1F5F9);
    public static final Color BADGE_GRAY_FG = new Color(0x475569);

    // Typography
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_CARD_TITLE = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);

    private static boolean themeInitialized = false;

    private ThemeConfig() {
    }

    public static void applyGlobalTheme() {
        if (themeInitialized) {
            return;
        }
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
            UIManager.put("defaultFont", FONT_BODY);
            UIManager.put("Component.arc", 10);
            UIManager.put("Button.arc", 10);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("Component.focusWidth", 1);
            UIManager.put("Component.innerFocusWidth", 0);
            UIManager.put("Component.focusColor", PRIMARY);
            UIManager.put("Component.borderColor", BORDER);
            UIManager.put("TextField.background", SURFACE);
            UIManager.put("PasswordField.background", SURFACE);
            UIManager.put("ComboBox.background", SURFACE);
            UIManager.put("TabbedPane.selectedBackground", SURFACE);
            UIManager.put("TabbedPane.underlineColor", PRIMARY);
            UIManager.put("TabbedPane.hoverColor", TABLE_HEADER_BG);
            UIManager.put("TabbedPane.tabHeight", 38);
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.trackArc", 999);
            themeInitialized = true;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static JLabel createPageTitle(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_TITLE);
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    public static JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_BODY_BOLD);
        lbl.setForeground(TEXT_SECONDARY);
        return lbl;
    }

    public static void stylePanelRoot(JPanel panel) {
        panel.setBackground(BG_MAIN);
        panel.setBorder(new EmptyBorder(16, 18, 16, 18));
        SwingUtilities.invokeLater(() -> applyInputMotion(panel));
    }

    public static void applyInputMotion(Container root) {
        if (root == null) {
            return;
        }
        for (Component c : root.getComponents()) {
            if (c instanceof JTextField && !(c.getParent() instanceof JSpinner.DefaultEditor)) {
                installAnimatedInputBorder((JTextField) c);
            }
            if (c instanceof Container) {
                applyInputMotion((Container) c);
            }
        }
    }

    private static void installAnimatedInputBorder(JTextField field) {
        if (Boolean.TRUE.equals(field.getClientProperty("theme.inputMotion"))) {
            return;
        }
        field.putClientProperty("theme.inputMotion", Boolean.TRUE);
        AnimatedInputBorder border = new AnimatedInputBorder(field);
        field.setBorder(border);
        if (!field.isEditable()) {
            field.setBackground(TABLE_HEADER_BG);
        }

        field.addPropertyChangeListener("editable", evt -> {
            boolean ed = Boolean.TRUE.equals(evt.getNewValue());
            field.setBackground(ed ? SURFACE : TABLE_HEADER_BG);
            field.repaint();
        });

        final boolean[] hovering = {false};
        final boolean[] focused = {field.isFocusOwner()};
        final float[] progress = {focused[0] ? 1f : 0f};

        Timer timer = new Timer(16, null);
        timer.addActionListener(e -> {
            if (!field.isDisplayable()) {
                timer.stop();
                return;
            }
            float target = focused[0] ? 1f : (hovering[0] ? 0.55f : 0f);
            progress[0] += (target - progress[0]) * 0.24f;
            if (Math.abs(target - progress[0]) < 0.02f) {
                progress[0] = target;
                timer.stop();
            }
            border.setGlowProgress(progress[0]);
            field.repaint();
        });

        field.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovering[0] = true;
                if (!timer.isRunning()) timer.start();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovering[0] = false;
                if (!timer.isRunning()) timer.start();
            }
        });

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                focused[0] = true;
                if (!timer.isRunning()) timer.start();
            }

            @Override
            public void focusLost(FocusEvent e) {
                focused[0] = false;
                if (!timer.isRunning()) timer.start();
            }
        });
    }

    private static class AnimatedInputBorder extends AbstractBorder {
        private final JTextField field;
        private float glowProgress = 0f;

        AnimatedInputBorder(JTextField field) {
            this.field = field;
        }

        void setGlowProgress(float glowProgress) {
            this.glowProgress = Math.max(0f, Math.min(1f, glowProgress));
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(6, 10, 6, 10);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(6, 10, 6, 10);
            return insets;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            boolean editable = field.isEditable() && field.isEnabled();
            Color targetColor = editable ? PRIMARY : NEUTRAL;

            if (glowProgress > 0.05f && editable) {
                g2.setColor(new Color(
                        PRIMARY_HOVER.getRed(),
                        PRIMARY_HOVER.getGreen(),
                        PRIMARY_HOVER.getBlue(),
                        Math.round(52 * glowProgress)
                ));
                g2.setStroke(new BasicStroke(2.6f));
                g2.draw(new RoundRectangle2D.Float(x + 1f, y + 1f, width - 2f, height - 2f, 10f, 10f));
            }

            Color lineColor = blend(BORDER, targetColor, glowProgress);
            g2.setColor(lineColor);
            g2.setStroke(new BasicStroke(1f + glowProgress * 0.6f));
            g2.draw(new RoundRectangle2D.Float(x + 1f, y + 1f, width - 2.2f, height - 2.2f, 9f, 9f));
            g2.dispose();
        }
    }

    public static Color blend(Color c1, Color c2, float ratio) {
        float r = Math.max(0f, Math.min(1f, ratio));
        int red = Math.round(c1.getRed() + (c2.getRed() - c1.getRed()) * r);
        int green = Math.round(c1.getGreen() + (c2.getGreen() - c1.getGreen()) * r);
        int blue = Math.round(c1.getBlue() + (c2.getBlue() - c1.getBlue()) * r);
        return new Color(red, green, blue);
    }
}
