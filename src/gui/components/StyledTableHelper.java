package gui.components;

import utils.ThemeConfig;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Locale;

/**
 * Tiện ích chuẩn hóa bảng JTable:
 * - Header #F1F5F9, dòng thoáng 35px, zebra striping
 * - Hiệu ứng hover hàng mượt (fade) và phản hồi click chọn hàng (pulse + vạch nhấn bên trái)
 * - Renderer Badge/Pill bo tròn cho các cột Trạng thái / Vai trò / Biến động
 */
public final class StyledTableHelper {
    private static final String PROP_HOVER_ROW = "styled.hoverRow";
    private static final String PROP_HOVER_ALPHA = "styled.hoverAlpha";
    private static final String PROP_CLICK_ROW = "styled.clickRow";
    private static final String PROP_CLICK_ALPHA = "styled.clickAlpha";
    private static final String PROP_MOTION_INSTALLED = "styled.motionInstalled";

    private static final Color HOVER_ROW_BG = new Color(0xEFF6FF);
    private static final Color CLICK_PULSE_BG = new Color(0xBFDBFE);

    private StyledTableHelper() {
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(35);
        table.setFont(ThemeConfig.FONT_BODY);
        table.setForeground(ThemeConfig.TEXT_PRIMARY);
        table.setBackground(ThemeConfig.SURFACE);
        table.setSelectionBackground(ThemeConfig.TABLE_SELECT_BG);
        table.setSelectionForeground(ThemeConfig.PRIMARY);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(ThemeConfig.BORDER);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setReorderingAllowed(false);
            header.setPreferredSize(new Dimension(0, 38));
            header.setDefaultRenderer(new ModernHeaderRenderer());
        }

