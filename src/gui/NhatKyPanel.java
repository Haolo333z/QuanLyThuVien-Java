package gui;

import bus.NhatKyBUS;
import dto.NhatKyDTO;
import gui.components.AnimatedButton;
import gui.components.ElevatedCardPanel;
import gui.components.StyledTableHelper;
import utils.PrintExportUtil;
import utils.ThemeConfig;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class NhatKyPanel extends JPanel {
    private NhatKyBUS nhatKyBUS = new NhatKyBUS();

    private JComboBox<String> cboHanhDong, cboDoiTuong;
    private JTextField txtNguoiThucHien, txtTuNgay, txtDenNgay;
    private JTable tblLog;
    private DefaultTableModel logModel;
    private JTextArea txtChiTietCu, txtChiTietMoi;

    public NhatKyPanel() {
        initUI();
        refreshData();
    }

    private void initUI() {
        setLayout(new BorderLayout(12, 12));
        ThemeConfig.stylePanelRoot(this);

        // 1. HEADER
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        topPanel.setOpaque(false);

        JLabel lblTitle = ThemeConfig.createPageTitle("NHẬT KÝ HOẠT ĐỘNG HỆ THỐNG (AUDIT LOG)");
        AnimatedButton btnExport = new AnimatedButton("Xuất CSV (Excel)", ThemeConfig.ACCENT_EMERALD);
        topPanel.add(lblTitle, BorderLayout.WEST);
        topPanel.add(btnExport, BorderLayout.EAST);

        // 2. BỘ LỌC 2 HÀNG GỌN GÀNG TRONG ELEVATED CARD -> SỬA TRIỆT ĐỂ LỖI CHE MẤT HÀNG NÚT
        ElevatedCardPanel filterCard = new ElevatedCardPanel("Bộ lọc nhật ký (Chỉ dành cho Admin)", new GridLayout(2, 1, 0, 8));
        filterCard.setContentPadding(10, 14, 12, 14);

        cboHanhDong = new JComboBox<>(new String[]{"Tất cả"});
        cboDoiTuong = new JComboBox<>(new String[]{"Tất cả"});
        txtNguoiThucHien = new JTextField(16);
        txtNguoiThucHien.putClientProperty("JTextField.placeholderText", "Tài khoản, mã ĐT, chi tiết...");

        LocalDate today = LocalDate.now();
        txtTuNgay = new JTextField(today.minusDays(30).toString(), 10);
        txtDenNgay = new JTextField(today.toString(), 10);

        AnimatedButton btnLoc = new AnimatedButton("Lọc nhật ký", ThemeConfig.PRIMARY);
        AnimatedButton btnTaiLai = new AnimatedButton("Tải lại", ThemeConfig.NEUTRAL);

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        row1.setOpaque(false);
        row1.add(ThemeConfig.createFieldLabel("Hành động:"));
        row1.add(cboHanhDong);
        row1.add(ThemeConfig.createFieldLabel("Đối tượng:"));
        row1.add(cboDoiTuong);
        row1.add(ThemeConfig.createFieldLabel("Từ khóa:"));
        row1.add(txtNguoiThucHien);

        JPanel row2 = new JPanel(new BorderLayout(10, 0));
        row2.setOpaque(false);

        JPanel dateInputs = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        dateInputs.setOpaque(false);
        dateInputs.add(ThemeConfig.createFieldLabel("Từ ngày (yyyy-MM-dd):"));
        dateInputs.add(txtTuNgay);
        dateInputs.add(ThemeConfig.createFieldLabel("Đến ngày:"));
        dateInputs.add(txtDenNgay);

        JPanel filterButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        filterButtons.setOpaque(false);
        filterButtons.add(btnLoc);
        filterButtons.add(btnTaiLai);

        row2.add(dateInputs, BorderLayout.WEST);
        row2.add(filterButtons, BorderLayout.EAST);

        filterCard.getBodyContainer().add(row1);
        filterCard.getBodyContainer().add(row2);

        // 3. BẢNG NHẬT KÝ & CHI TIẾT TRONG ELEVATED CARD
        logModel = new DefaultTableModel(
                new String[]{"Mã NK", "Thời gian", "Vai trò", "Tài khoản", "Hành động", "Đối tượng", "Mã ĐT", "Chi tiết cũ", "Chi tiết mới"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblLog = new JTable(logModel);
        tblLog.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane spLog = StyledTableHelper.wrapTable(tblLog);
        StyledTableHelper.applyStatusBadgeRenderer(tblLog, 2, 4);

        ElevatedCardPanel logCard = new ElevatedCardPanel("Danh sách nhật ký (tối đa 500 bản ghi gần nhất)");
        logCard.getBodyContainer().add(spLog, BorderLayout.CENTER);

        txtChiTietCu = new JTextArea(3, 30);
        txtChiTietCu.setEditable(false);
        txtChiTietCu.setLineWrap(true);
        txtChiTietCu.setWrapStyleWord(true);
        txtChiTietCu.setFont(ThemeConfig.FONT_BODY);
        JScrollPane spCu = new JScrollPane(txtChiTietCu);
        spCu.setBorder(BorderFactory.createLineBorder(ThemeConfig.BORDER));

        txtChiTietMoi = new JTextArea(3, 30);
        txtChiTietMoi.setEditable(false);
        txtChiTietMoi.setLineWrap(true);
        txtChiTietMoi.setWrapStyleWord(true);
        txtChiTietMoi.setFont(ThemeConfig.FONT_BODY);
        JScrollPane spMoi = new JScrollPane(txtChiTietMoi);
        spMoi.setBorder(BorderFactory.createLineBorder(ThemeConfig.BORDER));

        ElevatedCardPanel cuCard = new ElevatedCardPanel("Chi tiết cũ");
        cuCard.getBodyContainer().add(spCu, BorderLayout.CENTER);

        ElevatedCardPanel moiCard = new ElevatedCardPanel("Chi tiết mới");
        moiCard.getBodyContainer().add(spMoi, BorderLayout.CENTER);

        JPanel detailPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        detailPanel.setOpaque(false);
        detailPanel.add(cuCard);
        detailPanel.add(moiCard);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, logCard, detailPanel);
        split.setDividerLocation(340);
        split.setOpaque(false);
        split.setBorder(null);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 12));
        centerPanel.setOpaque(false);
        centerPanel.add(filterCard, BorderLayout.NORTH);
        centerPanel.add(split, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);

        tblLog.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblLog.getSelectedRow() != -1) {
                int modelRow = tblLog.convertRowIndexToModel(tblLog.getSelectedRow());
                Object cu = logModel.getValueAt(modelRow, 7);
                Object moi = logModel.getValueAt(modelRow, 8);
                txtChiTietCu.setText(cu != null ? cu.toString() : "");
                txtChiTietMoi.setText(moi != null ? moi.toString() : "");
            }
        });

        btnLoc.addActionListener(e -> loadLogs(true));
        btnTaiLai.addActionListener(e -> refreshData());
        btnExport.addActionListener(e ->
                PrintExportUtil.exportTableToCSV(this, logModel, "NhatKyHeThong_" + LocalDate.now())
        );
    }

    public void refreshData() {
        reloadFilterDropdowns();
        loadLogs(false);
    }

    private void reloadFilterDropdowns() {
        Object prevHd = cboHanhDong.getSelectedItem();
        Object prevDt = cboDoiTuong.getSelectedItem();

        cboHanhDong.removeAllItems();
        cboHanhDong.addItem("Tất cả");
        for (String hd : nhatKyBUS.getDanhSachHanhDong()) {
            cboHanhDong.addItem(hd);
        }
        if (prevHd != null) cboHanhDong.setSelectedItem(prevHd);

        cboDoiTuong.removeAllItems();
        cboDoiTuong.addItem("Tất cả");
        for (String dt : nhatKyBUS.getDanhSachDoiTuong()) {
            cboDoiTuong.addItem(dt);
        }
        if (prevDt != null) cboDoiTuong.setSelectedItem(prevDt);
    }

    private void loadLogs(boolean showErrors) {
        try {
            LocalDate tu = txtTuNgay.getText().trim().isEmpty() ? null : LocalDate.parse(txtTuNgay.getText().trim());
            LocalDate den = txtDenNgay.getText().trim().isEmpty() ? null : LocalDate.parse(txtDenNgay.getText().trim());
            if (tu != null && den != null && tu.isAfter(den)) {
                if (showErrors) {
                    JOptionPane.showMessageDialog(this, "Từ ngày không được lớn hơn Đến ngày!",
                            "Khoảng ngày không hợp lệ", JOptionPane.WARNING_MESSAGE);
                }
                return;
            }

            String hd = cboHanhDong.getSelectedItem() != null ? cboHanhDong.getSelectedItem().toString() : "Tất cả";
            String dt = cboDoiTuong.getSelectedItem() != null ? cboDoiTuong.getSelectedItem().toString() : "Tất cả";
            String keyword = txtNguoiThucHien.getText().trim();

            List<NhatKyDTO> list = nhatKyBUS.search(hd, dt, keyword, tu, den);
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            logModel.setRowCount(0);
            txtChiTietCu.setText("");
            txtChiTietMoi.setText("");

            for (NhatKyDTO item : list) {
                logModel.addRow(new Object[]{
                        item.getMaNhatKy(),
                        item.getThoiGian() != null ? item.getThoiGian().format(fmt) : "",
                        item.getVaiTro(),
                        item.getTenDangNhap(),
                        item.getHanhDong(),
                        item.getDoiTuong(),
                        item.getMaDoiTuong() != null ? item.getMaDoiTuong() : "-",
                        item.getChiTietCu() != null ? item.getChiTietCu() : "",
                        item.getChiTietMoi() != null ? item.getChiTietMoi() : ""
                });
            }
        } catch (DateTimeParseException ex) {
            if (showErrors) {
                JOptionPane.showMessageDialog(this, "Ngày lọc phải đúng định dạng yyyy-MM-dd!",
                        "Sai định dạng ngày", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}
