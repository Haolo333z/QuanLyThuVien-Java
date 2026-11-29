package gui;

import bus.DocGiaBUS;
import dto.DocGiaDTO;
import gui.components.AnimatedButton;
import gui.components.ElevatedCardPanel;
import gui.components.StyledTableHelper;
import utils.ThemeConfig;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class DocGiaPanel extends JPanel {
    private DocGiaBUS docGiaBUS = new DocGiaBUS();

    private JTextField txtMaDG, txtHoTen, txtNgaySinh, txtSDT, txtEmail, txtDiaChi, txtNgayLap, txtNgayHetHan, txtTimKiem;
    private JComboBox<String> cboGioiTinh;
    private JLabel lblTrangThaiBadge;
    private boolean selectedTrangThai = true;
    private JTable table;
    private DefaultTableModel tableModel;

    public DocGiaPanel() {
        initUI();
        loadData(docGiaBUS.getAll());
    }

    private void initUI() {
        setLayout(new BorderLayout(12, 12));
        ThemeConfig.stylePanelRoot(this);

        // 1. HEADER & TÌM KIẾM
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        topPanel.setOpaque(false);

        JLabel lblTitle = ThemeConfig.createPageTitle("QUẢN LÝ ĐỘC GIẢ");

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);
        txtTimKiem = new JTextField(20);
        txtTimKiem.putClientProperty("JTextField.placeholderText", "Tìm theo tên, SĐT, email...");
        AnimatedButton btnTim = new AnimatedButton("Tìm kiếm", ThemeConfig.PRIMARY);
        AnimatedButton btnTaiLai = new AnimatedButton("Tải lại", ThemeConfig.NEUTRAL);
        searchPanel.add(txtTimKiem);
        searchPanel.add(btnTim);
        searchPanel.add(btnTaiLai);

        topPanel.add(lblTitle, BorderLayout.WEST);
        topPanel.add(searchPanel, BorderLayout.EAST);

        // 2. FORM NHẬP THÔNG TIN TRONG CARD 2.5D
        ElevatedCardPanel formCard = new ElevatedCardPanel("Thông tin thẻ độc giả", new BorderLayout(10, 10));

        JPanel fieldsPanel = new JPanel(new GridLayout(5, 4, 12, 8));
        fieldsPanel.setOpaque(false);

        txtMaDG = new JTextField(); txtMaDG.setEditable(false);
        txtHoTen = new JTextField();
        txtNgaySinh = new JTextField();
        txtNgaySinh.putClientProperty("JTextField.placeholderText", "yyyy-MM-dd (VD: 2005-02-15)");
        cboGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
        txtSDT = new JTextField();
        txtEmail = new JTextField();
        txtDiaChi = new JTextField();
        txtNgayLap = new JTextField(); txtNgayLap.setEditable(false);
        txtNgayHetHan = new JTextField(); txtNgayHetHan.setEditable(false);
        lblTrangThaiBadge = new JLabel("Hoạt động (mặc định)", SwingConstants.CENTER);
        lblTrangThaiBadge.setOpaque(true);
        lblTrangThaiBadge.setFont(ThemeConfig.FONT_BODY_BOLD);
        lblTrangThaiBadge.setBorder(new EmptyBorder(4, 10, 4, 10));
        capNhatBadgeTrangThai(true, true);

        JPanel badgeWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
        badgeWrapper.setOpaque(false);
        badgeWrapper.add(lblTrangThaiBadge);

        fieldsPanel.add(ThemeConfig.createFieldLabel("Mã độc giả:"));     fieldsPanel.add(txtMaDG);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Họ tên (*):"));     fieldsPanel.add(txtHoTen);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Ngày sinh:"));      fieldsPanel.add(txtNgaySinh);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Giới tính:"));      fieldsPanel.add(cboGioiTinh);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Số ĐT (*):"));      fieldsPanel.add(txtSDT);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Email:"));          fieldsPanel.add(txtEmail);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Địa chỉ:"));        fieldsPanel.add(txtDiaChi);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Trạng thái thẻ:")); fieldsPanel.add(badgeWrapper);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Ngày lập thẻ:"));   fieldsPanel.add(txtNgayLap);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Ngày hết hạn:"));   fieldsPanel.add(txtNgayHetHan);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        buttonPanel.setOpaque(false);

        AnimatedButton btnThem = new AnimatedButton("Lập thẻ mới (+1 năm)", ThemeConfig.ACCENT_EMERALD);
        AnimatedButton btnSua = new AnimatedButton("Cập nhật", ThemeConfig.PRIMARY);
        AnimatedButton btnGiaHan = new AnimatedButton("Gia hạn (+1 năm)", ThemeConfig.PURPLE);
        AnimatedButton btnKhoa = new AnimatedButton("Khóa / Mở khóa", ThemeConfig.ACCENT_AMBER);
        AnimatedButton btnResetMK = new AnimatedButton("Đặt lại MK (123456)", ThemeConfig.INFO);
        AnimatedButton btnLamMoi = new AnimatedButton("Làm mới", ThemeConfig.NEUTRAL);

        buttonPanel.add(btnThem);
        buttonPanel.add(btnSua);
        buttonPanel.add(btnGiaHan);
        buttonPanel.add(btnKhoa);
        buttonPanel.add(btnResetMK);
        buttonPanel.add(btnLamMoi);

        formCard.getBodyContainer().add(fieldsPanel, BorderLayout.CENTER);
        formCard.getBodyContainer().add(buttonPanel, BorderLayout.SOUTH);

        // 3. BẢNG DANH SÁCH TRONG CARD 2.5D
        String[] columns = {"Mã ĐG", "Họ tên", "Tài khoản", "Ngày sinh", "Giới tính", "SĐT", "Email", "Địa chỉ", "Ngày lập", "Ngày hết hạn", "Trạng thái"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = StyledTableHelper.wrapTable(table);
        StyledTableHelper.applyStatusBadgeRenderer(table, 10);

        ElevatedCardPanel tableCard = new ElevatedCardPanel("Danh sách thẻ độc giả");
        tableCard.getBodyContainer().add(scrollPane, BorderLayout.CENTER);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 12));
        centerPanel.setOpaque(false);
        centerPanel.add(formCard, BorderLayout.NORTH);
        centerPanel.add(tableCard, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);

        // 4. SỰ KIỆN
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int r = table.convertRowIndexToModel(table.getSelectedRow());
                txtMaDG.setText(val(r, 0));
                txtHoTen.setText(val(r, 1));
                txtNgaySinh.setText(val(r, 3));
                String gioiTinh = val(r, 4);
                if (!gioiTinh.isEmpty()) {
                    cboGioiTinh.setSelectedItem(gioiTinh);
                } else {
                    cboGioiTinh.setSelectedIndex(0);
                }
                txtSDT.setText(val(r, 5));
                txtEmail.setText(val(r, 6));
                txtDiaChi.setText(val(r, 7));
                txtNgayLap.setText(val(r, 8));
                txtNgayHetHan.setText(val(r, 9));
                capNhatBadgeTrangThai("Hoạt động".equals(val(r, 10)), false);
            }
        });

        btnThem.addActionListener(e -> xuLyThem());
        btnSua.addActionListener(e -> xuLySua());
        btnGiaHan.addActionListener(e -> xuLyGiaHan());
        btnKhoa.addActionListener(e -> xuLyKhoaMo());
        btnResetMK.addActionListener(e -> xuLyResetMatKhau());
        btnLamMoi.addActionListener(e -> clearForm());
        btnTim.addActionListener(e -> loadData(docGiaBUS.search(txtTimKiem.getText())));
        btnTaiLai.addActionListener(e -> {
            txtTimKiem.setText("");
            loadData(docGiaBUS.getAll());
        });
    }

    private void capNhatBadgeTrangThai(boolean hoatDong, boolean isNewMode) {
        this.selectedTrangThai = hoatDong;
        if (lblTrangThaiBadge == null) return;
        if (isNewMode) {
            lblTrangThaiBadge.setText("Hoạt động (mặc định)");
            lblTrangThaiBadge.setBackground(ThemeConfig.BADGE_GREEN_BG);
            lblTrangThaiBadge.setForeground(ThemeConfig.BADGE_GREEN_FG);
        } else if (hoatDong) {
            lblTrangThaiBadge.setText("Hoạt động");
            lblTrangThaiBadge.setBackground(ThemeConfig.BADGE_GREEN_BG);
            lblTrangThaiBadge.setForeground(ThemeConfig.BADGE_GREEN_FG);
        } else {
            lblTrangThaiBadge.setText("Đã khóa");
            lblTrangThaiBadge.setBackground(ThemeConfig.BADGE_RED_BG);
            lblTrangThaiBadge.setForeground(ThemeConfig.BADGE_RED_FG);
        }
    }

    private String val(int row, int col) {
        Object o = tableModel.getValueAt(row, col);
        return o != null ? o.toString() : "";
    }

    private void loadData(List<DocGiaDTO> list) {
        tableModel.setRowCount(0);
        for (DocGiaDTO dg : list) {
            tableModel.addRow(new Object[]{
                    dg.getMaDocGia(),
                    dg.getHoTen(),
                    dg.getTenDangNhap() != null ? dg.getTenDangNhap() : ("dg" + dg.getMaDocGia()),
                    dg.getNgaySinh() != null ? dg.getNgaySinh().toString() : "",
                    dg.getGioiTinh(),
                    dg.getSoDienThoai(),
                    dg.getEmail(),
                    dg.getDiaChi(),
                    dg.getNgayLapThe().toString(),
                    dg.getNgayHetHan().toString(),
                    dg.isTrangThai() ? "Hoạt động" : "Đã khóa"
            });
        }
    }

    public void refreshData() {
        txtTimKiem.setText("");
        loadData(docGiaBUS.getAll());
    }

    private LocalDate parseNgaySinh() {
        String s = txtNgaySinh.getText().trim();
        if (s.isEmpty()) return null;
        return LocalDate.parse(s);
    }

    private void xuLyThem() {
        try {
            DocGiaDTO dg = new DocGiaDTO(
                    0,
                    txtHoTen.getText().trim(),
                    parseNgaySinh(),
                    cboGioiTinh.getSelectedItem().toString(),
                    txtSDT.getText().trim(),
                    txtEmail.getText().trim(),
                    txtDiaChi.getText().trim(),
                    null, null,
                    true
            );
            String msg = docGiaBUS.addDocGia(dg);
            if ("OK".equals(msg)) {
                String tk = dg.getTenDangNhap() != null ? dg.getTenDangNhap() : ("dg" + dg.getMaDocGia());
                JOptionPane.showMessageDialog(this,
                        "Lập thẻ độc giả mới thành công (Hạn dùng +1 năm)!\n"
                        + "Tài khoản cổng Độc giả: " + tk + "\nMật khẩu mặc định: 123456");
                loadData(docGiaBUS.getAll());
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, msg, "Lỗi", JOptionPane.WARNING_MESSAGE);
            }
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Ngày sinh phải đúng định dạng yyyy-MM-dd (VD: 2005-02-15)!",
                    "Sai định dạng ngày", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Có lỗi xảy ra: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLySua() {
        if (txtMaDG.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn độc giả trong bảng để cập nhật!");
            return;
        }
        try {
            DocGiaDTO dg = new DocGiaDTO(
                    Integer.parseInt(txtMaDG.getText()),
                    txtHoTen.getText().trim(),
                    parseNgaySinh(),
                    cboGioiTinh.getSelectedItem().toString(),
                    txtSDT.getText().trim(),
                    txtEmail.getText().trim(),
                    txtDiaChi.getText().trim(),
                    LocalDate.parse(txtNgayLap.getText()),
                    LocalDate.parse(txtNgayHetHan.getText()),
                    selectedTrangThai
            );
            String msg = docGiaBUS.updateDocGia(dg);
            if ("OK".equals(msg)) {
                JOptionPane.showMessageDialog(this, "Cập nhật thông tin độc giả thành công!");
                loadData(docGiaBUS.getAll());
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, msg, "Lỗi", JOptionPane.WARNING_MESSAGE);
            }
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Ngày sinh phải đúng định dạng yyyy-MM-dd!",
                    "Sai định dạng ngày", JOptionPane.WARNING_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Mã độc giả không hợp lệ!",
                    "Lỗi dữ liệu", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Có lỗi xảy ra: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyGiaHan() {
        if (txtMaDG.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn độc giả cần gia hạn thẻ!");
            return;
        }
        try {
            int maDG = Integer.parseInt(txtMaDG.getText());
            LocalDate hanCu = txtNgayHetHan.getText().trim().isEmpty()
                    ? null
                    : LocalDate.parse(txtNgayHetHan.getText().trim());
            String res = docGiaBUS.giaHanThe(maDG, hanCu);
            if (res.startsWith("OK:")) {
                JOptionPane.showMessageDialog(this, "Gia hạn thành công! Ngày hết hạn mới: " + res.substring(3));
                loadData(docGiaBUS.getAll());
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, res, "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (DateTimeParseException | NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Dữ liệu thẻ độc giả không hợp lệ để gia hạn!",
                    "Lỗi dữ liệu", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void xuLyKhoaMo() {
        if (txtMaDG.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn độc giả trong bảng!");
            return;
        }
        int maDG = Integer.parseInt(txtMaDG.getText());
        boolean trangThaiMoi = !selectedTrangThai;
        String actionText = trangThaiMoi ? "MỞ KHÓA" : "KHÓA";
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn " + actionText + " thẻ độc giả này?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && docGiaBUS.toggleTrangThai(maDG, trangThaiMoi)) {
            JOptionPane.showMessageDialog(this, "Đã " + actionText.toLowerCase() + " thẻ độc giả!");
            loadData(docGiaBUS.getAll());
            clearForm();
        }
    }

    private void xuLyResetMatKhau() {
        if (txtMaDG.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn độc giả trong bảng!");
            return;
        }
        int maDG = Integer.parseInt(txtMaDG.getText());
        int confirm = JOptionPane.showConfirmDialog(this,
                "Đặt lại mật khẩu đăng nhập cổng độc giả của [" + txtHoTen.getText() + "] về mặc định '123456'?",
                "Xác nhận đặt lại mật khẩu", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String msg = docGiaBUS.resetMatKhauMacDinh(maDG);
            if ("OK".equals(msg)) {
                JOptionPane.showMessageDialog(this, "Đã đặt lại mật khẩu về '123456'!");
            } else {
                JOptionPane.showMessageDialog(this, msg, "Lỗi", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void clearForm() {
        txtMaDG.setText("");
        txtHoTen.setText("");
        txtNgaySinh.setText("");
        cboGioiTinh.setSelectedIndex(0);
        txtSDT.setText("");
        txtEmail.setText("");
        txtDiaChi.setText("");
        txtNgayLap.setText("");
        txtNgayHetHan.setText("");
        capNhatBadgeTrangThai(true, true);
        table.clearSelection();
    }
}
