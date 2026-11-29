package gui;

import bus.DatTruocBUS;
import bus.SachBUS;
import dto.DatTruocDTO;
import dto.SachDTO;
import gui.components.AnimatedButton;
import gui.components.ElevatedCardPanel;
import gui.components.StyledTableHelper;
import utils.Session;
import utils.ThemeConfig;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DocGiaDatTruocPanel extends JPanel {
    private DatTruocBUS datTruocBUS = new DatTruocBUS();
    private SachBUS sachBUS = new SachBUS();

    private JComboBox<String> cboSach, cboLocTrangThai;
    private List<SachDTO> listSach = new ArrayList<>();
    private JTextField txtGhiChu;
    private JTable tblDatTruoc;
    private DefaultTableModel model;

    public DocGiaDatTruocPanel() {
        initUI();
        refreshData();
    }

    private void initUI() {
        setLayout(new BorderLayout(12, 12));
        ThemeConfig.stylePanelRoot(this);

        add(ThemeConfig.createPageTitle("ĐẶT TRƯỚC SÁCH CỦA TÔI"), BorderLayout.NORTH);

        ElevatedCardPanel formCard = new ElevatedCardPanel(
                "Đăng ký đặt trước đầu sách đang hết tồn kho",
                new GridBagLayout()
        );
        formCard.setAccentBarColor(ThemeConfig.ACCENT_AMBER);

        cboSach = new JComboBox<>();
        txtGhiChu = new JTextField();
        txtGhiChu.putClientProperty("JTextField.placeholderText", "Ghi chú thêm (nếu có)...");
        AnimatedButton btnDat = new AnimatedButton("Đăng ký đặt trước", ThemeConfig.ACCENT_AMBER);

        JPanel formBody = formCard.getBodyContainer();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formBody.add(ThemeConfig.createFieldLabel("Chọn đầu sách:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.weightx = 1.0;
        formBody.add(cboSach, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0;
        formBody.add(ThemeConfig.createFieldLabel("Ghi chú:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formBody.add(txtGhiChu, gbc);
        gbc.gridx = 2; gbc.weightx = 0;
        formBody.add(btnDat, gbc);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filterBar.setOpaque(false);
        cboLocTrangThai = new JComboBox<>(new String[]{"Tất cả", "Đang chờ", "Đã có sách", "Đã nhận", "Đã hủy"});
        AnimatedButton btnTaiLai = new AnimatedButton("Làm mới trạng thái", ThemeConfig.PRIMARY);
        filterBar.add(ThemeConfig.createFieldLabel("Lọc trạng thái:"));
        filterBar.add(cboLocTrangThai);
        filterBar.add(btnTaiLai);

        model = new DefaultTableModel(
                new String[]{"Mã ĐT", "Mã sách", "Tên sách", "Ngày đặt", "Hạn giữ chỗ", "Trạng thái", "Ghi chú"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblDatTruoc = new JTable(model);
        tblDatTruoc.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane spDat = StyledTableHelper.wrapTable(tblDatTruoc);
        StyledTableHelper.applyStatusBadgeRenderer(tblDatTruoc, 5);

        ElevatedCardPanel tableCard = new ElevatedCardPanel("Danh sách đặt trước của bạn (Tự động cập nhật khi thư viện xử lý)");
        tableCard.getBodyContainer().add(filterBar, BorderLayout.NORTH);
        tableCard.getBodyContainer().add(spDat, BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        southPanel.setOpaque(false);
        AnimatedButton btnHuy = new AnimatedButton("Hủy đặt trước đang chờ", ThemeConfig.DANGER);
        btnHuy.setPreferredSize(new Dimension(240, 40));
        southPanel.add(btnHuy);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 12));
        centerPanel.setOpaque(false);
        centerPanel.add(formCard, BorderLayout.NORTH);
        centerPanel.add(tableCard, BorderLayout.CENTER);
        centerPanel.add(southPanel, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        btnDat.addActionListener(e -> xuLyDatTruoc());
        btnHuy.addActionListener(e -> xuLyHuyDatTruoc());
        cboLocTrangThai.addActionListener(e -> loadReservations());
        btnTaiLai.addActionListener(e -> refreshData());
    }

    public void refreshData() {
        loadBooksCombo();
        loadReservations();
    }

    private void loadBooksCombo() {
        cboSach.removeAllItems();
        listSach.clear();
        for (SachDTO s : sachBUS.getAllSach()) {
            if (s.isTrangThai()) {
                listSach.add(s);
                String tag = s.getSoLuongConLai() == 0
                        ? " [HẾT SÁCH - Có thể đặt trước]"
                        : " (Còn: " + s.getSoLuongConLai() + ")";
                cboSach.addItem(s.getMaSach() + " - " + s.getTenSach() + tag);
            }
        }
    }

    private void loadReservations() {
        int maDG = Session.getCurrentMaDocGia();
        model.setRowCount(0);
        if (maDG <= 0) {
            return;
        }
        String filter = cboLocTrangThai.getSelectedItem() != null
                ? cboLocTrangThai.getSelectedItem().toString()
                : "Tất cả";
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (DatTruocDTO dt : datTruocBUS.getByDocGia(maDG, filter)) {
            model.addRow(new Object[]{
                    dt.getMaDatTruoc(),
                    dt.getMaSach(),
                    dt.getTenSach(),
                    dt.getNgayDat() != null ? dt.getNgayDat().format(fmt) : "",
                    dt.getHanGiuCho() != null ? dt.getHanGiuCho().toString() : "-",
                    dt.getTrangThai(),
                    dt.getGhiChu() != null ? dt.getGhiChu() : ""
            });
        }
    }

    private void xuLyDatTruoc() {
        int maDG = Session.getCurrentMaDocGia();
        int idx = cboSach.getSelectedIndex();
        if (maDG <= 0 || idx < 0 || idx >= listSach.size()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn đầu sách cần đặt trước!");
            return;
        }
        SachDTO sach = listSach.get(idx);
        String msg = datTruocBUS.datTruocSach(maDG, sach.getMaSach(), 0, txtGhiChu.getText());
        if ("OK".equals(msg)) {
            JOptionPane.showMessageDialog(this, "Đăng ký đặt trước thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            txtGhiChu.setText("");
            refreshData();
        } else {
            JOptionPane.showMessageDialog(this, msg, "Không thể đặt trước", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void xuLyHuyDatTruoc() {
        int maDG = Session.getCurrentMaDocGia();
        int row = tblDatTruoc.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một yêu cầu đặt trước để hủy!");
            return;
        }
        int modelRow = tblDatTruoc.convertRowIndexToModel(row);
        int maDT = (int) model.getValueAt(modelRow, 0);
        String trangThai = String.valueOf(model.getValueAt(modelRow, 5));
        if (!"Đang chờ".equalsIgnoreCase(trangThai)) {
            JOptionPane.showMessageDialog(this,
                    "Bạn chỉ có thể tự hủy yêu cầu khi còn ở trạng thái 'Đang chờ'.\nNếu sách 'Đã có sách', vui lòng liên hệ thủ thư nếu muốn hủy giữ chỗ!",
                    "Không thể hủy", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Xác nhận hủy đặt trước #" + maDT + "?",
                "Xác nhận hủy", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String msg = datTruocBUS.huyDatTruocCuaDocGia(maDT, maDG);
            if ("OK".equals(msg)) {
                JOptionPane.showMessageDialog(this, "Đã hủy yêu cầu đặt trước!");
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, msg, "Không thể hủy", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}
