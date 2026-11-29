package gui;

import bus.QuyDinhBUS;
import dto.QuyDinhDTO;
import gui.components.AnimatedButton;
import gui.components.ElevatedCardPanel;
import utils.ThemeConfig;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class QuyDinhPanel extends JPanel {
    private QuyDinhBUS quyDinhBUS = new QuyDinhBUS();

    private JTextField txtSoNgayMuon;
    private JTextField txtSoNgayGiaHan;
    private JTextField txtSoLanGiaHanToiDa;
    private JTextField txtSoSachToiDa;
    private JTextField txtPhatTreMoiNgay;
    private JTextField txtPhatHuHong;
    private JTextField txtPhatMatSach;
    private int currentMaQuyDinh = 1;

    public QuyDinhPanel() {
        initUI();
        refreshData();
    }

    private void initUI() {
        setLayout(new BorderLayout(14, 14));
        ThemeConfig.stylePanelRoot(this);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(ThemeConfig.createPageTitle("QUY ĐỊNH & MỨC PHẠT THƯ VIỆN"), BorderLayout.WEST);

        ElevatedCardPanel mainCard = new ElevatedCardPanel(
                "Cấu hình tham số vận hành (Áp dụng cho toàn hệ thống)",
                new BorderLayout(16, 14)
        );

        JPanel gridContainer = new JPanel(new GridLayout(1, 2, 18, 0));
        gridContainer.setOpaque(false);

        // Nhóm 1: Mượn & Gia hạn
        ElevatedCardPanel loanRulesCard = new ElevatedCardPanel("1. Quy định Mượn & Gia hạn", new GridLayout(4, 2, 12, 14));
        loanRulesCard.setAccentBarColor(ThemeConfig.PRIMARY);
        loanRulesCard.setElevationProfile(3.6f, 1.0f);

        txtSoNgayMuon = createInputField();
        txtSoNgayGiaHan = createInputField();
        txtSoLanGiaHanToiDa = createInputField();
        txtSoSachToiDa = createInputField();

        JPanel loanBody = loanRulesCard.getBodyContainer();
        loanBody.add(ThemeConfig.createFieldLabel("Số ngày mượn mặc định:"));
        loanBody.add(txtSoNgayMuon);
        loanBody.add(ThemeConfig.createFieldLabel("Số ngày gia hạn / lần:"));
        loanBody.add(txtSoNgayGiaHan);
        loanBody.add(ThemeConfig.createFieldLabel("Số lần gia hạn tối đa:"));
        loanBody.add(txtSoLanGiaHanToiDa);
        loanBody.add(ThemeConfig.createFieldLabel("Số cuốn mượn tối đa / ĐG:"));
        loanBody.add(txtSoSachToiDa);

        // Nhóm 2: Mức phạt
        ElevatedCardPanel fineRulesCard = new ElevatedCardPanel("2. Quy định Mức phạt (VNĐ)", new GridLayout(4, 2, 12, 14));
        fineRulesCard.setAccentBarColor(ThemeConfig.ACCENT_AMBER);
        fineRulesCard.setElevationProfile(3.6f, 1.0f);

        txtPhatTreMoiNgay = createInputField();
        txtPhatHuHong = createInputField();
        txtPhatMatSach = createInputField();

        JPanel fineBody = fineRulesCard.getBodyContainer();
        fineBody.add(ThemeConfig.createFieldLabel("Phạt trễ hạn mỗi ngày (VNĐ):"));
        fineBody.add(txtPhatTreMoiNgay);
        fineBody.add(ThemeConfig.createFieldLabel("Phạt sách hư hỏng (VNĐ/cuốn):"));
        fineBody.add(txtPhatHuHong);
        fineBody.add(ThemeConfig.createFieldLabel("Phạt mất sách (VNĐ/cuốn):"));
        fineBody.add(txtPhatMatSach);
        fineBody.add(new JLabel(""));
        fineBody.add(new JLabel(""));

        gridContainer.add(loanRulesCard);
        gridContainer.add(fineRulesCard);

        JLabel lblNote = new JLabel(
                "Lưu ý: Quy định mới áp dụng cho các lượt mượn, gia hạn và trả sách thực hiện sau khi lưu; không hồi tố các phiếu đã hoàn tất."
        );
        lblNote.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        lblNote.setForeground(ThemeConfig.TEXT_SECONDARY);
        lblNote.setBorder(new EmptyBorder(6, 4, 4, 4));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        buttonPanel.setOpaque(false);

        AnimatedButton btnMacDinh = new AnimatedButton("Điền giá trị mặc định", ThemeConfig.NEUTRAL);
        AnimatedButton btnTaiLai = new AnimatedButton("Tải lại từ CSDL", ThemeConfig.INFO);
        AnimatedButton btnLuu = new AnimatedButton("Lưu quy định", ThemeConfig.ACCENT_EMERALD);

        buttonPanel.add(btnMacDinh);
        buttonPanel.add(btnTaiLai);
        buttonPanel.add(btnLuu);

        JPanel bottomCard = new JPanel(new BorderLayout(0, 8));
        bottomCard.setOpaque(false);
        bottomCard.add(lblNote, BorderLayout.NORTH);
        bottomCard.add(buttonPanel, BorderLayout.SOUTH);

        mainCard.getBodyContainer().add(gridContainer, BorderLayout.CENTER);
        mainCard.getBodyContainer().add(bottomCard, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(mainCard, BorderLayout.NORTH);

        add(topPanel, BorderLayout.NORTH);
        add(wrapper, BorderLayout.CENTER);

        btnTaiLai.addActionListener(e -> refreshData());
        btnMacDinh.addActionListener(e -> fillForm(new QuyDinhDTO()));
        btnLuu.addActionListener(e -> xuLyLuuQuyDinh());
    }

    public void refreshData() {
        fillForm(quyDinhBUS.getQuyDinh());
    }

    private void fillForm(QuyDinhDTO qd) {
        currentMaQuyDinh = qd.getMaQuyDinh() > 0 ? qd.getMaQuyDinh() : 1;
        txtSoNgayMuon.setText(String.valueOf(qd.getSoNgayMuonMacDinh()));
        txtSoNgayGiaHan.setText(String.valueOf(qd.getSoNgayGiaHanMacDinh()));
        txtSoLanGiaHanToiDa.setText(String.valueOf(qd.getSoLanGiaHanToiDa()));
        txtSoSachToiDa.setText(String.valueOf(qd.getSoSachToiDa()));
        txtPhatTreMoiNgay.setText(String.valueOf(qd.getPhatTreMoiNgay()));
        txtPhatHuHong.setText(String.valueOf(qd.getPhatHuHong()));
        txtPhatMatSach.setText(String.valueOf(qd.getPhatMatSach()));
    }

    private void xuLyLuuQuyDinh() {
        try {
            QuyDinhDTO qd = new QuyDinhDTO();
            qd.setMaQuyDinh(currentMaQuyDinh);
            qd.setSoNgayMuonMacDinh(Integer.parseInt(txtSoNgayMuon.getText().trim()));
            qd.setSoNgayGiaHanMacDinh(Integer.parseInt(txtSoNgayGiaHan.getText().trim()));
            qd.setSoLanGiaHanToiDa(Integer.parseInt(txtSoLanGiaHanToiDa.getText().trim()));
            qd.setSoSachToiDa(Integer.parseInt(txtSoSachToiDa.getText().trim()));
            qd.setPhatTreMoiNgay(Long.parseLong(txtPhatTreMoiNgay.getText().trim()));
            qd.setPhatHuHong(Long.parseLong(txtPhatHuHong.getText().trim()));
            qd.setPhatMatSach(Long.parseLong(txtPhatMatSach.getText().trim()));

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Xác nhận lưu thay đổi quy định thư viện?",
                    "Xác nhận lưu",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            String msg = quyDinhBUS.updateQuyDinh(qd);
            if ("OK".equals(msg)) {
                JOptionPane.showMessageDialog(this, "Đã lưu quy định thư viện thành công!",
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, msg, "Không thể lưu", JOptionPane.WARNING_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Tất cả các trường quy định phải là số nguyên hợp lệ!",
                    "Sai định dạng số", JOptionPane.WARNING_MESSAGE);
        }
    }

    private JTextField createInputField() {
        JTextField txt = new JTextField();
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        return txt;
    }
}
