package gui;

import bus.DatTruocBUS;
import bus.DocGiaBUS;
import bus.MuonTraBUS;
import bus.SachBUS;
import dto.ChiTietPhieuMuonDTO;
import dto.DatTruocDTO;
import dto.DocGiaDTO;
import dto.NhanVienDTO;
import dto.PhieuMuonDTO;
import dto.QuyDinhDTO;
import dto.SachDTO;
import gui.components.AnimatedButton;
import gui.components.ElevatedCardPanel;
import gui.components.MotionTabbedPane;
import gui.components.StyledTableHelper;
import utils.PrintExportUtil;
import utils.Session;
import utils.ThemeConfig;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class MuonTraPanel extends JPanel {
    private MuonTraBUS muonTraBUS = new MuonTraBUS();
    private DocGiaBUS docGiaBUS = new DocGiaBUS();
    private SachBUS sachBUS = new SachBUS();
    private DatTruocBUS datTruocBUS = new DatTruocBUS();

    // Tab 1: Lập phiếu mượn
    private JComboBox<String> cboDocGia, cboSach;
    private List<DocGiaDTO> listDocGia = new ArrayList<>();
    private List<SachDTO> listSach = new ArrayList<>();
    private JSpinner spnSoLuong;
    private JTextField txtHanTra;
    private JLabel lblGioSummary;
    private DefaultTableModel gioMuonModel;
    private List<ChiTietPhieuMuonDTO> gioMuon = new ArrayList<>();

    // Tab 2: Trả sách & Gia hạn
    private JTable tblPhieuMuon, tblChiTietTra;
    private DefaultTableModel phieuModel, chiTietModel;
    private List<PhieuMuonDTO> listPhieuDangMuon = new ArrayList<>();
    private List<ChiTietPhieuMuonDTO> listChiTietHienTai = new ArrayList<>();
    private ElevatedCardPanel spCTCard;
    private JLabel lblDuKienPhat;

    // Tab 3: Lịch sử Mượn - Trả
    private JTextField txtTimLichSu;
    private JComboBox<String> cboLocTrangThai;
    private JTable tblLichSu, tblChiTietLichSu;
    private DefaultTableModel lichSuModel, chiTietLichSuModel;

    // Tab 4: Đặt trước sách
    private JComboBox<String> cboDocGiaDat, cboSachDat, cboLocDatTruoc;
    private JTextField txtGhiChuDat, txtTimDatTruoc;
    private JTable tblDatTruoc;
    private DefaultTableModel datTruocModel;

    public MuonTraPanel() {
        setLayout(new BorderLayout(10, 12));
        ThemeConfig.stylePanelRoot(this);

        JLabel lblTitle = ThemeConfig.createPageTitle("QUẢN LÝ MƯỢN / TRẢ SÁCH");
        add(lblTitle, BorderLayout.NORTH);

        MotionTabbedPane tabbedPane = new MotionTabbedPane();
        tabbedPane.addTab("Lập phiếu mượn", createMuonTab());
        tabbedPane.addTab("Trả sách & Tính phạt", createTraTab());
        tabbedPane.addTab("Lịch sử mượn / trả", createLichSuTab());
        tabbedPane.addTab("Đặt trước sách", createDatTruocTab());

        tabbedPane.addChangeListener(e -> refreshData());

        add(tabbedPane, BorderLayout.CENTER);
        refreshData();
    }

    private JPanel createMuonTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(10, 0, 0, 0));

        ElevatedCardPanel formCard = new ElevatedCardPanel("Thông tin phiếu mượn", new BorderLayout(10, 10));

        QuyDinhDTO qd = muonTraBUS.getQuyDinhHienTai();
        int soNgayMacDinh = qd.getSoNgayMuonMacDinh() > 0 ? qd.getSoNgayMuonMacDinh() : 14;
        int maxSl = qd.getSoSachToiDa() > 0 ? qd.getSoSachToiDa() : MuonTraBUS.MAX_SACH_MUON;

        cboDocGia = new JComboBox<>();
        cboSach = new JComboBox<>();
        spnSoLuong = new JSpinner(new SpinnerNumberModel(1, 1, maxSl, 1));
        txtHanTra = new JTextField(LocalDate.now().plusDays(soNgayMacDinh).toString());
        txtHanTra.setEditable(false);
        txtHanTra.setToolTipText("Hạn trả tự động tính theo Quy định thư viện (Ngày hiện tại + " + soNgayMacDinh + " ngày)");

        JPanel fieldsGrid = new JPanel(new GridBagLayout());
        fieldsGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        fieldsGrid.add(ThemeConfig.createFieldLabel("Chọn độc giả (Còn hạn):"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.55;
        fieldsGrid.add(cboDocGia, gbc);
        gbc.gridx = 2; gbc.weightx = 0;
        fieldsGrid.add(ThemeConfig.createFieldLabel("Hạn trả (yyyy-MM-dd):"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.25;
        fieldsGrid.add(txtHanTra, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        fieldsGrid.add(ThemeConfig.createFieldLabel("Chọn sách:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.55;
        fieldsGrid.add(cboSach, gbc);
        gbc.gridx = 2; gbc.weightx = 0;
        fieldsGrid.add(ThemeConfig.createFieldLabel("Số lượng mượn:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.25;
        fieldsGrid.add(spnSoLuong, gbc);

        // Hàng nút rộng rãi với FlowLayout -> đảm bảo KHÔNG BAO GIỜ bị cắt chữ "..."
        JPanel formActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        formActions.setOpaque(false);

        AnimatedButton btnTaiLaiDuLieu = new AnimatedButton("Làm mới DS", ThemeConfig.INFO);
        AnimatedButton btnXoaDong = new AnimatedButton("Xóa dòng chọn", ThemeConfig.ACCENT_AMBER);
        AnimatedButton btnXoaGio = new AnimatedButton("Xóa danh sách", ThemeConfig.NEUTRAL);
        AnimatedButton btnThemVaoGio = new AnimatedButton("Thêm vào danh sách", ThemeConfig.PRIMARY);

        formActions.add(btnTaiLaiDuLieu);
        formActions.add(btnXoaDong);
        formActions.add(btnXoaGio);
        formActions.add(btnThemVaoGio);

        formCard.getBodyContainer().add(fieldsGrid, BorderLayout.CENTER);
        formCard.getBodyContainer().add(formActions, BorderLayout.SOUTH);

        gioMuonModel = new DefaultTableModel(new String[]{"Mã sách", "Tên sách", "Số lượng"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblGio = new JTable(gioMuonModel);
        tblGio.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        ElevatedCardPanel gioCard = new ElevatedCardPanel("Danh sách sách chuẩn bị mượn");
        gioCard.getBodyContainer().add(StyledTableHelper.wrapTable(tblGio), BorderLayout.CENTER);

        lblGioSummary = new JLabel("Tổng sách trong giỏ: 0 cuốn");
        lblGioSummary.setFont(ThemeConfig.FONT_BODY_BOLD);
        lblGioSummary.setForeground(ThemeConfig.TEXT_PRIMARY);

        AnimatedButton btnLapPhieu = new AnimatedButton("XÁC NHẬN LẬP PHIẾU MƯỢN", ThemeConfig.ACCENT_EMERALD);
        btnLapPhieu.setPreferredSize(new Dimension(280, 42));

        JPanel southMuonPanel = new JPanel(new BorderLayout(12, 0));
        southMuonPanel.setOpaque(false);
        southMuonPanel.setBorder(new EmptyBorder(4, 4, 0, 4));
        southMuonPanel.add(lblGioSummary, BorderLayout.WEST);
        southMuonPanel.add(btnLapPhieu, BorderLayout.EAST);

        panel.add(formCard, BorderLayout.NORTH);
        panel.add(gioCard, BorderLayout.CENTER);
        panel.add(southMuonPanel, BorderLayout.SOUTH);

        btnTaiLaiDuLieu.addActionListener(e -> {
            refreshData();
            QuyDinhDTO currentQd = muonTraBUS.getQuyDinhHienTai();
            int days = currentQd.getSoNgayMuonMacDinh() > 0 ? currentQd.getSoNgayMuonMacDinh() : 14;
            txtHanTra.setText(LocalDate.now().plusDays(days).toString());
        });

        btnXoaDong.addActionListener(e -> {
            int row = tblGio.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một dòng sách trong danh sách để xóa!");
                return;
            }
            int modelRow = tblGio.convertRowIndexToModel(row);
            if (modelRow >= 0 && modelRow < gioMuon.size()) {
                gioMuon.remove(modelRow);
                gioMuonModel.removeRow(modelRow);
                capNhatThongTinGioMuon();
            }
        });

        btnXoaGio.addActionListener(e -> {
            gioMuon.clear();
            gioMuonModel.setRowCount(0);
            capNhatThongTinGioMuon();
        });

        btnThemVaoGio.addActionListener(e -> {
            int idx = cboSach.getSelectedIndex();
            if (idx < 0 || idx >= listSach.size()) return;
            SachDTO s = listSach.get(idx);
            int sl = (int) spnSoLuong.getValue();

            if (sl > s.getSoLuongConLai()) {
                JOptionPane.showMessageDialog(this, "Sách này chỉ còn " + s.getSoLuongConLai() + " cuốn trong kho!");
                return;
            }
            for (ChiTietPhieuMuonDTO ct : gioMuon) {
                if (ct.getMaSach() == s.getMaSach()) {
                    JOptionPane.showMessageDialog(this, "Sách này đã có trong danh sách mượn!");
                    return;
                }
            }

            QuyDinhDTO currentQd = muonTraBUS.getQuyDinhHienTai();
            int maxAllowed = currentQd.getSoSachToiDa() > 0 ? currentQd.getSoSachToiDa() : MuonTraBUS.MAX_SACH_MUON;
            int tongTrongGio = gioMuon.stream().mapToInt(ChiTietPhieuMuonDTO::getSoLuong).sum();
            if (tongTrongGio + sl > maxAllowed) {
                JOptionPane.showMessageDialog(this,
                        "Tổng số lượng trong giỏ (" + (tongTrongGio + sl) + ") vượt quá giới hạn tối đa " + maxAllowed + " cuốn!",
                        "Vượt giới hạn mượn", JOptionPane.WARNING_MESSAGE);
                return;
            }

            gioMuon.add(new ChiTietPhieuMuonDTO(0, 0, s.getMaSach(), s.getTenSach(), sl, "Bình thường", null, 0));
            gioMuonModel.addRow(new Object[]{s.getMaSach(), s.getTenSach(), sl});
            capNhatThongTinGioMuon();
        });

        btnLapPhieu.addActionListener(e -> {
            int dgIdx = cboDocGia.getSelectedIndex();
            if (dgIdx < 0 || dgIdx >= listDocGia.size()) {
                JOptionPane.showMessageDialog(this,
                        "Hiện không có độc giả nào đủ điều kiện (Hoạt động và còn hạn thẻ) để mượn sách!",
                        "Không có độc giả hợp lệ", JOptionPane.WARNING_MESSAGE);
                return;
            }
            NhanVienDTO currentUser = Session.getCurrentUser();
            if (currentUser == null || currentUser.getMaNV() <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Không xác định được nhân viên đang đăng nhập! Vui lòng đăng nhập lại.",
                        "Lỗi phiên đăng nhập", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                LocalDate hanTra = LocalDate.parse(txtHanTra.getText().trim());
                int maDG = listDocGia.get(dgIdx).getMaDocGia();
                String msg = muonTraBUS.lapPhieuMuon(maDG, currentUser.getMaNV(), hanTra, gioMuon);
                if (msg != null && msg.startsWith("OK:")) {
                    int maPhieuMoi = Integer.parseInt(msg.substring(3));
                    gioMuon.clear();
                    gioMuonModel.setRowCount(0);
                    refreshData();

                    int printOpt = JOptionPane.showConfirmDialog(
                            this,
                            "Lập phiếu mượn #" + maPhieuMoi + " thành công và đã trừ tồn kho!\nBạn có muốn xem và in phiếu mượn ngay không?",
                            "Thành công",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    if (printOpt == JOptionPane.YES_OPTION) {
                        inPhieuTheoId(maPhieuMoi, false);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, msg, "Không thể lập phiếu", JOptionPane.WARNING_MESSAGE);
                }
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Hạn trả phải đúng định dạng yyyy-MM-dd!", "Lỗi ngày", JOptionPane.WARNING_MESSAGE);
            }
        });

        return panel;
    }

    private JPanel createTraTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(10, 0, 0, 0));

        phieuModel = new DefaultTableModel(
                new String[]{"Mã phiếu", "Độc giả", "Nhân viên", "Ngày mượn", "Hạn trả", "Đã gia hạn", "Trạng thái"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPhieuMuon = new JTable(phieuModel);
        tblPhieuMuon.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane spPhieu = StyledTableHelper.wrapTable(tblPhieuMuon);
        StyledTableHelper.applyStatusBadgeRenderer(tblPhieuMuon, 6);

        ElevatedCardPanel phieuCard = new ElevatedCardPanel("Danh sách phiếu đang mượn / quá hạn (Click chọn 1 phiếu để trả hoặc gia hạn)");
        phieuCard.getBodyContainer().add(spPhieu, BorderLayout.CENTER);

        chiTietModel = new DefaultTableModel(
                new String[]{"Mã CT", "Mã sách", "Tên sách", "Số lượng", "Tình trạng khi trả (Click để đổi)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 4; }
        };
        tblChiTietTra = new JTable(chiTietModel);
        JScrollPane spCT = StyledTableHelper.wrapTable(tblChiTietTra);
        JComboBox<String> cboTinhTrang = new JComboBox<>(new String[]{"Bình thường", "Hư hỏng", "Mất sách"});
        tblChiTietTra.getColumnModel().getColumn(4).setCellEditor(new DefaultCellEditor(cboTinhTrang));

        spCTCard = new ElevatedCardPanel("Chi tiết sách trả");
        spCTCard.getBodyContainer().add(spCT, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, phieuCard, spCTCard);
        split.setDividerLocation(240);
        split.setOpaque(false);
        split.setBorder(null);

        ElevatedCardPanel previewCard = new ElevatedCardPanel(new BorderLayout());
        previewCard.setAccentBarColor(ThemeConfig.ACCENT_AMBER);
        previewCard.setContentPadding(10, 16, 10, 14);
        lblDuKienPhat = new JLabel("Chọn một phiếu mượn ở trên để xem dự kiến tiền phạt.");
        lblDuKienPhat.setFont(ThemeConfig.FONT_BODY_BOLD);
        lblDuKienPhat.setForeground(ThemeConfig.BADGE_AMBER_FG);
        previewCard.getBodyContainer().add(lblDuKienPhat, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
        actionPanel.setOpaque(false);

        AnimatedButton btnGiaHanPhieu = new AnimatedButton("Gia hạn phiếu mượn", ThemeConfig.PRIMARY);
        AnimatedButton btnInPhieuDangMuon = new AnimatedButton("Xem & in phiếu mượn", ThemeConfig.INFO);
        AnimatedButton btnXacNhanTra = new AnimatedButton("Xác nhận trả sách & tính tiền phạt", ThemeConfig.ACCENT_AMBER);
        btnGiaHanPhieu.setPreferredSize(new Dimension(190, 40));
        btnInPhieuDangMuon.setPreferredSize(new Dimension(195, 40));
        btnXacNhanTra.setPreferredSize(new Dimension(285, 40));

        actionPanel.add(btnGiaHanPhieu);
        actionPanel.add(btnInPhieuDangMuon);
        actionPanel.add(btnXacNhanTra);

        JPanel southTraPanel = new JPanel(new BorderLayout(0, 8));
        southTraPanel.setOpaque(false);
        southTraPanel.add(previewCard, BorderLayout.NORTH);
        southTraPanel.add(actionPanel, BorderLayout.SOUTH);

        panel.add(split, BorderLayout.CENTER);
        panel.add(southTraPanel, BorderLayout.SOUTH);

        tblPhieuMuon.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tblPhieuMuon.getSelectedRow();
                if (row == -1) {
                    listChiTietHienTai.clear();
                    chiTietModel.setRowCount(0);
                    capNhatDuKienPhat();
                    return;
                }
                int modelRow = tblPhieuMuon.convertRowIndexToModel(row);
                if (modelRow >= 0 && modelRow < listPhieuDangMuon.size()) {
                    int maPM = listPhieuDangMuon.get(modelRow).getMaPhieuMuon();
                    listChiTietHienTai = muonTraBUS.getChiTiet(maPM);
                    chiTietModel.setRowCount(0);
                    for (ChiTietPhieuMuonDTO ct : listChiTietHienTai) {
                        chiTietModel.addRow(new Object[]{
                                ct.getMaChiTiet(), ct.getMaSach(), ct.getTenSach(), ct.getSoLuong(), "Bình thường"
                        });
                    }
                    capNhatDuKienPhat();
                }
            }
        });

        chiTietModel.addTableModelListener(e -> {
            if (e.getColumn() == 4) {
                capNhatDuKienPhat();
            }
        });

        btnGiaHanPhieu.addActionListener(e -> {
            PhieuMuonDTO pm = getSelectedActivePhieu();
            if (pm == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một phiếu mượn cần gia hạn!");
                return;
            }
            String res = muonTraBUS.giaHanPhieuMuon(pm);
            if (res != null && res.startsWith("OK:")) {
                String hanMoi = res.substring(3);
                JOptionPane.showMessageDialog(this,
                        "Gia hạn phiếu #" + pm.getMaPhieuMuon() + " thành công!\nHạn trả mới: " + hanMoi,
                        "Gia hạn thành công", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this,
                        res != null ? res : "Không thể gia hạn phiếu mượn!",
                        "Không thể gia hạn", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnInPhieuDangMuon.addActionListener(e -> {
            PhieuMuonDTO pm = getSelectedActivePhieu();
            if (pm == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một phiếu mượn để xem & in!");
                return;
            }
            inPhieuTheoId(pm.getMaPhieuMuon(), false);
        });

        btnXacNhanTra.addActionListener(e -> {
            PhieuMuonDTO pm = getSelectedActivePhieu();
            if (pm == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một phiếu mượn cần trả!");
                return;
            }
            if (listChiTietHienTai == null || listChiTietHienTai.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Không có chi tiết sách để trả!");
                return;
            }
            if (tblChiTietTra.isEditing()) {
                tblChiTietTra.getCellEditor().stopCellEditing();
            }

            dongBoTinhTrangTraVaoList();
            MuonTraBUS.DuKienPhat duKien = muonTraBUS.tinhDuKienTienPhat(pm, listChiTietHienTai);

            String confirmMsg = String.format(
                    "Xác nhận hoàn tất trả sách cho Phiếu #%d?\n"
                    + "- Độc giả: %s\n"
                    + "- Số ngày trễ: %d ngày (Phạt trễ: %,.0f VNĐ)\n"
                    + "- Phạt hư hỏng / mất sách: %,.0f VNĐ\n"
                    + "=> TỔNG TIỀN PHẠT PHẢI THU: %,.0f VNĐ",
                    pm.getMaPhieuMuon(),
                    pm.getTenDocGia(),
                    duKien.getSoNgayTre(),
                    duKien.getPhatTre(),
                    duKien.getPhatTinhTrang(),
                    duKien.getTongPhat()
            );

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    confirmMsg,
                    "Xác nhận trả sách",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            double tongPhat = muonTraBUS.tinhTienPhatVaTraSach(pm, listChiTietHienTai);
            if (tongPhat >= 0) {
                int maPM = pm.getMaPhieuMuon();
                List<String> notices = muonTraBUS.getLastReturnReservationNotices();
                chiTietModel.setRowCount(0);
                listChiTietHienTai.clear();
                refreshData();

                if (!notices.isEmpty()) {
                    StringBuilder noticeMsg = new StringBuilder(
                            "LƯU Ý ĐẶT TRƯỚC: Sách vừa trả đang có độc giả đặt trước (đã chuyển sang 'Đã có sách', giữ chỗ 3 ngày):\n"
                    );
                    for (String n : notices) {
                        noticeMsg.append("• ").append(n).append("\n");
                    }
                    JOptionPane.showMessageDialog(this, noticeMsg.toString(),
                            "Thông báo giữ chỗ đặt trước", JOptionPane.INFORMATION_MESSAGE);
                }

                int printOpt = JOptionPane.showConfirmDialog(
                        this,
                        String.format("Trả sách thành công!\nTổng tiền phạt đã ghi nhận: %,.0f VNĐ\n\nBạn có muốn xem và in biên lai trả sách không?", tongPhat),
                        "Hoàn tất trả sách",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.INFORMATION_MESSAGE
                );
                if (printOpt == JOptionPane.YES_OPTION) {
                    inPhieuTheoId(maPM, true);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Có lỗi xảy ra khi cập nhật trả sách (phiếu có thể đã được trả trước đó)!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    private JPanel createLichSuTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(10, 0, 0, 0));

        ElevatedCardPanel filterCard = new ElevatedCardPanel("Tra cứu & lọc phiếu mượn", new FlowLayout(FlowLayout.LEFT, 10, 4));
        filterCard.setContentPadding(10, 14, 10, 14);

        txtTimLichSu = new JTextField(22);
        txtTimLichSu.putClientProperty("JTextField.placeholderText", "Mã phiếu, tên độc giả, SĐT...");
        cboLocTrangThai = new JComboBox<>(new String[]{"Tất cả", "Đang mượn", "Quá hạn", "Đã trả"});
        AnimatedButton btnTimLichSu = new AnimatedButton("Tìm kiếm", ThemeConfig.PRIMARY);
        AnimatedButton btnTaiLaiLichSu = new AnimatedButton("Tải lại", ThemeConfig.NEUTRAL);

        filterCard.getBodyContainer().add(ThemeConfig.createFieldLabel("Từ khóa:"));
        filterCard.getBodyContainer().add(txtTimLichSu);
        filterCard.getBodyContainer().add(ThemeConfig.createFieldLabel("Trạng thái:"));
        filterCard.getBodyContainer().add(cboLocTrangThai);
        filterCard.getBodyContainer().add(btnTimLichSu);
        filterCard.getBodyContainer().add(btnTaiLaiLichSu);

        lichSuModel = new DefaultTableModel(
                new String[]{"Mã phiếu", "Độc giả", "Nhân viên lập", "Ngày mượn", "Hạn trả", "Ngày trả thực tế", "Gia hạn", "Tiền phạt (VNĐ)", "Trạng thái"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblLichSu = new JTable(lichSuModel);
        tblLichSu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane spLichSu = StyledTableHelper.wrapTable(tblLichSu);
        StyledTableHelper.applyStatusBadgeRenderer(tblLichSu, 8);

        ElevatedCardPanel lichSuCard = new ElevatedCardPanel("Danh sách phiếu mượn - trả (Click chọn để xem chi tiết)");
        lichSuCard.getBodyContainer().add(spLichSu, BorderLayout.CENTER);

        chiTietLichSuModel = new DefaultTableModel(
                new String[]{"Mã CT", "Mã sách", "Tên sách", "Số lượng", "Tình trạng mượn", "Tình trạng trả", "Tiền phạt (VNĐ)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblChiTietLichSu = new JTable(chiTietLichSuModel);
        JScrollPane spChiTietLS = StyledTableHelper.wrapTable(tblChiTietLichSu);
        StyledTableHelper.applyStatusBadgeRenderer(tblChiTietLichSu, 5);

        ElevatedCardPanel chiTietCard = new ElevatedCardPanel("Chi tiết đầu sách của phiếu đã chọn");
        chiTietCard.getBodyContainer().add(spChiTietLS, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, lichSuCard, chiTietCard);
        split.setDividerLocation(265);
        split.setOpaque(false);
        split.setBorder(null);

        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        southPanel.setOpaque(false);
        AnimatedButton btnInLichSu = new AnimatedButton("Xem & in phiếu / biên lai đã chọn", ThemeConfig.INFO);
        btnInLichSu.setPreferredSize(new Dimension(280, 40));
        southPanel.add(btnInLichSu);

        panel.add(filterCard, BorderLayout.NORTH);
        panel.add(split, BorderLayout.CENTER);
        panel.add(southPanel, BorderLayout.SOUTH);

        btnInLichSu.addActionListener(e -> {
            int row = tblLichSu.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một phiếu trong danh sách lịch sử để in!");
                return;
            }
            int modelRow = tblLichSu.convertRowIndexToModel(row);
            int maPM = (int) lichSuModel.getValueAt(modelRow, 0);
            String trangThai = String.valueOf(lichSuModel.getValueAt(modelRow, 8));
            inPhieuTheoId(maPM, "Đã trả".equalsIgnoreCase(trangThai));
        });

        tblLichSu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblLichSu.getSelectedRow() != -1) {
                int modelRow = tblLichSu.convertRowIndexToModel(tblLichSu.getSelectedRow());
                int maPM = (int) lichSuModel.getValueAt(modelRow, 0);
                List<ChiTietPhieuMuonDTO> details = muonTraBUS.getChiTiet(maPM);
                chiTietLichSuModel.setRowCount(0);
                for (ChiTietPhieuMuonDTO ct : details) {
                    chiTietLichSuModel.addRow(new Object[]{
                            ct.getMaChiTiet(),
                            ct.getMaSach(),
                            ct.getTenSach(),
                            ct.getSoLuong(),
                            ct.getTinhTrangKhiMuon(),
                            ct.getTinhTrangKhiTra() != null ? ct.getTinhTrangKhiTra() : "Chưa trả",
                            String.format("%,.0f", ct.getTienPhat())
                    });
                }
            }
        });

        btnTimLichSu.addActionListener(e -> loadLichSuPhieu());
        cboLocTrangThai.addActionListener(e -> loadLichSuPhieu());
        btnTaiLaiLichSu.addActionListener(e -> {
            txtTimLichSu.setText("");
            cboLocTrangThai.setSelectedIndex(0);
            loadLichSuPhieu();
        });

        return panel;
    }

    private JPanel createDatTruocTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(10, 0, 0, 0));

        ElevatedCardPanel formCard = new ElevatedCardPanel(
                "Đăng ký đặt trước sách (Dành cho đầu sách tạm hết tồn kho)",
                new BorderLayout(10, 8)
        );

        cboDocGiaDat = new JComboBox<>();
        cboSachDat = new JComboBox<>();
        txtGhiChuDat = new JTextField();
        txtGhiChuDat.putClientProperty("JTextField.placeholderText", "VD: Gọi SĐT khi có sách...");
        AnimatedButton btnDangKyDat = new AnimatedButton("Đăng ký đặt trước", ThemeConfig.ACCENT_AMBER);

        JPanel fieldsGrid = new JPanel(new GridBagLayout());
        fieldsGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        fieldsGrid.add(ThemeConfig.createFieldLabel("Chọn độc giả:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5;
        fieldsGrid.add(cboDocGiaDat, gbc);
        gbc.gridx = 2; gbc.weightx = 0;
        fieldsGrid.add(ThemeConfig.createFieldLabel("Chọn đầu sách:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5;
        fieldsGrid.add(cboSachDat, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        fieldsGrid.add(ThemeConfig.createFieldLabel("Ghi chú:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.weightx = 0.8;
        fieldsGrid.add(txtGhiChuDat, gbc);
        gbc.gridx = 3; gbc.gridwidth = 1; gbc.weightx = 0.2;
        fieldsGrid.add(btnDangKyDat, gbc);

        formCard.getBodyContainer().add(fieldsGrid, BorderLayout.CENTER);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filterPanel.setOpaque(false);
        txtTimDatTruoc = new JTextField(20);
        txtTimDatTruoc.putClientProperty("JTextField.placeholderText", "Tên ĐG, SĐT, tên sách...");
        cboLocDatTruoc = new JComboBox<>(new String[]{"Tất cả", "Đã có sách", "Đang chờ", "Đã nhận", "Đã hủy"});
        AnimatedButton btnTimDat = new AnimatedButton("Tìm kiếm", ThemeConfig.PRIMARY);
        AnimatedButton btnTaiLaiDat = new AnimatedButton("Tải lại", ThemeConfig.NEUTRAL);

        filterPanel.add(ThemeConfig.createFieldLabel("Từ khóa:"));
        filterPanel.add(txtTimDatTruoc);
        filterPanel.add(ThemeConfig.createFieldLabel("Trạng thái:"));
        filterPanel.add(cboLocDatTruoc);
        filterPanel.add(btnTimDat);
        filterPanel.add(btnTaiLaiDat);

        datTruocModel = new DefaultTableModel(
                new String[]{"Mã ĐT", "Độc giả", "SĐT", "Tên sách", "Ngày đặt", "Hạn giữ chỗ", "Trạng thái", "Ghi chú"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblDatTruoc = new JTable(datTruocModel);
        tblDatTruoc.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane spDat = StyledTableHelper.wrapTable(tblDatTruoc);
        StyledTableHelper.applyStatusBadgeRenderer(tblDatTruoc, 6);

        ElevatedCardPanel centerBox = new ElevatedCardPanel("Danh sách xếp hàng đặt trước (Ưu tiên FIFO khi trả sách, giữ chỗ 3 ngày)");
        centerBox.getBodyContainer().add(filterPanel, BorderLayout.NORTH);
        centerBox.getBodyContainer().add(spDat, BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        southPanel.setOpaque(false);
        AnimatedButton btnHuyDat = new AnimatedButton("Hủy đặt trước đã chọn", ThemeConfig.DANGER);
        btnHuyDat.setPreferredSize(new Dimension(240, 40));
        southPanel.add(btnHuyDat);

        panel.add(formCard, BorderLayout.NORTH);
        panel.add(centerBox, BorderLayout.CENTER);
        panel.add(southPanel, BorderLayout.SOUTH);

        btnDangKyDat.addActionListener(e -> {
            int dgIdx = cboDocGiaDat.getSelectedIndex();
            int sachIdx = cboSachDat.getSelectedIndex();
            if (dgIdx < 0 || dgIdx >= listDocGia.size() || sachIdx < 0 || sachIdx >= listSach.size()) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn đầy đủ Độc giả và Đầu sách!");
                return;
            }
            NhanVienDTO currentUser = Session.getCurrentUser();
            if (currentUser == null || currentUser.getMaNV() <= 0) {
                JOptionPane.showMessageDialog(this, "Không xác định được nhân viên đăng nhập!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int maDG = listDocGia.get(dgIdx).getMaDocGia();
            int maSach = listSach.get(sachIdx).getMaSach();
            String msg = datTruocBUS.datTruocSach(maDG, maSach, currentUser.getMaNV(), txtGhiChuDat.getText());
            if ("OK".equals(msg)) {
                JOptionPane.showMessageDialog(this, "Đăng ký đặt trước sách thành công!");
                txtGhiChuDat.setText("");
                loadDatTruoc();
            } else {
                JOptionPane.showMessageDialog(this, msg, "Không thể đặt trước", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnHuyDat.addActionListener(e -> {
            int row = tblDatTruoc.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một yêu cầu đặt trước cần hủy!");
                return;
            }
            int modelRow = tblDatTruoc.convertRowIndexToModel(row);
            int maDT = (int) datTruocModel.getValueAt(modelRow, 0);
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Xác nhận hủy yêu cầu đặt trước #" + maDT + "?",
                    "Xác nhận hủy", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                String msg = datTruocBUS.huyDatTruoc(maDT);
                if ("OK".equals(msg)) {
                    JOptionPane.showMessageDialog(this, "Đã hủy yêu cầu đặt trước!");
                    loadDatTruoc();
                } else {
                    JOptionPane.showMessageDialog(this, msg, "Không thể hủy", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        btnTimDat.addActionListener(e -> loadDatTruoc());
        cboLocDatTruoc.addActionListener(e -> loadDatTruoc());
        btnTaiLaiDat.addActionListener(e -> {
            txtTimDatTruoc.setText("");
            cboLocDatTruoc.setSelectedIndex(0);
            loadDatTruoc();
        });

        return panel;
    }

    private void inPhieuTheoId(int maPM, boolean isReturnReceipt) {
        PhieuMuonDTO pm = muonTraBUS.getPhieuById(maPM);
        if (pm == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy thông tin phiếu #" + maPM + "!",
                    "Lỗi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        List<ChiTietPhieuMuonDTO> details = muonTraBUS.getChiTiet(maPM);
        PrintExportUtil.showReceiptPreviewAndPrint(this, pm, details, isReturnReceipt);
    }

    private PhieuMuonDTO getSelectedActivePhieu() {
        int row = tblPhieuMuon.getSelectedRow();
        if (row == -1) {
            return null;
        }
        int modelRow = tblPhieuMuon.convertRowIndexToModel(row);
        if (modelRow < 0 || modelRow >= listPhieuDangMuon.size()) {
            return null;
        }
        return listPhieuDangMuon.get(modelRow);
    }

    private void dongBoTinhTrangTraVaoList() {
        if (listChiTietHienTai == null) {
            return;
        }
        int count = Math.min(listChiTietHienTai.size(), chiTietModel.getRowCount());
        for (int i = 0; i < count; i++) {
            Object val = chiTietModel.getValueAt(i, 4);
            listChiTietHienTai.get(i).setTinhTrangKhiTra(val != null ? val.toString() : "Bình thường");
        }
    }

    private void capNhatDuKienPhat() {
        if (lblDuKienPhat == null) {
            return;
        }
        PhieuMuonDTO pm = getSelectedActivePhieu();
        if (pm == null || listChiTietHienTai == null || listChiTietHienTai.isEmpty()) {
            lblDuKienPhat.setText("Chọn một phiếu mượn ở trên để xem dự kiến tiền phạt.");
            return;
        }
        dongBoTinhTrangTraVaoList();
        MuonTraBUS.DuKienPhat duKien = muonTraBUS.tinhDuKienTienPhat(pm, listChiTietHienTai);
        lblDuKienPhat.setText(String.format(
                "Phiếu #%d (%s)  |  Trễ hạn: %d ngày (%,.0f VNĐ)  |  Hư hỏng/Mất: %,.0f VNĐ  |  TỔNG PHẠT DỰ KIẾN: %,.0f VNĐ",
                pm.getMaPhieuMuon(),
                pm.getTenDocGia(),
                duKien.getSoNgayTre(),
                duKien.getPhatTre(),
                duKien.getPhatTinhTrang(),
                duKien.getTongPhat()
        ));
    }

    private void capNhatThongTinGioMuon() {
        if (lblGioSummary == null) {
            return;
        }
        QuyDinhDTO qd = muonTraBUS.getQuyDinhHienTai();
        int maxSl = qd.getSoSachToiDa() > 0 ? qd.getSoSachToiDa() : MuonTraBUS.MAX_SACH_MUON;
        int total = gioMuon.stream().mapToInt(ChiTietPhieuMuonDTO::getSoLuong).sum();
        lblGioSummary.setText("Tổng sách trong giỏ: " + total + " / " + maxSl + " cuốn tối đa");
    }

    public void refreshData() {
        loadComboBoxData();
        loadPhieuDangMuon();
        loadLichSuPhieu();
        loadDatTruoc();
        capNhatGhiChuQuyDinh();
        capNhatThongTinGioMuon();
        capNhatDuKienPhat();
    }

    private void capNhatGhiChuQuyDinh() {
        QuyDinhDTO qd = muonTraBUS.getQuyDinhHienTai();
        int soNgayMacDinh = qd.getSoNgayMuonMacDinh() > 0 ? qd.getSoNgayMuonMacDinh() : 14;
        if (txtHanTra != null) {
            txtHanTra.setText(LocalDate.now().plusDays(soNgayMacDinh).toString());
            txtHanTra.setToolTipText("Hạn trả tự động tính theo Quy định thư viện (Ngày hiện tại + " + soNgayMacDinh + " ngày)");
        }
        if (spnSoLuong != null && spnSoLuong.getModel() instanceof SpinnerNumberModel) {
            int maxSl = qd.getSoSachToiDa() > 0 ? qd.getSoSachToiDa() : MuonTraBUS.MAX_SACH_MUON;
            SpinnerNumberModel model = (SpinnerNumberModel) spnSoLuong.getModel();
            model.setMaximum(maxSl);
            if ((int) model.getValue() > maxSl) {
                model.setValue(maxSl);
            }
        }
        if (spCTCard != null) {
            spCTCard.setCardTitle(String.format(
                    "Chi tiết sách trả (Phạt trễ: %,.0fđ/ngày | Hư hỏng: %,.0fđ/cuốn | Mất sách: %,.0fđ/cuốn | Gia hạn +%d ngày)",
                    (double) qd.getPhatTreMoiNgay(),
                    (double) qd.getPhatHuHong(),
                    (double) qd.getPhatMatSach(),
                    qd.getSoNgayGiaHanMacDinh()
            ));
        }
    }

    private void loadComboBoxData() {
        cboDocGia.removeAllItems();
        if (cboDocGiaDat != null) cboDocGiaDat.removeAllItems();
        listDocGia = docGiaBUS.getDocGiaHopLe();
        for (DocGiaDTO dg : listDocGia) {
            String item = dg.getMaDocGia() + " - " + dg.getHoTen() + " (Hạn: " + dg.getNgayHetHan() + ")";
            cboDocGia.addItem(item);
            if (cboDocGiaDat != null) cboDocGiaDat.addItem(item);
        }

        cboSach.removeAllItems();
        if (cboSachDat != null) cboSachDat.removeAllItems();
        listSach.clear();
        for (SachDTO s : sachBUS.getAllSach()) {
            if (s.isTrangThai()) {
                listSach.add(s);
                cboSach.addItem(s.getMaSach() + " - " + s.getTenSach() + " (Còn: " + s.getSoLuongConLai() + ")");
                if (cboSachDat != null) {
                    String status = s.getSoLuongConLai() == 0
                            ? " [HẾT SÁCH - Đặt trước]"
                            : " (Còn: " + s.getSoLuongConLai() + ")";
                    cboSachDat.addItem(s.getMaSach() + " - " + s.getTenSach() + status);
                }
            }
        }
    }

    private void loadDatTruoc() {
        if (datTruocModel == null) {
            return;
        }
        String keyword = txtTimDatTruoc != null ? txtTimDatTruoc.getText() : "";
        String trangThai = cboLocDatTruoc != null && cboLocDatTruoc.getSelectedItem() != null
                ? cboLocDatTruoc.getSelectedItem().toString()
                : "Tất cả";
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        datTruocModel.setRowCount(0);
        for (DatTruocDTO dt : datTruocBUS.search(keyword, trangThai)) {
            datTruocModel.addRow(new Object[]{
                    dt.getMaDatTruoc(),
                    dt.getTenDocGia(),
                    dt.getSdtDocGia(),
                    dt.getTenSach(),
                    dt.getNgayDat() != null ? dt.getNgayDat().format(fmt) : "",
                    dt.getHanGiuCho() != null ? dt.getHanGiuCho().toString() : "-",
                    dt.getTrangThai(),
                    dt.getGhiChu() != null ? dt.getGhiChu() : ""
            });
        }
    }

    private void loadPhieuDangMuon() {
        phieuModel.setRowCount(0);
        listPhieuDangMuon = muonTraBUS.getPhieuDangMuon();
        for (PhieuMuonDTO pm : listPhieuDangMuon) {
            phieuModel.addRow(new Object[]{
                    pm.getMaPhieuMuon(), pm.getTenDocGia(), pm.getTenNV(),
                    pm.getNgayMuon(), pm.getHanTra(), pm.getSoLanGiaHan(), pm.getTrangThai()
            });
        }
        chiTietModel.setRowCount(0);
        listChiTietHienTai.clear();
    }

    private void loadLichSuPhieu() {
        if (lichSuModel == null) {
            return;
        }
        String keyword = txtTimLichSu != null ? txtTimLichSu.getText() : "";
        String trangThai = cboLocTrangThai != null && cboLocTrangThai.getSelectedItem() != null
                ? cboLocTrangThai.getSelectedItem().toString()
                : "Tất cả";

        lichSuModel.setRowCount(0);
        if (chiTietLichSuModel != null) {
            chiTietLichSuModel.setRowCount(0);
        }
        List<PhieuMuonDTO> ds = muonTraBUS.searchPhieuMuon(keyword, trangThai);
        for (PhieuMuonDTO pm : ds) {
            lichSuModel.addRow(new Object[]{
                    pm.getMaPhieuMuon(),
                    pm.getTenDocGia(),
                    pm.getTenNV(),
                    pm.getNgayMuon(),
                    pm.getHanTra(),
                    pm.getNgayTraThucTe() != null ? pm.getNgayTraThucTe().toString() : "-",
                    pm.getSoLanGiaHan(),
                    String.format("%,.0f", pm.getTongTienPhat()),
                    pm.getTrangThai()
            });
        }
    }
}
