package gui;

import bus.NhanVienBUS;
import dto.NhanVienDTO;
import gui.components.AnimatedButton;
import gui.components.ElevatedCardPanel;
import gui.components.StyledTableHelper;
import utils.ThemeConfig;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class NhanVienPanel extends JPanel {
    private NhanVienBUS nhanVienBUS = new NhanVienBUS();

    private JTextField txtMaNV, txtHoTen, txtTenDangNhap, txtSDT, txtEmail, txtTimKiem;
    private JPasswordField txtMatKhau;
    private JComboBox<String> cboVaiTro;
    private JLabel lblTrangThaiBadge;
    private boolean selectedTrangThai = true;

    private JCheckBox chkQuyenThongKe, chkQuyenSach, chkQuyenDocGia, chkQuyenMuonTra;
    private AnimatedButton btnLuuPhanQuyen;

    private JTable table;
    private DefaultTableModel tableModel;
    private List<NhanVienDTO> currentList = new ArrayList<>();

    public NhanVienPanel() {
        initUI();
        loadData(nhanVienBUS.getAll());
    }

    private void initUI() {
        setLayout(new BorderLayout(12, 12));
        ThemeConfig.stylePanelRoot(this);

        // 1. HEADER & THANH TÌM KIẾM
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        topPanel.setOpaque(false);

        JLabel lblTitle = ThemeConfig.createPageTitle("QUẢN LÝ NHÂN VIÊN");

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);
        txtTimKiem = new JTextField(20);
        txtTimKiem.putClientProperty("JTextField.placeholderText", "Tìm theo tên, tài khoản, SĐT...");
        AnimatedButton btnTim = new AnimatedButton("Tìm kiếm", ThemeConfig.PRIMARY);
        AnimatedButton btnTaiLai = new AnimatedButton("Tải lại", ThemeConfig.NEUTRAL);
        searchPanel.add(txtTimKiem);
        searchPanel.add(btnTim);
        searchPanel.add(btnTaiLai);

        topPanel.add(lblTitle, BorderLayout.WEST);
        topPanel.add(searchPanel, BorderLayout.EAST);

        // 2. FORM NHẬP THÔNG TIN TRONG CARD 2.5D
        ElevatedCardPanel formCard = new ElevatedCardPanel("Thông tin nhân viên", new BorderLayout(10, 10));

        JPanel fieldsPanel = new JPanel(new GridLayout(4, 4, 12, 10));
        fieldsPanel.setOpaque(false);

        txtMaNV = new JTextField();
        txtMaNV.setEditable(false);
        txtHoTen = new JTextField();
        txtTenDangNhap = new JTextField();
        txtMatKhau = new JPasswordField();
        txtMatKhau.putClientProperty("JTextField.placeholderText", "Nhập mật khẩu (>= 6 ký tự)");
        cboVaiTro = new JComboBox<>(new String[]{"ThuThu", "Admin"});
        txtSDT = new JTextField();
        txtEmail = new JTextField();
        lblTrangThaiBadge = new JLabel("Hoạt động", SwingConstants.CENTER);
        lblTrangThaiBadge.setOpaque(true);
        lblTrangThaiBadge.setFont(ThemeConfig.FONT_BODY_BOLD);
        lblTrangThaiBadge.setBorder(new EmptyBorder(4, 12, 4, 12));
        capNhatBadgeTrangThai(true, true);

        JPanel badgeWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 3));
        badgeWrapper.setOpaque(false);
        badgeWrapper.add(lblTrangThaiBadge);

        fieldsPanel.add(ThemeConfig.createFieldLabel("Mã NV:"));          fieldsPanel.add(txtMaNV);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Họ tên:"));         fieldsPanel.add(txtHoTen);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Tên đăng nhập:"));  fieldsPanel.add(txtTenDangNhap);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Mật khẩu:"));       fieldsPanel.add(txtMatKhau);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Vai trò:"));        fieldsPanel.add(cboVaiTro);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Số điện thoại:"));  fieldsPanel.add(txtSDT);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Email:"));          fieldsPanel.add(txtEmail);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Trạng thái:"));     fieldsPanel.add(badgeWrapper);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        buttonPanel.setOpaque(false);

        AnimatedButton btnThem = new AnimatedButton("Thêm mới", ThemeConfig.ACCENT_EMERALD);
        AnimatedButton btnSua = new AnimatedButton("Cập nhật", ThemeConfig.PRIMARY);
        AnimatedButton btnKhoa = new AnimatedButton("Khóa / Mở khóa", ThemeConfig.ACCENT_AMBER);
        AnimatedButton btnLamMoi = new AnimatedButton("Làm mới form", ThemeConfig.NEUTRAL);

        buttonPanel.add(btnThem);
        buttonPanel.add(btnSua);
        buttonPanel.add(btnKhoa);
        buttonPanel.add(btnLamMoi);

        formCard.getBodyContainer().add(fieldsPanel, BorderLayout.CENTER);
        formCard.getBodyContainer().add(buttonPanel, BorderLayout.SOUTH);

        // 2B. THẺ PHÂN CÔNG NHIỆM VỤ THỦ THƯ
        ElevatedCardPanel permCard = new ElevatedCardPanel("Phân công nhiệm vụ Thủ thư", new BorderLayout(8, 8));
        permCard.setAccentBarColor(ThemeConfig.PURPLE);

        JPanel permChecksPanel = new JPanel(new GridLayout(4, 1, 0, 6));
        permChecksPanel.setOpaque(false);

        chkQuyenThongKe = new JCheckBox("Thống kê & Tổng quan");
        chkQuyenSach = new JCheckBox("Quản lý Sách & Kho");
        chkQuyenDocGia = new JCheckBox("Quản lý Độc giả & Thẻ");
        chkQuyenMuonTra = new JCheckBox("Mượn / Trả & Đặt trước sách");
        for (JCheckBox chk : new JCheckBox[]{chkQuyenThongKe, chkQuyenSach, chkQuyenDocGia, chkQuyenMuonTra}) {
            chk.setOpaque(false);
            chk.setFont(ThemeConfig.FONT_BODY);
            chk.setForeground(ThemeConfig.TEXT_PRIMARY);
            permChecksPanel.add(chk);
        }

        JPanel permFooter = new JPanel(new BorderLayout(0, 8));
        permFooter.setOpaque(false);
        permFooter.setBorder(new EmptyBorder(4, 0, 0, 0));
        JLabel lblPermNote = new JLabel("Ghi chú: Admin mặc định có toàn quyền hệ thống.");
        lblPermNote.setFont(ThemeConfig.FONT_SMALL);
        lblPermNote.setForeground(ThemeConfig.TEXT_SECONDARY);
        btnLuuPhanQuyen = new AnimatedButton("Lưu phân quyền", ThemeConfig.PURPLE);
        JPanel permBtnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        permBtnRow.setOpaque(false);
        permBtnRow.add(btnLuuPhanQuyen);
        permFooter.add(lblPermNote, BorderLayout.NORTH);
        permFooter.add(permBtnRow, BorderLayout.SOUTH);

        permCard.getBodyContainer().add(permChecksPanel, BorderLayout.CENTER);
        permCard.getBodyContainer().add(permFooter, BorderLayout.SOUTH);

        JPanel topFormsPanel = new JPanel(new GridBagLayout());
        topFormsPanel.setOpaque(false);
        GridBagConstraints gbcForm = new GridBagConstraints();
        gbcForm.gridy = 0;
        gbcForm.fill = GridBagConstraints.BOTH;
        gbcForm.weighty = 1.0;

        gbcForm.gridx = 0;
        gbcForm.weightx = 0.64;
        gbcForm.insets = new Insets(0, 0, 0, 12);
        topFormsPanel.add(formCard, gbcForm);

        gbcForm.gridx = 1;
        gbcForm.weightx = 0.36;
        gbcForm.insets = new Insets(0, 0, 0, 0);
        topFormsPanel.add(permCard, gbcForm);

        // 3. BẢNG DANH SÁCH NHÂN VIÊN TRONG CARD 2.5D
        String[] columns = {"Mã NV", "Họ tên", "Tên đăng nhập", "Vai trò", "Nhiệm vụ được giao", "SĐT", "Email", "Trạng thái"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = StyledTableHelper.wrapTable(table);
        StyledTableHelper.applyStatusBadgeRenderer(table, 3, 7);
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        table.getColumnModel().getColumn(3).setPreferredWidth(95);
        table.getColumnModel().getColumn(4).setPreferredWidth(210);
        table.getColumnModel().getColumn(7).setPreferredWidth(105);

        ElevatedCardPanel tableCard = new ElevatedCardPanel("Danh sách nhân viên hệ thống");
        tableCard.getBodyContainer().add(scrollPane, BorderLayout.CENTER);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 12));
        centerPanel.setOpaque(false);
        centerPanel.add(topFormsPanel, BorderLayout.NORTH);
        centerPanel.add(tableCard, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);

        // 4. GẮN SỰ KIỆN
        cboVaiTro.addActionListener(e -> syncPermissionControlsByRole());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.convertRowIndexToModel(table.getSelectedRow());
                txtMaNV.setText(tableModel.getValueAt(row, 0).toString());
                txtHoTen.setText(tableModel.getValueAt(row, 1).toString());
                txtTenDangNhap.setText(tableModel.getValueAt(row, 2).toString());
                txtTenDangNhap.setEditable(false);
                txtMatKhau.setText("");
                txtMatKhau.putClientProperty("JTextField.placeholderText", "Để trống nếu giữ nguyên mật khẩu");
                String vaiTro = tableModel.getValueAt(row, 3).toString();
                cboVaiTro.setSelectedItem(vaiTro);
                txtSDT.setText(tableModel.getValueAt(row, 5) != null ? tableModel.getValueAt(row, 5).toString() : "");
                txtEmail.setText(tableModel.getValueAt(row, 6) != null ? tableModel.getValueAt(row, 6).toString() : "");
                capNhatBadgeTrangThai("Hoạt động".equals(tableModel.getValueAt(row, 7).toString()), false);

                NhanVienDTO selectedNv = (row >= 0 && row < currentList.size()) ? currentList.get(row) : null;
                applyPermissionsToCheckboxes(selectedNv);
            }
        });

        btnThem.addActionListener(e -> xuLyThem());
        btnSua.addActionListener(e -> xuLySua());
        btnKhoa.addActionListener(e -> xuLyKhoaMo());
        btnLuuPhanQuyen.addActionListener(e -> xuLyLuuPhanQuyen());
        btnLamMoi.addActionListener(e -> clearForm());
        btnTim.addActionListener(e -> loadData(nhanVienBUS.search(txtTimKiem.getText())));
        btnTaiLai.addActionListener(e -> {
            txtTimKiem.setText("");
            loadData(nhanVienBUS.getAll());
        });
    }

    private void capNhatBadgeTrangThai(boolean hoatDong, boolean isNewMode) {
        this.selectedTrangThai = hoatDong;
        if (lblTrangThaiBadge == null) return;
        if (hoatDong || isNewMode) {
            lblTrangThaiBadge.setText("Hoạt động");
            lblTrangThaiBadge.setBackground(ThemeConfig.BADGE_GREEN_BG);
            lblTrangThaiBadge.setForeground(ThemeConfig.BADGE_GREEN_FG);
            lblTrangThaiBadge.setToolTipText(isNewMode ? "Mặc định Hoạt động khi tạo nhân viên mới" : null);
        } else {
            lblTrangThaiBadge.setText("Đã khóa");
            lblTrangThaiBadge.setBackground(ThemeConfig.BADGE_RED_BG);
            lblTrangThaiBadge.setForeground(ThemeConfig.BADGE_RED_FG);
            lblTrangThaiBadge.setToolTipText(null);
        }
        lblTrangThaiBadge.revalidate();
        lblTrangThaiBadge.repaint();
    }

    public void refreshData() {
        txtTimKiem.setText("");
        loadData(nhanVienBUS.getAll());
    }

    private void loadData(List<NhanVienDTO> list) {
        this.currentList = list != null ? list : new ArrayList<>();
        tableModel.setRowCount(0);
        for (NhanVienDTO nv : this.currentList) {
            tableModel.addRow(new Object[]{
                    nv.getMaNV(),
                    nv.getHoTen(),
                    nv.getTenDangNhap(),
                    nv.getVaiTro(),
                    nv.getQuyenHanDisplay(),
                    nv.getSoDienThoai(),
                    nv.getEmail(),
                    nv.isTrangThai() ? "Hoạt động" : "Đã khóa"
            });
        }
    }

    private void syncPermissionControlsByRole() {
        boolean isAdminRole = cboVaiTro.getSelectedItem() != null
                && "Admin".equalsIgnoreCase(cboVaiTro.getSelectedItem().toString());
        if (isAdminRole) {
            chkQuyenThongKe.setSelected(true);
            chkQuyenSach.setSelected(true);
            chkQuyenDocGia.setSelected(true);
            chkQuyenMuonTra.setSelected(true);
        }
        for (JCheckBox chk : new JCheckBox[]{chkQuyenThongKe, chkQuyenSach, chkQuyenDocGia, chkQuyenMuonTra}) {
            chk.setEnabled(!isAdminRole);
        }
        if (btnLuuPhanQuyen != null) {
            btnLuuPhanQuyen.setEnabled(!isAdminRole);
        }
    }

    private void applyPermissionsToCheckboxes(NhanVienDTO nv) {
        if (nv == null) {
            syncPermissionControlsByRole();
            return;
        }
        if (nv.isAdmin()) {
            syncPermissionControlsByRole();
            return;
        }
        chkQuyenThongKe.setSelected(nv.hasPermission(NhanVienDTO.PERM_THONG_KE));
        chkQuyenSach.setSelected(nv.hasPermission(NhanVienDTO.PERM_QUAN_LY_SACH));
        chkQuyenDocGia.setSelected(nv.hasPermission(NhanVienDTO.PERM_QUAN_LY_DOC_GIA));
        chkQuyenMuonTra.setSelected(nv.hasPermission(NhanVienDTO.PERM_MUON_TRA));
        for (JCheckBox chk : new JCheckBox[]{chkQuyenThongKe, chkQuyenSach, chkQuyenDocGia, chkQuyenMuonTra}) {
            chk.setEnabled(true);
        }
        if (btnLuuPhanQuyen != null) {
            btnLuuPhanQuyen.setEnabled(true);
        }
    }

    private String buildQuyenHanFromCheckboxes() {
        boolean isAdminRole = cboVaiTro.getSelectedItem() != null
                && "Admin".equalsIgnoreCase(cboVaiTro.getSelectedItem().toString());
        if (isAdminRole) {
            return "ALL";
        }
        List<String> selected = new ArrayList<>();
        if (chkQuyenThongKe.isSelected()) selected.add(NhanVienDTO.PERM_THONG_KE);
        if (chkQuyenSach.isSelected()) selected.add(NhanVienDTO.PERM_QUAN_LY_SACH);
        if (chkQuyenDocGia.isSelected()) selected.add(NhanVienDTO.PERM_QUAN_LY_DOC_GIA);
        if (chkQuyenMuonTra.isSelected()) selected.add(NhanVienDTO.PERM_MUON_TRA);
        return String.join(",", selected);
    }

    private void xuLyLuuPhanQuyen() {
        if (txtMaNV.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một nhân viên Thủ thư trong bảng để lưu phân quyền!");
            return;
        }
        int maNV = Integer.parseInt(txtMaNV.getText().trim());
        String quyenMoi = buildQuyenHanFromCheckboxes();
        String msg = nhanVienBUS.updateQuyenHan(maNV, quyenMoi);
        if ("OK".equals(msg)) {
            JOptionPane.showMessageDialog(this, "Đã lưu phân công nhiệm vụ cho nhân viên và ghi nhật ký!");
            loadData(nhanVienBUS.getAll());
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, msg, "Không thể lưu phân quyền", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void xuLyThem() {
        NhanVienDTO nv = new NhanVienDTO(
                0,
                txtHoTen.getText().trim(),
                txtTenDangNhap.getText().trim(),
                new String(txtMatKhau.getPassword()),
                cboVaiTro.getSelectedItem().toString(),
                txtSDT.getText().trim(),
                txtEmail.getText().trim(),
                true,
                buildQuyenHanFromCheckboxes()
        );
        String msg = nhanVienBUS.addNhanVien(nv);
        if ("OK".equals(msg)) {
            JOptionPane.showMessageDialog(this, "Thêm nhân viên thành công!");
            loadData(nhanVienBUS.getAll());
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, msg, "Lỗi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void xuLySua() {
        if (txtMaNV.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một nhân viên trong bảng để cập nhật!");
            return;
        }
        NhanVienDTO nv = new NhanVienDTO(
                Integer.parseInt(txtMaNV.getText()),
                txtHoTen.getText().trim(),
                txtTenDangNhap.getText().trim(),
                new String(txtMatKhau.getPassword()),
                cboVaiTro.getSelectedItem().toString(),
                txtSDT.getText().trim(),
                txtEmail.getText().trim(),
                selectedTrangThai,
                buildQuyenHanFromCheckboxes()
        );
        String msg = nhanVienBUS.updateNhanVien(nv);
        if ("OK".equals(msg)) {
            JOptionPane.showMessageDialog(this, "Cập nhật thông tin thành công!");
            loadData(nhanVienBUS.getAll());
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, msg, "Lỗi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void xuLyKhoaMo() {
        if (txtMaNV.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một nhân viên trong bảng!");
            return;
        }
        int maNV = Integer.parseInt(txtMaNV.getText());
        boolean trangThaiMoi = !selectedTrangThai;
        String actionText = trangThaiMoi ? "MỞ KHÓA" : "KHÓA";

        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn " + actionText + " tài khoản này?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            String msg = nhanVienBUS.toggleTrangThai(maNV, trangThaiMoi);
            if ("OK".equals(msg)) {
                JOptionPane.showMessageDialog(this, "Đã " + actionText.toLowerCase() + " tài khoản thành công!");
                loadData(nhanVienBUS.getAll());
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, msg, "Không thể thực hiện", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void clearForm() {
        txtMaNV.setText("");
        txtHoTen.setText("");
        txtTenDangNhap.setText("");
        txtTenDangNhap.setEditable(true);
        txtMatKhau.setText("");
        txtMatKhau.putClientProperty("JTextField.placeholderText", "Nhập mật khẩu (>= 6 ký tự)");
        cboVaiTro.setSelectedIndex(0);
        txtSDT.setText("");
        txtEmail.setText("");
        capNhatBadgeTrangThai(true, true);
        for (JCheckBox chk : new JCheckBox[]{chkQuyenThongKe, chkQuyenSach, chkQuyenDocGia, chkQuyenMuonTra}) {
            chk.setSelected(false);
            chk.setEnabled(true);
        }
        if (btnLuuPhanQuyen != null) {
            btnLuuPhanQuyen.setEnabled(true);
        }
        table.clearSelection();
    }
}
