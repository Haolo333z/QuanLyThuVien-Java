package gui;

import bus.SachBUS;
import dto.LichSuKhoDTO;
import dto.SachDTO;
import dto.TheLoaiDTO;
import gui.components.AnimatedButton;
import gui.components.ElevatedCardPanel;
import gui.components.StyledTableHelper;
import utils.Session;
import utils.ThemeConfig;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class SachPanel extends JPanel {
    private SachBUS sachBUS = new SachBUS();

    private JTextField txtMaSach, txtTenSach, txtTacGia, txtNXB, txtNamXB, txtISBN, txtSoLuongTong, txtSoLuongCon, txtViTriKe, txtTimKiem;
    private JComboBox<TheLoaiDTO> cboTheLoai, cboLocTheLoai;
    private JComboBox<String> cboTinhTrang;
    private JLabel lblTrangThaiBadge;
    private boolean selectedTrangThai = true;
    private AnimatedButton btnThanhLy;
    private JTable table;
    private DefaultTableModel tableModel;
    private List<SachDTO> currentList;

    public SachPanel() {
        initUI();
        loadTheLoai();
        loadData(sachBUS.getAllSach());
    }

    private void initUI() {
        setLayout(new BorderLayout(12, 12));
        ThemeConfig.stylePanelRoot(this);

        // 1. HEADER & TÌM KIẾM NHIỀU TIÊU CHÍ
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        topPanel.setOpaque(false);

        JLabel lblTitle = ThemeConfig.createPageTitle("QUẢN LÝ SÁCH & THỂ LOẠI");

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);
        cboLocTheLoai = new JComboBox<>();
        txtTimKiem = new JTextField(18);
        txtTimKiem.putClientProperty("JTextField.placeholderText", "Tên sách, tác giả, ISBN...");
        AnimatedButton btnTim = new AnimatedButton("Tìm kiếm", ThemeConfig.PRIMARY);
        AnimatedButton btnTaiLai = new AnimatedButton("Tải lại", ThemeConfig.NEUTRAL);
        searchPanel.add(ThemeConfig.createFieldLabel("Thể loại:"));
        searchPanel.add(cboLocTheLoai);
        searchPanel.add(txtTimKiem);
        searchPanel.add(btnTim);
        searchPanel.add(btnTaiLai);

        topPanel.add(lblTitle, BorderLayout.WEST);
        topPanel.add(searchPanel, BorderLayout.EAST);

        // 2. FORM NHẬP THÔNG TIN SÁCH TRONG CARD 2.5D
        ElevatedCardPanel formCard = new ElevatedCardPanel("Thông tin đầu sách", new BorderLayout(10, 10));

        JPanel fieldsPanel = new JPanel(new GridLayout(6, 4, 12, 8));
        fieldsPanel.setOpaque(false);

        txtMaSach = new JTextField(); txtMaSach.setEditable(false);
        txtTenSach = new JTextField();
        cboTheLoai = new JComboBox<>();
        txtTacGia = new JTextField();
        txtNXB = new JTextField();
        txtNamXB = new JTextField("2024");
        txtISBN = new JTextField();
        txtSoLuongTong = new JTextField("1");
        txtSoLuongTong.setToolTipText("Nhập số lượng khởi tạo (> 0) khi thêm đầu sách mới");
        txtSoLuongCon = new JTextField("1");
        txtSoLuongCon.setEditable(false);
        txtSoLuongCon.setToolTipText("Tự động bằng Số lượng tổng khi thêm mới; chỉ thay đổi qua Nhập kho / Thanh lý / Mượn trả");
        txtSoLuongTong.getDocument().addDocumentListener(new DocumentListener() {
            private void syncSoLuongCon() {
                if (txtMaSach.getText().trim().isEmpty()) {
                    txtSoLuongCon.setText(txtSoLuongTong.getText().trim());
                }
            }
            @Override public void insertUpdate(DocumentEvent e) { syncSoLuongCon(); }
            @Override public void removeUpdate(DocumentEvent e) { syncSoLuongCon(); }
            @Override public void changedUpdate(DocumentEvent e) { syncSoLuongCon(); }
        });
        txtViTriKe = new JTextField();
        cboTinhTrang = new JComboBox<>(new String[]{"Bình thường", "Cần kiểm tra", "Thanh lý"});
        lblTrangThaiBadge = new JLabel("Lưu hành (mặc định)", SwingConstants.CENTER);
        lblTrangThaiBadge.setOpaque(true);
        lblTrangThaiBadge.setFont(ThemeConfig.FONT_BODY_BOLD);
        lblTrangThaiBadge.setBorder(new EmptyBorder(4, 10, 4, 10));
        capNhatBadgeTrangThai(true, true);

        JPanel badgeWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
        badgeWrapper.setOpaque(false);
        badgeWrapper.add(lblTrangThaiBadge);

        fieldsPanel.add(ThemeConfig.createFieldLabel("Mã sách:"));          fieldsPanel.add(txtMaSach);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Tên sách (*):"));     fieldsPanel.add(txtTenSach);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Thể loại (*):"));     fieldsPanel.add(cboTheLoai);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Tác giả (*):"));      fieldsPanel.add(txtTacGia);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Nhà xuất bản:"));     fieldsPanel.add(txtNXB);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Năm xuất bản:"));     fieldsPanel.add(txtNamXB);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Mã ISBN:"));          fieldsPanel.add(txtISBN);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Vị trí kệ:"));        fieldsPanel.add(txtViTriKe);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Số lượng tổng:"));    fieldsPanel.add(txtSoLuongTong);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Số lượng còn lại:")); fieldsPanel.add(txtSoLuongCon);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Tình trạng sách:"));  fieldsPanel.add(cboTinhTrang);
        fieldsPanel.add(ThemeConfig.createFieldLabel("Trạng thái:"));       fieldsPanel.add(badgeWrapper);

        // Các nút thao tác dùng Wrap-friendly FlowLayout để không bao giờ cắt chữ
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        buttonPanel.setOpaque(false);

        AnimatedButton btnThemTheLoai = new AnimatedButton("+ Thêm thể loại", ThemeConfig.INFO);
        AnimatedButton btnThem = new AnimatedButton("Thêm sách", ThemeConfig.ACCENT_EMERALD);
        AnimatedButton btnSua = new AnimatedButton("Cập nhật", ThemeConfig.PRIMARY);
        AnimatedButton btnNhapKho = new AnimatedButton("+ Nhập thêm kho", ThemeConfig.ACCENT_EMERALD);
        btnThanhLy = new AnimatedButton("Thanh lý sách", ThemeConfig.DANGER);
        AnimatedButton btnLichSuKho = new AnimatedButton("Lịch sử kho", ThemeConfig.PURPLE);
        AnimatedButton btnXoaMem = new AnimatedButton("Ẩn / Hiện sách", ThemeConfig.ACCENT_AMBER);
        AnimatedButton btnLamMoi = new AnimatedButton("Làm mới", ThemeConfig.NEUTRAL);

        buttonPanel.add(btnThemTheLoai);
        buttonPanel.add(btnThem);
        buttonPanel.add(btnSua);
        buttonPanel.add(btnNhapKho);
        buttonPanel.add(btnThanhLy);
        buttonPanel.add(btnLichSuKho);
        buttonPanel.add(btnXoaMem);
        buttonPanel.add(btnLamMoi);

        formCard.getBodyContainer().add(fieldsPanel, BorderLayout.CENTER);
        formCard.getBodyContainer().add(buttonPanel, BorderLayout.SOUTH);

        // 3. BẢNG DANH SÁCH SÁCH TRONG CARD 2.5D
        String[] columns = {
                "Mã", "Tên sách", "Thể loại", "Tác giả", "NXB", "Năm XB",
                "ISBN", "Tổng", "Còn lại", "Đã thanh lý", "Tình trạng", "Vị trí kệ", "Trạng thái"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = StyledTableHelper.wrapTable(table);
        StyledTableHelper.applyStatusBadgeRenderer(table, 10, 12);

        ElevatedCardPanel tableCard = new ElevatedCardPanel("Danh sách đầu sách trong kho");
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
                txtMaSach.setText(val(r, 0));
                txtTenSach.setText(val(r, 1));
                selectTheLoaiByName(val(r, 2));
                txtTacGia.setText(val(r, 3));
                txtNXB.setText(val(r, 4));
                txtNamXB.setText(val(r, 5));
                txtISBN.setText(val(r, 6));
                txtSoLuongTong.setText(val(r, 7));
                txtSoLuongTong.setEditable(false);
                txtSoLuongTong.setToolTipText("Không sửa tay số lượng khi cập nhật đầu sách");
                txtSoLuongCon.setText(val(r, 8));
                txtSoLuongCon.setEditable(false);
                txtSoLuongCon.setToolTipText("Không sửa tay số lượng khi cập nhật; dùng nút Thanh lý sách");
                selectTinhTrang(val(r, 10));
                txtViTriKe.setText(val(r, 11));
                capNhatBadgeTrangThai("Lưu hành".equals(val(r, 12)), false);
            }
        });

        btnThemTheLoai.addActionListener(e -> xuLyThemTheLoai());
        btnThem.addActionListener(e -> xuLyThemSach());
        btnSua.addActionListener(e -> xuLySuaSach());
        btnNhapKho.addActionListener(e -> xuLyNhapThemKho());
        btnThanhLy.addActionListener(e -> xuLyThanhLySach());
        btnLichSuKho.addActionListener(e -> xuLyXemLichSuKho());
        btnXoaMem.addActionListener(e -> xuLyAnHien());
        btnLamMoi.addActionListener(e -> clearForm());
        btnTim.addActionListener(e -> xuLyTimKiem());
        btnTaiLai.addActionListener(e -> refreshData());
        applyPermissions();
    }

    public void applyPermissions() {
        if (btnThanhLy != null) {
            boolean isAdmin = Session.isAdmin();
            btnThanhLy.setVisible(isAdmin);
            btnThanhLy.setEnabled(isAdmin);
        }
    }

    public void refreshData() {
        applyPermissions();
        txtTimKiem.setText("");
        loadTheLoai();
        if (cboLocTheLoai.getItemCount() > 0) {
            cboLocTheLoai.setSelectedIndex(0);
        }
        loadData(sachBUS.getAllSach());
    }

    private void loadTheLoai() {
        cboTheLoai.removeAllItems();
        cboLocTheLoai.removeAllItems();
        cboLocTheLoai.addItem(new TheLoaiDTO(0, "-- Tất cả thể loại --", ""));
        for (TheLoaiDTO tl : sachBUS.getAllTheLoai()) {
            cboTheLoai.addItem(tl);
            cboLocTheLoai.addItem(tl);
        }
    }

    private void selectTheLoaiByName(String tenTL) {
        for (int i = 0; i < cboTheLoai.getItemCount(); i++) {
            if (cboTheLoai.getItemAt(i).getTenTheLoai().equals(tenTL)) {
                cboTheLoai.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectTinhTrang(String tinhTrang) {
        if (tinhTrang == null || tinhTrang.trim().isEmpty()) {
            cboTinhTrang.setSelectedItem("Bình thường");
            return;
        }
        for (int i = 0; i < cboTinhTrang.getItemCount(); i++) {
            if (cboTinhTrang.getItemAt(i).equalsIgnoreCase(tinhTrang.trim())) {
                cboTinhTrang.setSelectedIndex(i);
                return;
            }
        }
        cboTinhTrang.setSelectedItem("Bình thường");
    }

    private String val(int row, int col) {
        Object o = tableModel.getValueAt(row, col);
        return o != null ? o.toString() : "";
    }

    private void loadData(List<SachDTO> list) {
        this.currentList = list;
        tableModel.setRowCount(0);
        for (SachDTO s : list) {
            tableModel.addRow(new Object[]{
                    s.getMaSach(),
                    s.getTenSach(),
                    s.getTenTheLoai(),
                    s.getTacGia(),
                    s.getNhaXuatBan(),
                    s.getNamXuatBan(),
                    s.getIsbn(),
                    s.getSoLuongTong(),
                    s.getSoLuongConLai(),
                    s.getSoLuongThanhLy(),
                    s.getTinhTrangSach(),
                    s.getViTriKe(),
                    s.isTrangThai() ? "Lưu hành" : "Đã ẩn"
            });
        }
    }

    private void xuLyThemTheLoai() {
        String ten = JOptionPane.showInputDialog(this, "Nhập tên thể loại mới:", "Thêm thể loại", JOptionPane.PLAIN_MESSAGE);
        if (ten != null) {
            String msg = sachBUS.addTheLoai(ten, "");
            if ("OK".equals(msg)) {
                JOptionPane.showMessageDialog(this, "Thêm thể loại thành công!");
                loadTheLoai();
            } else {
                JOptionPane.showMessageDialog(this, msg, "Lỗi", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private SachDTO buildSachFromForm(int maSach) {
        TheLoaiDTO tl = (TheLoaiDTO) cboTheLoai.getSelectedItem();
        String tinhTrang = cboTinhTrang.getSelectedItem() != null
                ? cboTinhTrang.getSelectedItem().toString()
                : "Bình thường";
        int soLuongTong = Integer.parseInt(txtSoLuongTong.getText().trim());
        int soLuongCon = (maSach == 0) ? soLuongTong : Integer.parseInt(txtSoLuongCon.getText().trim());
        int soLuongThanhLy = 0;
        if (maSach > 0 && currentList != null) {
            for (SachDTO item : currentList) {
                if (item.getMaSach() == maSach) {
                    soLuongTong = item.getSoLuongTong();
                    soLuongCon = item.getSoLuongConLai();
                    soLuongThanhLy = item.getSoLuongThanhLy();
                    break;
                }
            }
        }
        return new SachDTO(
                maSach,
                tl != null ? tl.getMaTheLoai() : 1,
                tl != null ? tl.getTenTheLoai() : "",
                txtTenSach.getText().trim(),
                txtTacGia.getText().trim(),
                txtNXB.getText().trim(),
                Integer.parseInt(txtNamXB.getText().trim()),
                txtISBN.getText().trim(),
                soLuongTong,
                soLuongCon,
                txtViTriKe.getText().trim(),
                maSach == 0 ? true : selectedTrangThai,
                tinhTrang,
                soLuongThanhLy
        );
    }

    private void capNhatBadgeTrangThai(boolean luuHanh, boolean isNewMode) {
        this.selectedTrangThai = luuHanh;
        if (lblTrangThaiBadge == null) return;
        if (isNewMode) {
            lblTrangThaiBadge.setText("Lưu hành (mặc định)");
            lblTrangThaiBadge.setBackground(ThemeConfig.BADGE_GREEN_BG);
            lblTrangThaiBadge.setForeground(ThemeConfig.BADGE_GREEN_FG);
        } else if (luuHanh) {
            lblTrangThaiBadge.setText("Lưu hành");
            lblTrangThaiBadge.setBackground(ThemeConfig.BADGE_GREEN_BG);
            lblTrangThaiBadge.setForeground(ThemeConfig.BADGE_GREEN_FG);
        } else {
            lblTrangThaiBadge.setText("Đã ẩn");
            lblTrangThaiBadge.setBackground(ThemeConfig.BADGE_RED_BG);
            lblTrangThaiBadge.setForeground(ThemeConfig.BADGE_RED_FG);
        }
    }

    private void xuLyThemSach() {
        try {
            SachDTO s = buildSachFromForm(0);
            String msg = sachBUS.addSach(s);
            if ("OK".equals(msg)) {
                JOptionPane.showMessageDialog(this, "Thêm sách mới thành công!");
                loadData(sachBUS.getAllSach());
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, msg, "Lỗi", JOptionPane.WARNING_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Năm xuất bản và Số lượng phải là số nguyên!", "Sai định dạng", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void xuLySuaSach() {
        if (txtMaSach.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một cuốn sách trong bảng để cập nhật!");
            return;
        }
        try {
            SachDTO s = buildSachFromForm(Integer.parseInt(txtMaSach.getText()));
            String msg = sachBUS.updateSach(s);
            if ("OK".equals(msg)) {
                JOptionPane.showMessageDialog(this, "Cập nhật thông tin sách thành công!");
                loadData(sachBUS.getAllSach());
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, msg, "Lỗi", JOptionPane.WARNING_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Năm xuất bản và Số lượng phải là số nguyên!", "Sai định dạng", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void xuLyNhapThemKho() {
        if (txtMaSach.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một đầu sách trong bảng để nhập thêm kho!");
            return;
        }
        int maSach = Integer.parseInt(txtMaSach.getText());
        String tenSach = txtTenSach.getText().trim();

        JTextField txtSoLuong = new JTextField("1");
        JTextField txtGhiChu = new JTextField("Nhập bổ sung đợt mới");
        JPanel form = new JPanel(new GridLayout(3, 2, 10, 8));
        form.setPreferredSize(new Dimension(380, 95));
        form.add(new JLabel("Đầu sách:"));
        form.add(new JLabel(tenSach));
        form.add(new JLabel("Số lượng nhập thêm (*):"));
        form.add(txtSoLuong);
        form.add(new JLabel("Ghi chú / Nguồn nhập:"));
        form.add(txtGhiChu);

        int opt = JOptionPane.showConfirmDialog(this, form, "Nhập thêm sách vào kho",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opt != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            int slThem = Integer.parseInt(txtSoLuong.getText().trim());
            if (slThem <= 0) {
                JOptionPane.showMessageDialog(this, "Số lượng nhập thêm phải lớn hơn 0!", "Số lượng không hợp lệ", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Xác nhận nhập thêm " + slThem + " cuốn cho đầu sách [" + tenSach + "]?",
                    "Xác nhận nhập kho",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                String msg = sachBUS.nhapThemSach(maSach, slThem, txtGhiChu.getText());
                if ("OK".equals(msg)) {
                    JOptionPane.showMessageDialog(this, "Đã nhập thêm " + slThem + " cuốn vào kho và ghi nhật ký!");
                    loadData(sachBUS.getAllSach());
                    clearForm();
                } else {
                    JOptionPane.showMessageDialog(this, msg, "Không thể nhập kho", JOptionPane.WARNING_MESSAGE);
                }
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Số lượng nhập thêm phải là số nguyên!", "Sai định dạng", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void xuLyThanhLySach() {
        if (txtMaSach.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một đầu sách trong bảng để thanh lý!");
            return;
        }
        int maSach = Integer.parseInt(txtMaSach.getText());
        String tenSach = txtTenSach.getText().trim();
        int conLaiHienTai = 0;
        try {
            conLaiHienTai = Integer.parseInt(txtSoLuongCon.getText().trim());
        } catch (NumberFormatException ignored) {
        }

        if (conLaiHienTai <= 0) {
            JOptionPane.showMessageDialog(this, "Đầu sách này không còn số lượng tồn kho để thanh lý!", "Không thể thanh lý", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField txtSl = new JTextField("1");
        JTextField txtLyDo = new JTextField("Sách cũ/hư hỏng, thanh lý khỏi kho");
        JPanel form = new JPanel(new GridLayout(3, 2, 10, 8));
        form.setPreferredSize(new Dimension(380, 95));
        form.add(new JLabel("Đầu sách (Còn " + conLaiHienTai + "):"));
        form.add(new JLabel(tenSach));
        form.add(new JLabel("Số lượng thanh lý (*):"));
        form.add(txtSl);
        form.add(new JLabel("Lý do thanh lý:"));
        form.add(txtLyDo);

        int opt = JOptionPane.showConfirmDialog(this, form, "Thanh lý sách",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opt != JOptionPane.OK_OPTION) return;

        try {
            int slThanhLy = Integer.parseInt(txtSl.getText().trim());
            if (slThanhLy <= 0) {
                JOptionPane.showMessageDialog(this, "Số lượng thanh lý phải lớn hơn 0!", "Số lượng không hợp lệ", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Xác nhận thanh lý " + slThanhLy + " cuốn của đầu sách [" + tenSach + "]?",
                    "Xác nhận thanh lý",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                String msg = sachBUS.thanhLySach(maSach, slThanhLy, "Thanh lý", txtLyDo.getText());
                if ("OK".equals(msg)) {
                    JOptionPane.showMessageDialog(this, "Đã ghi nhận thanh lý " + slThanhLy + " cuốn!");
                    loadData(sachBUS.getAllSach());
                    clearForm();
                } else {
                    JOptionPane.showMessageDialog(this, msg, "Không thể thanh lý", JOptionPane.WARNING_MESSAGE);
                }
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Số lượng thanh lý phải là số nguyên!", "Sai định dạng", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void xuLyXemLichSuKho() {
        Window parent = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(parent, "Nhật ký Biến động Kho sách", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(880, 480);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));
        ((JComponent) dialog.getContentPane()).setBorder(new EmptyBorder(10, 12, 12, 12));
        dialog.getContentPane().setBackground(ThemeConfig.BG_MAIN);

        int selectedMaSach = 0;
        if (!txtMaSach.getText().trim().isEmpty()) {
            try {
                selectedMaSach = Integer.parseInt(txtMaSach.getText().trim());
            } catch (NumberFormatException ignored) {
            }
        }
        final int currentMaSach = selectedMaSach;

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filterPanel.setOpaque(false);

        JComboBox<String> cboPhamVi = new JComboBox<>(
                currentMaSach > 0
                        ? new String[]{"Chỉ đầu sách đang chọn (Mã " + currentMaSach + ")", "Tất cả đầu sách"}
                        : new String[]{"Tất cả đầu sách"}
        );
        JComboBox<String> cboLoai = new JComboBox<>(new String[]{"Tất cả", "Khởi tạo", "Nhập thêm", "Thanh lý", "Mất sách"});
        AnimatedButton btnLoc = new AnimatedButton("Lọc nhật ký", ThemeConfig.PRIMARY);

        filterPanel.add(ThemeConfig.createFieldLabel("Phạm vi:"));
        filterPanel.add(cboPhamVi);
        filterPanel.add(ThemeConfig.createFieldLabel("Loại biến động:"));
        filterPanel.add(cboLoai);
        filterPanel.add(btnLoc);

        DefaultTableModel logModel = new DefaultTableModel(
                new String[]{"Mã LS", "Mã sách", "Tên sách", "Biến động", "Số lượng", "Nhân viên", "Ghi chú", "Thời gian"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblLog = new JTable(logModel);
        JScrollPane spLog = StyledTableHelper.wrapTable(tblLog);
        StyledTableHelper.applyStatusBadgeRenderer(tblLog, 3);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        Runnable loadLogs = () -> {
            int maFilter = (currentMaSach > 0 && cboPhamVi.getSelectedIndex() == 0) ? currentMaSach : 0;
            String loaiFilter = cboLoai.getSelectedItem() != null ? cboLoai.getSelectedItem().toString() : "Tất cả";
            logModel.setRowCount(0);
            for (LichSuKhoDTO ls : sachBUS.getLichSuKho(maFilter, loaiFilter)) {
                logModel.addRow(new Object[]{
                        ls.getMaLichSu(),
                        ls.getMaSach(),
                        ls.getTenSach(),
                        ls.getLoaiBienDong(),
                        ls.getSoLuong(),
                        ls.getTenNV(),
                        ls.getGhiChu() != null ? ls.getGhiChu() : "",
                        ls.getNgayThucHien() != null ? ls.getNgayThucHien().format(fmt) : ""
                });
            }
        };

        btnLoc.addActionListener(e -> loadLogs.run());
        cboPhamVi.addActionListener(e -> loadLogs.run());
        cboLoai.addActionListener(e -> loadLogs.run());

        loadLogs.run();

        ElevatedCardPanel logCard = new ElevatedCardPanel("Biến động nhập / thanh lý / mất sách");
        logCard.getBodyContainer().add(filterPanel, BorderLayout.NORTH);
        logCard.getBodyContainer().add(spLog, BorderLayout.CENTER);

        dialog.add(logCard, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private void xuLyAnHien() {
        if (txtMaSach.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sách trong bảng!");
            return;
        }
        int maSach = Integer.parseInt(txtMaSach.getText());
        boolean trangThaiMoi = !selectedTrangThai;
        String actionText = trangThaiMoi ? "HIỆN LẠI" : "ẨN (XÓA MỀM)";
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn " + actionText + " cuốn sách này?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && sachBUS.toggleTrangThai(maSach, trangThaiMoi)) {
            JOptionPane.showMessageDialog(this, "Đã cập nhật trạng thái sách!");
            loadData(sachBUS.getAllSach());
            clearForm();
        }
    }

    private void xuLyTimKiem() {
        TheLoaiDTO selected = (TheLoaiDTO) cboLocTheLoai.getSelectedItem();
        int maTL = selected != null ? selected.getMaTheLoai() : 0;
        loadData(sachBUS.searchSach(txtTimKiem.getText(), maTL));
    }

    private void clearForm() {
        txtMaSach.setText("");
        txtTenSach.setText("");
        if (cboTheLoai.getItemCount() > 0) cboTheLoai.setSelectedIndex(0);
        txtTacGia.setText("");
        txtNXB.setText("");
        txtNamXB.setText("2024");
        txtISBN.setText("");
        txtSoLuongTong.setText("1");
        txtSoLuongTong.setEditable(true);
        txtSoLuongTong.setToolTipText("Nhập số lượng khởi tạo (> 0) khi thêm đầu sách mới");
        txtSoLuongCon.setText("1");
        txtSoLuongCon.setEditable(false);
        txtSoLuongCon.setToolTipText("Tự động bằng Số lượng tổng khi thêm mới; chỉ thay đổi qua Nhập kho / Thanh lý / Mượn trả");
        cboTinhTrang.setSelectedItem("Bình thường");
        txtViTriKe.setText("");
        capNhatBadgeTrangThai(true, true);
        table.clearSelection();
    }
}