        table.setDefaultRenderer(Object.class, new ZebraCellRenderer());
        installRowMotion(table);
    }

    private static void installRowMotion(JTable table) {
        if (Boolean.TRUE.equals(table.getClientProperty(PROP_MOTION_INSTALLED))) {
            return;
        }
        table.putClientProperty(PROP_MOTION_INSTALLED, Boolean.TRUE);
        table.putClientProperty(PROP_HOVER_ROW, -1);
        table.putClientProperty(PROP_HOVER_ALPHA, 0f);
        table.putClientProperty(PROP_CLICK_ROW, -1);
        table.putClientProperty(PROP_CLICK_ALPHA, 0f);

        final int[] targetHoverRow = {-1};
        final float[] hoverAlpha = {0f};
        final float[] clickAlpha = {0f};

        Timer motionTimer = new Timer(16, null);
        motionTimer.addActionListener(e -> {
            if (!table.isDisplayable()) {
                motionTimer.stop();
                return;
            }
            float targetH = targetHoverRow[0] >= 0 ? 1f : 0f;
            hoverAlpha[0] += (targetH - hoverAlpha[0]) * 0.25f;
            if (Math.abs(targetH - hoverAlpha[0]) < 0.02f) {
                hoverAlpha[0] = targetH;
                if (targetHoverRow[0] < 0) {
                    table.putClientProperty(PROP_HOVER_ROW, -1);
                }
            }
            table.putClientProperty(PROP_HOVER_ALPHA, hoverAlpha[0]);

            if (clickAlpha[0] > 0f) {
                clickAlpha[0] = Math.max(0f, clickAlpha[0] - 0.085f);
                table.putClientProperty(PROP_CLICK_ALPHA, clickAlpha[0]);
                if (clickAlpha[0] <= 0.01f) {
                    clickAlpha[0] = 0f;
                    table.putClientProperty(PROP_CLICK_ROW, -1);
                    table.putClientProperty(PROP_CLICK_ALPHA, 0f);
                }
            }

            if (Math.abs(targetH - hoverAlpha[0]) < 0.01f && clickAlpha[0] <= 0f) {
                motionTimer.stop();
            }
            table.repaint();
        });

        MouseAdapter adapter = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int r = table.rowAtPoint(e.getPoint());
                if (r != targetHoverRow[0]) {
                    targetHoverRow[0] = r;
                    if (r >= 0) {
                        table.putClientProperty(PROP_HOVER_ROW, r);
                        if (hoverAlpha[0] < 0.2f) {
                            hoverAlpha[0] = 0.2f;
                        }
                    }
                    if (!motionTimer.isRunning()) {
                        motionTimer.start();
                    }
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (targetHoverRow[0] != -1) {
                    targetHoverRow[0] = -1;
                    if (!motionTimer.isRunning()) {
                        motionTimer.start();
                    }
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                int r = table.rowAtPoint(e.getPoint());
                if (r >= 0) {
                    table.putClientProperty(PROP_CLICK_ROW, r);
                    clickAlpha[0] = 1f;
                    table.putClientProperty(PROP_CLICK_ALPHA, 1f);
                    if (!motionTimer.isRunning()) {
                        motionTimer.start();
                    }
                }
            }
        };

        table.addMouseListener(adapter);
        table.addMouseMotionListener(adapter);
    }

    private static Color computeRowBackground(JTable table, int row, boolean isSelected) {
        Color base = isSelected
                ? ThemeConfig.TABLE_SELECT_BG
                : (row % 2 == 0 ? ThemeConfig.SURFACE : ThemeConfig.TABLE_ZEBRA_BG);

        Object hrObj = table.getClientProperty(PROP_HOVER_ROW);
        Object haObj = table.getClientProperty(PROP_HOVER_ALPHA);
        int hoverRow = hrObj instanceof Integer ? (Integer) hrObj : -1;
        float hoverAlpha = haObj instanceof Float ? (Float) haObj : 0f;

        if (!isSelected && hoverRow == row && hoverAlpha > 0.01f) {
            base = ThemeConfig.blend(base, HOVER_ROW_BG, hoverAlpha);
        }

        Object crObj = table.getClientProperty(PROP_CLICK_ROW);
        Object caObj = table.getClientProperty(PROP_CLICK_ALPHA);
        int clickRow = crObj instanceof Integer ? (Integer) crObj : -1;
        float clickAlpha = caObj instanceof Float ? (Float) caObj : 0f;

        if (clickRow == row && clickAlpha > 0.01f) {
            base = ThemeConfig.blend(base, CLICK_PULSE_BG, clickAlpha * 0.55f);
        }
        return base;
    }

    public static JScrollPane wrapTable(JTable table) {
        styleTable(table);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(ThemeConfig.BORDER));
        sp.getViewport().setBackground(ThemeConfig.SURFACE);
        return sp;
    }

    public static void applyStatusBadgeRenderer(JTable table, int... columnIndices) {
        StatusBadgeRenderer badgeRenderer = new StatusBadgeRenderer();
        for (int col : columnIndices) {
            if (col >= 0 && col < table.getColumnModel().getColumnCount()) {
                table.getColumnModel().getColumn(col).setCellRenderer(badgeRenderer);
            }
        }
    }

    private static class ModernHeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            lbl.setBackground(ThemeConfig.TABLE_HEADER_BG);
            lbl.setForeground(ThemeConfig.TEXT_PRIMARY);
            lbl.setFont(ThemeConfig.FONT_BODY_BOLD);
            lbl.setHorizontalAlignment(SwingConstants.LEFT);
            lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeConfig.BORDER),
                    new EmptyBorder(0, 7, 0, 7)
            ));
            lbl.setOpaque(true);
            return lbl;
        }
    }

    private static class ZebraCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            Color rowBg = computeRowBackground(table, row, isSelected);
            lbl.setBackground(rowBg);
            lbl.setForeground(isSelected ? ThemeConfig.PRIMARY : ThemeConfig.TEXT_PRIMARY);
            lbl.setFont(isSelected ? ThemeConfig.FONT_BODY_BOLD : ThemeConfig.FONT_BODY);

            if (isSelected && column == 0) {
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 3, 0, 0, ThemeConfig.PRIMARY),
                        new EmptyBorder(0, 7, 0, 10)
                ));
            } else {
                lbl.setBorder(new EmptyBorder(0, 10, 0, 10));
            }
            lbl.setOpaque(true);
            return lbl;
        }
    }

    private static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        private String text = "";
        private Color pillBg = ThemeConfig.BADGE_GRAY_BG;
        private Color pillFg = ThemeConfig.BADGE_GRAY_FG;
        private Color rowBg = ThemeConfig.SURFACE;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            this.text = value != null ? value.toString() : "";
            this.rowBg = computeRowBackground(table, row, isSelected);

            resolveColors(this.text);
            setOpaque(true);
            setBackground(rowBg);
            return this;
        }

        private void resolveColors(String status) {
            String s = status.trim().toLowerCase(Locale.ROOT);
            if (s.contains("hoạt động") || s.contains("lưu hành") && !s.contains("ngừng")
                    || s.equals("đã trả") || s.equals("đã nhận") || s.equals("bình thường")
                    || s.equals("nhập thêm") || s.equals("khởi tạo")) {
                pillBg = ThemeConfig.BADGE_GREEN_BG;
                pillFg = ThemeConfig.BADGE_GREEN_FG;
            } else if (s.contains("quá hạn") || s.contains("khóa") || s.contains("hết hạn")
                    || s.contains("thanh lý") || s.contains("hư hỏng") || s.contains("mất sách")
                    || s.contains("đã hủy") || s.contains("đã ẩn") || s.contains("ngừng")
                    || s.contains("ngày")) {
                pillBg = ThemeConfig.BADGE_RED_BG;
                pillFg = ThemeConfig.BADGE_RED_FG;
            } else if (s.contains("đang mượn") || s.contains("đang chờ") || s.contains("đã có sách")
                    || s.contains("cần kiểm tra") || s.contains("chưa trả")) {
                pillBg = ThemeConfig.BADGE_AMBER_BG;
                pillFg = ThemeConfig.BADGE_AMBER_FG;
            } else if (s.equals("admin") || s.contains("cập nhật") || s.contains("sao lưu")) {
                pillBg = ThemeConfig.BADGE_BLUE_BG;
                pillFg = ThemeConfig.BADGE_BLUE_FG;
            } else {
                pillBg = ThemeConfig.BADGE_GRAY_BG;
                pillFg = ThemeConfig.BADGE_GRAY_FG;
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g2.setColor(rowBg);
            g2.fillRect(0, 0, getWidth(), getHeight());

            if (!text.isEmpty()) {
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                int textW = fm.stringWidth(text);
                int pillW = Math.min(getWidth() - 12, textW + 20);
                int pillH = 24;
                int x = 8;
                int y = (getHeight() - pillH) / 2;

                g2.setColor(pillBg);
                g2.fillRoundRect(x, y, pillW, pillH, 14, 14);

                g2.setColor(pillFg);
                int tx = x + (pillW - textW) / 2;
                int ty = y + ((pillH - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(text, Math.max(x + 6, tx), ty);
            }
            g2.dispose();
        }
    }
}
