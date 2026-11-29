package gui;

import bus.ThongKeBUS;
import gui.components.AnimatedButton;
import gui.components.ElevatedCardPanel;
import gui.components.MotionTabbedPane;
import gui.components.StyledTableHelper;
import utils.PrintExportUtil;
import utils.ThemeConfig;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class ThongKePanel extends JPanel {
    private ThongKeBUS thongKeBUS = new ThongKeBUS();

    private JLabel lblTongSach, lblTongDocGia, lblDangMuon, lblTongPhat, lblPhatDuKien;
    private DefaultTableModel topSachModel, quaHanModel;

    // Tab 2: Thống kê theo kỳ & Thể loại
    private JTextField txtTuNgay, txtDenNgay;
    private JLabel lblKyMuon, lblKyTra, lblKyPhat;
    private DefaultTableModel theoThangModel, theoTheLoaiModel;
    private MonthlyBarChartPanel chartPanel;

    private Timer countUpTimer;

    public ThongKePanel() {
        initUI();
        loadData();
    }

    private void initUI() {
        setLayout(new BorderLayout(15, 14));
        ThemeConfig.stylePanelRoot(this);

        // 1. HEADER & NÚT LÀM MỚI
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        JLabel lblTitle = ThemeConfig.createPageTitle("THỐNG KÊ & TỔNG QUAN THƯ VIỆN");
        AnimatedButton btnRefresh = new AnimatedButton("Làm mới số liệu", ThemeConfig.PRIMARY);
        btnRefresh.addActionListener(e -> loadData());

        topPanel.add(lblTitle, BorderLayout.WEST);
        topPanel.add(btnRefresh, BorderLayout.EAST);

        // 2. 5 THẺ KPI NỔI 2.5D (HOVER LIFT + COUNT-UP ANIMATION)
        JPanel cardsPanel = new JPanel(new GridLayout(1, 5, 12, 0));
        cardsPanel.setOpaque(false);
        cardsPanel.setPreferredSize(new Dimension(0, 114));

        lblTongSach = new JLabel("0");
        lblTongDocGia = new JLabel("0");
        lblDangMuon = new JLabel("0");
        lblTongPhat = new JLabel("0 VNĐ");
        lblPhatDuKien = new JLabel("0 VNĐ");

        cardsPanel.add(createStatCard("TỔNG ĐẦU SÁCH", lblTongSach, ThemeConfig.PRIMARY));
        cardsPanel.add(createStatCard("ĐỘC GIẢ HOẠT ĐỘNG", lblTongDocGia, ThemeConfig.ACCENT_EMERALD));
        cardsPanel.add(createStatCard("PHIẾU ĐANG MƯỢN", lblDangMuon, ThemeConfig.ACCENT_AMBER));
        cardsPanel.add(createStatCard("TỔNG PHẠT ĐÃ THU", lblTongPhat, ThemeConfig.DANGER));
        cardsPanel.add(createStatCard("PHẠT DỰ KIẾN QUÁ HẠN", lblPhatDuKien, ThemeConfig.PURPLE));

        // 3. TAB NỘI DUNG (Chuyển tab mượt với MotionTabbedPane)
        MotionTabbedPane tabbedPane = new MotionTabbedPane();
        tabbedPane.addTab("Tổng quan & Quá hạn", createOverviewTab());
        tabbedPane.addTab("Thống kê theo kỳ & Thể loại", createPeriodAnalyticsTab());

        JPanel centerPanel = new JPanel(new BorderLayout(0, 14));
        centerPanel.setOpaque(false);
        centerPanel.add(cardsPanel, BorderLayout.NORTH);
        centerPanel.add(tabbedPane, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel createOverviewTab() {
        topSachModel = new DefaultTableModel(new String[]{"Mã sách", "Tên sách", "Tác giả", "Lượt mượn"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblTopSach = new JTable(topSachModel);
        ElevatedCardPanel topSachCard = createTableSection("Top sách được mượn nhiều nhất", tblTopSach, "TopSachMuonNhieu");
        setColumnWidth(tblTopSach, 0, 68, 74, 86);
        setColumnWidth(tblTopSach, 1, 108, 145, 400);
        setColumnWidth(tblTopSach, 2, 88, 105, 250);
        setColumnWidth(tblTopSach, 3, 88, 94, 115);

        quaHanModel = new DefaultTableModel(new String[]{"Mã phiếu", "Độc giả", "SĐT", "Ngày mượn", "Hạn trả", "Quá hạn"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblQuaHan = new JTable(quaHanModel);
        ElevatedCardPanel quaHanCard = createTableSection("Danh sách phiếu mượn quá hạn chưa trả", tblQuaHan, "PhieuMuonQuaHan");
        StyledTableHelper.applyStatusBadgeRenderer(tblQuaHan, 5);
        setColumnWidth(tblQuaHan, 0, 76, 80, 95);
        setColumnWidth(tblQuaHan, 1, 92, 118, 220);
        setColumnWidth(tblQuaHan, 2, 84, 90, 115);
        setColumnWidth(tblQuaHan, 3, 91, 96, 118);
        setColumnWidth(tblQuaHan, 4, 78, 84, 110);
        setColumnWidth(tblQuaHan, 5, 80, 88, 115);

        JPanel tablesPanel = new JPanel(new GridBagLayout());
        tablesPanel.setOpaque(false);
        tablesPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.43;
        gbc.insets = new Insets(0, 0, 0, 14);
        tablesPanel.add(topSachCard, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.57;
        gbc.insets = new Insets(0, 0, 0, 0);
        tablesPanel.add(quaHanCard, gbc);
        return tablesPanel;
    }

    private void setColumnWidth(JTable table, int colIdx, int minW, int prefW, int maxW) {
        if (colIdx >= 0 && colIdx < table.getColumnModel().getColumnCount()) {
            javax.swing.table.TableColumn col = table.getColumnModel().getColumn(colIdx);
            col.setMinWidth(minW);
            col.setPreferredWidth(prefW);
            if (maxW > 0) {
                col.setMaxWidth(maxW);
            }
        }
    }

    private JPanel createPeriodAnalyticsTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(10, 0, 0, 0));

        // Thanh lọc Từ ngày - Đến ngày + KPI trong kỳ trong ElevatedCardPanel
        ElevatedCardPanel topFilterCard = new ElevatedCardPanel(new BorderLayout(12, 8));
        topFilterCard.setContentPadding(10, 14, 10, 14);
        JPanel filterBar = topFilterCard.getBodyContainer();

        JPanel filterInputs = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterInputs.setOpaque(false);
        LocalDate defaultTo = LocalDate.now();
        LocalDate defaultFrom = defaultTo.minusMonths(5).withDayOfMonth(1);

        txtTuNgay = new JTextField(defaultFrom.toString(), 10);
        txtDenNgay = new JTextField(defaultTo.toString(), 10);
        AnimatedButton btnLocKy = new AnimatedButton("Lọc theo kỳ", ThemeConfig.PRIMARY);

        filterInputs.add(ThemeConfig.createFieldLabel("Từ ngày (yyyy-MM-dd):"));
        filterInputs.add(txtTuNgay);
        filterInputs.add(ThemeConfig.createFieldLabel("Đến ngày:"));
        filterInputs.add(txtDenNgay);
        filterInputs.add(btnLocKy);

        JPanel periodSummary = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 4));
        periodSummary.setOpaque(false);
        lblKyMuon = new JLabel("Phiếu mượn kỳ: 0");
        lblKyTra = new JLabel("Đã trả kỳ: 0");
        lblKyPhat = new JLabel("Phạt thu trong kỳ: 0 VNĐ");
        Font summaryFont = ThemeConfig.FONT_BODY_BOLD;
        lblKyMuon.setFont(summaryFont);
        lblKyMuon.setForeground(ThemeConfig.PRIMARY);
        lblKyTra.setFont(summaryFont);
        lblKyTra.setForeground(ThemeConfig.ACCENT_EMERALD);
        lblKyPhat.setFont(summaryFont);
        lblKyPhat.setForeground(ThemeConfig.DANGER);
        periodSummary.add(lblKyMuon);
        periodSummary.add(lblKyTra);
        periodSummary.add(lblKyPhat);

        filterBar.add(filterInputs, BorderLayout.WEST);
        filterBar.add(periodSummary, BorderLayout.EAST);

        // Bên trái: Biểu đồ cột trong ElevatedCardPanel + Bảng theo tháng
        ElevatedCardPanel chartCard = new ElevatedCardPanel("Biểu đồ lượt phiếu mượn theo tháng");
        chartPanel = new MonthlyBarChartPanel();
        chartPanel.setPreferredSize(new Dimension(0, 185));
        chartCard.getBodyContainer().add(chartPanel, BorderLayout.CENTER);

        theoThangModel = new DefaultTableModel(new String[]{"Tháng", "Phiếu mượn", "Phiếu đã trả", "Tiền phạt (VNĐ)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblThang = new JTable(theoThangModel);
        ElevatedCardPanel thangTableCard = createTableSection("Chi tiết theo tháng", tblThang, "ThongKeTheoThang");

        JPanel leftPanel = new JPanel(new BorderLayout(0, 10));
        leftPanel.setOpaque(false);
        leftPanel.add(chartCard, BorderLayout.NORTH);
        leftPanel.add(thangTableCard, BorderLayout.CENTER);

        // Bên phải: Bảng thống kê theo Thể loại
        theoTheLoaiModel = new DefaultTableModel(
                new String[]{"Thể loại", "Đầu sách", "Tổng bản", "Còn lại", "Thanh lý", "Lượt mượn"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblTheLoai = new JTable(theoTheLoaiModel);
        ElevatedCardPanel theLoaiCard = createTableSection("Thống kê sách & lượt mượn theo Thể loại", tblTheLoai, "ThongKeTheoTheLoai");

        JPanel bodyGrid = new JPanel(new GridLayout(1, 2, 14, 0));
        bodyGrid.setOpaque(false);
        bodyGrid.add(leftPanel);
        bodyGrid.add(theLoaiCard);

        panel.add(topFilterCard, BorderLayout.NORTH);
        panel.add(bodyGrid, BorderLayout.CENTER);

        btnLocKy.addActionListener(e -> loadPeriodData(true));
        return panel;
    }

    private ElevatedCardPanel createTableSection(String title, JTable table, String csvPrefix) {
        ElevatedCardPanel card = new ElevatedCardPanel(title);
        AnimatedButton btnExport = new AnimatedButton("Xuất CSV (Excel)", ThemeConfig.ACCENT_EMERALD);
        btnExport.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnExport.addActionListener(e ->
                PrintExportUtil.exportTableToCSV(this, table.getModel(), csvPrefix + "_" + LocalDate.now())
        );
        card.setHeaderAccessory(btnExport);
        card.getBodyContainer().add(StyledTableHelper.wrapTable(table), BorderLayout.CENTER);
        return card;
    }

    private ElevatedCardPanel createStatCard(String title, JLabel valueLabel, Color accentColor) {
        ElevatedCardPanel card = new ElevatedCardPanel(new BorderLayout(5, 6));
        card.enableHoverLift(true);
        card.setElevationProfile(4.5f, 1.1f);
        card.setAccentBarColor(accentColor);
        card.setContentPadding(14, 18, 14, 14);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitle.setForeground(ThemeConfig.TEXT_SECONDARY);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(ThemeConfig.TEXT_PRIMARY);

        card.getBodyContainer().add(lblTitle, BorderLayout.NORTH);
        card.getBodyContainer().add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        loadData();
    }

    public void loadData() {
        int targetSach = thongKeBUS.getTongSoDauSach();
        int targetDocGia = thongKeBUS.getTongSoDocGia();
        int targetDangMuon = thongKeBUS.getSoPhieuDangMuon();
        double targetTongPhat = thongKeBUS.getTongTienPhat();
        double targetPhatDuKien = thongKeBUS.getTienPhatDuKienQuaHan();

        startKpiCountUp(targetSach, targetDocGia, targetDangMuon, targetTongPhat, targetPhatDuKien);

        topSachModel.setRowCount(0);
        for (Object[] row : thongKeBUS.getTopSachMuonNhieu()) {
            topSachModel.addRow(row);
        }

        quaHanModel.setRowCount(0);
        for (Object[] row : thongKeBUS.getDanhSachQuaHan()) {
            quaHanModel.addRow(row);
        }

        loadPeriodData(false);
    }

    private void startKpiCountUp(int targetSach, int targetDocGia, int targetDangMuon,
                                 double targetTongPhat, double targetPhatDuKien) {
        if (countUpTimer != null && countUpTimer.isRunning()) {
            countUpTimer.stop();
        }
        long startTime = System.currentTimeMillis();
        final int durationMs = 420;

        countUpTimer = new Timer(16, e -> {
            float t = Math.min(1f, (System.currentTimeMillis() - startTime) / (float) durationMs);
            float eased = 1f - (float) Math.pow(1f - t, 3);

            lblTongSach.setText(String.valueOf(Math.round(targetSach * eased)));
            lblTongDocGia.setText(String.valueOf(Math.round(targetDocGia * eased)));
            lblDangMuon.setText(String.valueOf(Math.round(targetDangMuon * eased)));
            lblTongPhat.setText(String.format("%,.0f VNĐ", targetTongPhat * eased));
            lblPhatDuKien.setText(String.format("%,.0f VNĐ", targetPhatDuKien * eased));

            if (t >= 1f) {
                lblTongSach.setText(String.valueOf(targetSach));
                lblTongDocGia.setText(String.valueOf(targetDocGia));
                lblDangMuon.setText(String.valueOf(targetDangMuon));
                lblTongPhat.setText(String.format("%,.0f VNĐ", targetTongPhat));
                lblPhatDuKien.setText(String.format("%,.0f VNĐ", targetPhatDuKien));
                countUpTimer.stop();
            }
        });
        countUpTimer.start();
    }

    private void loadPeriodData(boolean showErrors) {
        if (txtTuNgay == null || txtDenNgay == null) {
            return;
        }
        try {
            LocalDate tu = LocalDate.parse(txtTuNgay.getText().trim());
            LocalDate den = LocalDate.parse(txtDenNgay.getText().trim());
            if (tu.isAfter(den)) {
                if (showErrors) {
                    JOptionPane.showMessageDialog(this, "Từ ngày không được lớn hơn Đến ngày!",
                            "Khoảng thời gian không hợp lệ", JOptionPane.WARNING_MESSAGE);
                }
                return;
            }

            lblKyMuon.setText("Phiếu mượn kỳ: " + thongKeBUS.getSoPhieuMuonTheoKy(tu, den));
            lblKyTra.setText("Đã trả kỳ: " + thongKeBUS.getSoPhieuDaTraTheoKy(tu, den));
            lblKyPhat.setText(String.format("Phạt thu trong kỳ: %,.0f VNĐ", thongKeBUS.getTongTienPhatTheoKy(tu, den)));

            List<Object[]> monthlyRows = thongKeBUS.getThongKeTheoThang(tu, den);
            theoThangModel.setRowCount(0);
            List<String> chartLabels = new ArrayList<>();
            List<Integer> chartValues = new ArrayList<>();
            for (Object[] r : monthlyRows) {
                theoThangModel.addRow(r);
                chartLabels.add(String.valueOf(r[0]));
                chartValues.add((Integer) r[1]);
            }
            chartPanel.setData(chartLabels, chartValues);

            theoTheLoaiModel.setRowCount(0);
            for (Object[] r : thongKeBUS.getThongKeTheoTheLoai()) {
                theoTheLoaiModel.addRow(r);
            }
        } catch (DateTimeParseException ex) {
            if (showErrors) {
                JOptionPane.showMessageDialog(this, "Ngày lọc phải đúng định dạng yyyy-MM-dd!",
                        "Sai định dạng ngày", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private static class MonthlyBarChartPanel extends JPanel {
        private List<String> labels = new ArrayList<>();
        private List<Integer> values = new ArrayList<>();
        private float animProgress = 1f;
        private Timer growTimer;
        private int hoveredIdx = -1;
        private final List<Rectangle> barRects = new ArrayList<>();

        public MonthlyBarChartPanel() {
            setOpaque(false);
            MouseAdapter ma = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int found = -1;
                    for (int i = 0; i < barRects.size(); i++) {
                        if (barRects.get(i).contains(e.getPoint())) {
                            found = i;
                            break;
                        }
                    }
                    if (found != hoveredIdx) {
                        hoveredIdx = found;
                        setCursor(found >= 0 ? new Cursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (hoveredIdx != -1) {
                        hoveredIdx = -1;
                        setCursor(Cursor.getDefaultCursor());
                        repaint();
                    }
                }
            };
            addMouseListener(ma);
            addMouseMotionListener(ma);
        }

        public void setData(List<String> labels, List<Integer> values) {
            this.labels = labels != null ? labels : new ArrayList<>();
            this.values = values != null ? values : new ArrayList<>();
            this.hoveredIdx = -1;

            if (growTimer != null && growTimer.isRunning()) {
                growTimer.stop();
            }
            if (this.labels.isEmpty()) {
                animProgress = 1f;
                repaint();
                return;
            }
            animProgress = 0.05f;
            long start = System.currentTimeMillis();
            growTimer = new Timer(16, e -> {
                float t = Math.min(1f, (System.currentTimeMillis() - start) / 380f);
                animProgress = 1f - (float) Math.pow(1f - t, 3);
                repaint();
                if (t >= 1f) {
                    animProgress = 1f;
                    growTimer.stop();
                }
            });
            growTimer.start();
        }

        @Override
        public void removeNotify() {
            if (growTimer != null && growTimer.isRunning()) {
                growTimer.stop();
            }
            super.removeNotify();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            barRects.clear();
            int w = getWidth();
            int h = getHeight();
            int padLeft = 40;
            int padRight = 18;
            int padTop = 28;
            int padBottom = 32;

            if (labels.isEmpty()) {
                g2.setColor(ThemeConfig.TEXT_SECONDARY);
                g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
                String msg = "Chưa có dữ liệu phiếu mượn trong khoảng thời gian đã chọn";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(msg, Math.max(12, (w - fm.stringWidth(msg)) / 2), h / 2);
                g2.dispose();
                return;
            }

            int chartW = Math.max(1, w - padLeft - padRight);
            int chartH = Math.max(1, h - padTop - padBottom);
            int maxVal = 1;
            for (int v : values) {
                if (v > maxVal) maxVal = v;
            }

            g2.setColor(ThemeConfig.BORDER);
            g2.drawLine(padLeft, padTop, padLeft, padTop + chartH);
            g2.drawLine(padLeft, padTop + chartH, padLeft + chartW, padTop + chartH);

            int count = labels.size();
            int slotW = Math.max(24, chartW / count);
            int barW = Math.min(44, Math.max(14, (int) (slotW * 0.54)));

            g2.setFont(ThemeConfig.FONT_SMALL);
            FontMetrics fm = g2.getFontMetrics();

            for (int i = 0; i < count; i++) {
                int val = values.get(i);
                int fullBarH = (int) Math.round((double) val / maxVal * (chartH - 14));
                int barH = Math.max(2, Math.round(fullBarH * animProgress));
                boolean isHovered = (i == hoveredIdx);
                int drawW = isHovered ? barW + 4 : barW;
                int x = padLeft + i * slotW + (slotW - drawW) / 2;
                int y = padTop + chartH - barH - (isHovered ? 2 : 0);

                barRects.add(new Rectangle(padLeft + i * slotW, padTop, slotW, chartH));

                if (isHovered) {
                    g2.setColor(new Color(37, 99, 235, 40));
                    g2.fillRoundRect(x - 2, y - 2, drawW + 4, barH + 4, 10, 10);
                }

                Color topC = isHovered ? ThemeConfig.ACCENT_AMBER : ThemeConfig.PRIMARY_HOVER;
                Color botC = isHovered ? new Color(0xB45309) : ThemeConfig.PRIMARY;
                GradientPaint gp = new GradientPaint(x, y, topC, x, y + Math.max(1, barH), botC);
                g2.setPaint(gp);
                g2.fillRoundRect(x, y, drawW, barH, 8, 8);

                String valStr = String.valueOf(val);
                g2.setColor(isHovered ? ThemeConfig.ACCENT_AMBER : ThemeConfig.TEXT_PRIMARY);
                g2.setFont(isHovered ? ThemeConfig.FONT_BODY_BOLD : ThemeConfig.FONT_SMALL);
                FontMetrics vfm = g2.getFontMetrics();
                g2.drawString(valStr, x + (drawW - vfm.stringWidth(valStr)) / 2, Math.max(padTop - 4, y - 5));

                g2.setFont(ThemeConfig.FONT_SMALL);
                String lbl = labels.get(i);
                g2.setColor(isHovered ? ThemeConfig.TEXT_PRIMARY : ThemeConfig.TEXT_SECONDARY);
                g2.drawString(lbl, padLeft + i * slotW + (slotW - fm.stringWidth(lbl)) / 2, padTop + chartH + 17);
            }

            g2.dispose();
        }
    }
}
