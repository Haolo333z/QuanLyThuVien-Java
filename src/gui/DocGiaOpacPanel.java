package gui;

import bus.DatTruocBUS;
import bus.SachBUS;
import dto.SachDTO;
import dto.TheLoaiDTO;
import gui.components.AnimatedButton;
import gui.components.ElevatedCardPanel;
import gui.components.StyledTableHelper;
import utils.Session;
import utils.ThemeConfig;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DocGiaOpacPanel extends JPanel {
    private SachBUS sachBUS = new SachBUS();
    private DatTruocBUS datTruocBUS = new DatTruocBUS();

    private JComboBox<TheLoaiDTO> cboLocTheLoai;
    private JTextField txtTimKiem;
    private JTable tblSach;
    private DefaultTableModel tableModel;
    private List<SachDTO> currentList;

    public DocGiaOpacPanel() {
        initUI();
        refreshData();
    }

    private void initUI() {
        setLayout(new BorderLayout(12, 12));
        ThemeConfig.stylePanelRoot(this);

        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        topPanel.setOpaque(false);

        JLabel lblTitle = ThemeConfig.createPageTitle("TRA CỨU SÁCH THƯ VIỆN (OPAC)");

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);
        cboLocTheLoai = new JComboBox<>();
        txtTimKiem = new JTextField(20);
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

        String[] cols = {
                "Mã sách", "Tên sách", "Thể loại", "Tác giả", "NXB", "Năm XB",
                "ISBN", "Vị trí kệ", "Tổng", "Còn lại", "Tình trạng", "Trạng thái"
        };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblSach = new JTable(tableModel);
        tblSach.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane sp = StyledTableHelper.wrapTable(tblSach);
        StyledTableHelper.applyStatusBadgeRenderer(tblSach, 10, 11);

        ElevatedCardPanel tableCard = new ElevatedCardPanel("Danh mục đầu sách thư viện");
        tableCard.getBodyContainer().add(sp, BorderLayout.CENTER);

        ElevatedCardPanel bottomCard = new ElevatedCardPanel(new BorderLayout(12, 0));
        bottomCard.setAccentBarColor(ThemeConfig.ACCENT_AMBER);
        bottomCard.setContentPadding(10, 16, 10, 14);

        JLabel lblHint = new JLabel("Chọn đầu sách đã hết tồn kho (Còn lại = 0) để đăng ký đặt trước giữ chỗ.");
        lblHint.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        lblHint.setForeground(ThemeConfig.TEXT_SECONDARY);

        AnimatedButton btnDatTruoc = new AnimatedButton("Đặt trước sách đang chọn", ThemeConfig.ACCENT_AMBER);
        btnDatTruoc.setPreferredSize(new Dimension(240, 40));

        bottomCard.getBodyContainer().add(lblHint, BorderLayout.WEST);
        bottomCard.getBodyContainer().add(btnDatTruoc, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
        add(bottomCard, BorderLayout.SOUTH);

        btnTim.addActionListener(e -> xuLyTimKiem());
        cboLocTheLoai.addActionListener(e -> {
            if (cboLocTheLoai.getItemCount() > 0) {
                xuLyTimKiem();
            }
        });
        btnTaiLai.addActionListener(e -> refreshData());
        btnDatTruoc.addActionListener(e -> xuLyDatTruocNhanh());
    }

    public void refreshData() {
        txtTimKiem.setText("");
        loadTheLoai();
        loadData(sachBUS.getAllSach());
    }

    private void loadTheLoai() {
        cboLocTheLoai.removeAllItems();
        cboLocTheLoai.addItem(new TheLoaiDTO(0, "-- Tất cả thể loại --", ""));
        for (TheLoaiDTO tl : sachBUS.getAllTheLoai()) {
            cboLocTheLoai.addItem(tl);
        }
    }

    private void xuLyTimKiem() {
        TheLoaiDTO selected = (TheLoaiDTO) cboLocTheLoai.getSelectedItem();
        int maTL = selected != null ? selected.getMaTheLoai() : 0;
        loadData(sachBUS.searchSach(txtTimKiem.getText(), maTL));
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
                    s.getViTriKe(),
                    s.getSoLuongTong(),
                    s.getSoLuongConLai(),
                    s.getTinhTrangSach(),
                    s.isTrangThai() ? "Đang lưu hành" : "Ngừng lưu hành"
            });
        }
    }

    private void xuLyDatTruocNhanh() {
        int maDG = Session.getCurrentMaDocGia();
        if (maDG <= 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng đăng nhập tài khoản độc giả!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int row = tblSach.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một cuốn sách trong bảng để đặt trước!");
            return;
        }
        int modelRow = tblSach.convertRowIndexToModel(row);
        if (currentList == null || modelRow < 0 || modelRow >= currentList.size()) {
            return;
        }
        SachDTO sach = currentList.get(modelRow);

        String note = JOptionPane.showInputDialog(
                this,
                "Đặt trước sách: " + sach.getTenSach() + "\nNhập ghi chú (tùy chọn):",
                "Xác nhận đặt trước sách",
                JOptionPane.PLAIN_MESSAGE
        );
        if (note == null) {
            return;
        }
        String msg = datTruocBUS.datTruocSach(maDG, sach.getMaSach(), 0, note);
        if ("OK".equals(msg)) {
            JOptionPane.showMessageDialog(this,
                    "Đăng ký đặt trước thành công! Theo dõi trạng thái tại mục 'Đặt trước sách'.",
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, msg, "Không thể đặt trước", JOptionPane.WARNING_MESSAGE);
        }
    }
}
