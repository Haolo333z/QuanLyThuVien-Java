package gui;

import bus.DocGiaBUS;
import bus.MuonTraBUS;
import dto.ChiTietPhieuMuonDTO;
import dto.DocGiaDTO;
import dto.PhieuMuonDTO;
import gui.components.AnimatedButton;
import gui.components.ElevatedCardPanel;
import gui.components.StyledTableHelper;
import utils.Session;
import utils.ThemeConfig;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class DocGiaHoSoPanel extends JPanel {
    private DocGiaBUS docGiaBUS = new DocGiaBUS();
    private MuonTraBUS muonTraBUS = new MuonTraBUS();

    private JLabel lblMaDG, lblHoTen, lblTaiKhoan, lblSDT, lblEmail, lblDiaChi, lblNgayLap, lblNgayHetHan, lblTrangThai;
    private JComboBox<String> cboLocTrangThai;
    private JTable tblPhieu, tblChiTiet;
    private DefaultTableModel phieuModel, chiTietModel;

    public DocGiaHoSoPanel() {
        initUI();
        refreshData();
    }

    private void initUI() {
        setLayout(new BorderLayout(12, 12));
        ThemeConfig.stylePanelRoot(this);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel lblTitle = ThemeConfig.createPageTitle("THÔNG TIN THẺ & LỊCH SỬ MƯỢN CÁ NHÂN");

        AnimatedButton btnRefresh = new AnimatedButton("Làm mới", ThemeConfig.PRIMARY);
        btnRefresh.addActionListener(e -> refreshData());

        topBar.add(lblTitle, BorderLayout.WEST);
        topBar.add(btnRefresh, BorderLayout.EAST);

        // Card thông tin thẻ 2.5D
        ElevatedCardPanel cardInfo = new ElevatedCardPanel("Thông tin thẻ độc giả của bạn", new GridLayout(3, 6, 10, 8));
        cardInfo.setAccentBarColor(ThemeConfig.PRIMARY);
        cardInfo.enableHoverLift(true);

        lblMaDG = createValLabel();
        lblHoTen = createValLabel();
        lblTaiKhoan = createValLabel();
        lblSDT = createValLabel();
        lblEmail = createValLabel();
        lblDiaChi = createValLabel();
        lblNgayLap = createValLabel();
        lblNgayHetHan = createValLabel();
        lblTrangThai = createValLabel();

        JPanel infoBody = cardInfo.getBodyContainer();
        infoBody.add(createKeyLabel("Mã ĐG:"));         infoBody.add(lblMaDG);
        infoBody.add(createKeyLabel("Họ tên:"));        infoBody.add(lblHoTen);
        infoBody.add(createKeyLabel("Tài khoản:"));     infoBody.add(lblTaiKhoan);
        infoBody.add(createKeyLabel("Số ĐT:"));         infoBody.add(lblSDT);
        infoBody.add(createKeyLabel("Email:"));         infoBody.add(lblEmail);
        infoBody.add(createKeyLabel("Địa chỉ:"));       infoBody.add(lblDiaChi);
        infoBody.add(createKeyLabel("Ngày lập thẻ:"));  infoBody.add(lblNgayLap);
        infoBody.add(createKeyLabel("Ngày hết hạn:"));  infoBody.add(lblNgayHetHan);
        infoBody.add(createKeyLabel("Trạng thái:"));    infoBody.add(lblTrangThai);

        // Bảng lịch sử mượn
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filterPanel.setOpaque(false);
        cboLocTrangThai = new JComboBox<>(new String[]{"Tất cả", "Đang mượn", "Quá hạn", "Đã trả"});
        filterPanel.add(ThemeConfig.createFieldLabel("Lọc trạng thái phiếu:"));
        filterPanel.add(cboLocTrangThai);

        phieuModel = new DefaultTableModel(
                new String[]{"Mã phiếu", "Nhân viên lập", "Ngày mượn", "Hạn trả", "Ngày trả thực tế", "Gia hạn", "Tiền phạt (VNĐ)", "Trạng thái"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPhieu = new JTable(phieuModel);
        tblPhieu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane spPhieu = StyledTableHelper.wrapTable(tblPhieu);
        StyledTableHelper.applyStatusBadgeRenderer(tblPhieu, 7);

        ElevatedCardPanel phieuBox = new ElevatedCardPanel("Phiếu mượn của bạn (Click chọn để xem chi tiết sách)");
        phieuBox.getBodyContainer().add(filterPanel, BorderLayout.NORTH);
        phieuBox.getBodyContainer().add(spPhieu, BorderLayout.CENTER);

        chiTietModel = new DefaultTableModel(
                new String[]{"Mã CT", "Mã sách", "Tên sách", "Số lượng", "Tình trạng mượn", "Tình trạng trả", "Tiền phạt (VNĐ)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblChiTiet = new JTable(chiTietModel);
        JScrollPane spChiTiet = StyledTableHelper.wrapTable(tblChiTiet);
        StyledTableHelper.applyStatusBadgeRenderer(tblChiTiet, 5);

        ElevatedCardPanel chiTietCard = new ElevatedCardPanel("Chi tiết đầu sách trong phiếu");
        chiTietCard.getBodyContainer().add(spChiTiet, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, phieuBox, chiTietCard);
        split.setDividerLocation(255);
        split.setOpaque(false);
        split.setBorder(null);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 12));
        centerPanel.setOpaque(false);
        centerPanel.add(cardInfo, BorderLayout.NORTH);
        centerPanel.add(split, BorderLayout.CENTER);

        add(topBar, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);

        cboLocTrangThai.addActionListener(e -> loadLoans());
        tblPhieu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblPhieu.getSelectedRow() != -1) {
                int modelRow = tblPhieu.convertRowIndexToModel(tblPhieu.getSelectedRow());
                int maPM = (int) phieuModel.getValueAt(modelRow, 0);
                chiTietModel.setRowCount(0);
                for (ChiTietPhieuMuonDTO ct : muonTraBUS.getChiTiet(maPM)) {
                    chiTietModel.addRow(new Object[]{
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
    }

    public void refreshData() {
        loadCardInfo();
        loadLoans();
    }

    private void loadCardInfo() {
        int maDG = Session.getCurrentMaDocGia();
        if (maDG <= 0) {
            return;
        }
        DocGiaDTO fresh = docGiaBUS.getById(maDG);
        if (fresh != null) {
            Session.setCurrentDocGia(fresh);
        } else {
            fresh = Session.getCurrentDocGia();
        }
        if (fresh == null) {
            return;
        }

        lblMaDG.setText(String.valueOf(fresh.getMaDocGia()));
        lblHoTen.setText(fresh.getHoTen());
        lblTaiKhoan.setText(fresh.getTenDangNhap() != null ? fresh.getTenDangNhap() : ("dg" + fresh.getMaDocGia()));
        lblSDT.setText(fresh.getSoDienThoai());
        lblEmail.setText(fresh.getEmail() != null ? fresh.getEmail() : "-");
        lblDiaChi.setText(fresh.getDiaChi() != null ? fresh.getDiaChi() : "-");
        lblNgayLap.setText(fresh.getNgayLapThe() != null ? fresh.getNgayLapThe().toString() : "-");
        lblNgayHetHan.setText(fresh.getNgayHetHan() != null ? fresh.getNgayHetHan().toString() : "-");

        boolean expired = fresh.getNgayHetHan() != null && fresh.getNgayHetHan().isBefore(LocalDate.now());
        if (!fresh.isTrangThai()) {
            lblTrangThai.setText("Đã bị khóa");
            lblTrangThai.setForeground(ThemeConfig.DANGER);
        } else if (expired) {
            lblTrangThai.setText("Hết hạn thẻ (Cần gia hạn)");
            lblTrangThai.setForeground(ThemeConfig.ACCENT_AMBER);
        } else {
            lblTrangThai.setText("Đang hoạt động");
            lblTrangThai.setForeground(ThemeConfig.ACCENT_EMERALD);
        }
    }

    private void loadLoans() {
        int maDG = Session.getCurrentMaDocGia();
        phieuModel.setRowCount(0);
        chiTietModel.setRowCount(0);
        if (maDG <= 0) {
            return;
        }
        String filter = cboLocTrangThai.getSelectedItem() != null
                ? cboLocTrangThai.getSelectedItem().toString()
                : "Tất cả";
        for (PhieuMuonDTO pm : muonTraBUS.getPhieuByDocGia(maDG, filter)) {
            phieuModel.addRow(new Object[]{
                    pm.getMaPhieuMuon(),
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

    private JLabel createKeyLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(ThemeConfig.FONT_SMALL);
        lbl.setForeground(ThemeConfig.TEXT_SECONDARY);
        return lbl;
    }

    private JLabel createValLabel() {
        JLabel lbl = new JLabel("-");
        lbl.setFont(ThemeConfig.FONT_BODY_BOLD);
        lbl.setForeground(ThemeConfig.TEXT_PRIMARY);
        return lbl;
    }
}
