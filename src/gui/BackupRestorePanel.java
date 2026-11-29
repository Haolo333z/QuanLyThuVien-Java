package gui;

import bus.BackupRestoreBUS;
import gui.components.AnimatedButton;
import gui.components.ElevatedCardPanel;
import utils.ThemeConfig;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BackupRestorePanel extends JPanel {
    private BackupRestoreBUS backupRestoreBUS = new BackupRestoreBUS();

    private JTextField txtBackupPath;
    private JTextField txtRestorePath;
    private JLabel lblStatus;

    public BackupRestorePanel() {
        initUI();
        refreshData();
    }

    private void initUI() {
        setLayout(new BorderLayout(14, 14));
        ThemeConfig.stylePanelRoot(this);

        add(ThemeConfig.createPageTitle("SAO LƯU & PHỤC HỒI CƠ SỞ DỮ LIỆU (SQL SERVER)"), BorderLayout.NORTH);

        JPanel cardsContainer = new JPanel(new GridLayout(2, 1, 0, 14));
        cardsContainer.setOpaque(false);

        // 1. CARD SAO LƯU (.bak)
        ElevatedCardPanel backupCard = new ElevatedCardPanel(
                "1. Sao lưu cơ sở dữ liệu (Full Backup -> .bak)",
                new BorderLayout(10, 12)
        );
        backupCard.setAccentBarColor(ThemeConfig.ACCENT_EMERALD);
        backupCard.setElevationProfile(3.5f, 0.9f);

        JLabel lblBackupInfo = new JLabel(
                "<html>Lưu ý: SQL Server ghi file trực tiếp từ tiến trình dịch vụ (<i>NT Service\\MSSQLSERVER</i>). "
                + "Nên dùng thư mục Backup mặc định của SQL Server hoặc ổ đĩa cục bộ có quyền ghi.</html>"
        );
        lblBackupInfo.setForeground(ThemeConfig.TEXT_SECONDARY);

        JPanel backupInputRow = new JPanel(new BorderLayout(10, 0));
        backupInputRow.setOpaque(false);
        txtBackupPath = new JTextField();
        txtBackupPath.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        AnimatedButton btnBrowseBackup = new AnimatedButton("Chọn nơi lưu...", ThemeConfig.NEUTRAL);
        AnimatedButton btnBackup = new AnimatedButton("Sao lưu CSDL ngay", ThemeConfig.ACCENT_EMERALD);

        JPanel backupActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        backupActions.setOpaque(false);
        backupActions.add(btnBrowseBackup);
        backupActions.add(btnBackup);

        backupInputRow.add(ThemeConfig.createFieldLabel("Đường dẫn file .bak:"), BorderLayout.WEST);
        backupInputRow.add(txtBackupPath, BorderLayout.CENTER);
        backupInputRow.add(backupActions, BorderLayout.EAST);

        backupCard.getBodyContainer().add(lblBackupInfo, BorderLayout.NORTH);
        backupCard.getBodyContainer().add(backupInputRow, BorderLayout.CENTER);

        // 2. CARD PHỤC HỒI (.bak)
        ElevatedCardPanel restoreCard = new ElevatedCardPanel(
                "2. Phục hồi cơ sở dữ liệu từ file .bak (Restore)",
                new BorderLayout(10, 12)
        );
        restoreCard.setAccentBarColor(ThemeConfig.DANGER);
        restoreCard.setElevationProfile(3.5f, 0.9f);

        JLabel lblRestoreWarn = new JLabel(
                "<html><b style='color:#DC2626;'>CẢNH BÁO QUAN TRỌNG:</b> Thao tác phục hồi sẽ ngắt tạm thời các kết nối đang mở tới "
                + "<b>LibraryManagementDB</b> và <b>GHI ĐÈ TOÀN BỘ</b> dữ liệu hiện tại bằng dữ liệu tại thời điểm sao lưu!</html>"
        );

        JPanel restoreInputRow = new JPanel(new BorderLayout(10, 0));
        restoreInputRow.setOpaque(false);
        txtRestorePath = new JTextField();
        txtRestorePath.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        AnimatedButton btnBrowseRestore = new AnimatedButton("Chọn file .bak...", ThemeConfig.NEUTRAL);
        AnimatedButton btnRestore = new AnimatedButton("Phục hồi CSDL", ThemeConfig.DANGER);

        JPanel restoreActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        restoreActions.setOpaque(false);
        restoreActions.add(btnBrowseRestore);
        restoreActions.add(btnRestore);

        restoreInputRow.add(ThemeConfig.createFieldLabel("File sao lưu (.bak):"), BorderLayout.WEST);
        restoreInputRow.add(txtRestorePath, BorderLayout.CENTER);
        restoreInputRow.add(restoreActions, BorderLayout.EAST);

        restoreCard.getBodyContainer().add(lblRestoreWarn, BorderLayout.NORTH);
        restoreCard.getBodyContainer().add(restoreInputRow, BorderLayout.CENTER);

        cardsContainer.add(backupCard);
        cardsContainer.add(restoreCard);

        ElevatedCardPanel statusCard = new ElevatedCardPanel(new BorderLayout());
        statusCard.setContentPadding(10, 14, 10, 14);
        lblStatus = new JLabel("Sẵn sàng.");
        lblStatus.setFont(ThemeConfig.FONT_BODY_BOLD);
        lblStatus.setForeground(ThemeConfig.TEXT_PRIMARY);
        statusCard.getBodyContainer().add(lblStatus, BorderLayout.CENTER);

        JPanel wrapper = new JPanel(new BorderLayout(0, 14));
        wrapper.setOpaque(false);
        wrapper.add(cardsContainer, BorderLayout.NORTH);
        wrapper.add(statusCard, BorderLayout.CENTER);

        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(false);
        outer.add(wrapper, BorderLayout.NORTH);

        add(outer, BorderLayout.CENTER);

        btnBrowseBackup.addActionListener(e -> chooseBackupFile());
        btnBrowseRestore.addActionListener(e -> chooseRestoreFile());
        btnBackup.addActionListener(e -> xuLyBackup());
        btnRestore.addActionListener(e -> xuLyRestore());
    }

    public void refreshData() {
        String defaultDir = backupRestoreBUS.getDefaultBackupDir();
        if (defaultDir != null && !defaultDir.isEmpty()) {
            String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm"));
            File suggested = new File(defaultDir, "LibraryManagementDB_" + ts + ".bak");
            txtBackupPath.setText(suggested.getAbsolutePath());
        }
    }

    private void chooseBackupFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chọn vị trí lưu file Backup (.bak)");
        chooser.setFileFilter(new FileNameExtensionFilter("SQL Server Backup (*.bak)", "bak"));
        if (!txtBackupPath.getText().trim().isEmpty()) {
            chooser.setSelectedFile(new File(txtBackupPath.getText().trim()));
        }
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String path = chooser.getSelectedFile().getAbsolutePath();
            if (!path.toLowerCase().endsWith(".bak")) {
                path += ".bak";
            }
            txtBackupPath.setText(path);
        }
    }

    private void chooseRestoreFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chọn file Backup (.bak) để phục hồi");
        chooser.setFileFilter(new FileNameExtensionFilter("SQL Server Backup (*.bak)", "bak"));
        String defaultDir = backupRestoreBUS.getDefaultBackupDir();
        if (defaultDir != null && !defaultDir.isEmpty()) {
            File dir = new File(defaultDir);
            if (dir.exists()) {
                chooser.setCurrentDirectory(dir);
            }
        }
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            txtRestorePath.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void xuLyBackup() {
        String path = txtBackupPath.getText().trim();
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Xác nhận sao lưu toàn bộ CSDL LibraryManagementDB tới:\n" + path,
                "Xác nhận sao lưu",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        String res = backupRestoreBUS.backupDatabase(path);
        setCursor(Cursor.getDefaultCursor());

        if (res != null && res.startsWith("OK:")) {
            String savedPath = res.substring(3);
            lblStatus.setForeground(ThemeConfig.ACCENT_EMERALD);
            lblStatus.setText("Sao lưu thành công: " + savedPath);
            JOptionPane.showMessageDialog(this, "Sao lưu CSDL thành công!\nFile: " + savedPath,
                    "Hoàn tất sao lưu", JOptionPane.INFORMATION_MESSAGE);
            refreshData();
        } else {
            lblStatus.setForeground(ThemeConfig.DANGER);
            lblStatus.setText(res);
            JOptionPane.showMessageDialog(this, res, "Lỗi sao lưu CSDL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyRestore() {
        String path = txtRestorePath.getText().trim();
        int confirm1 = JOptionPane.showConfirmDialog(
                this,
                "CẢNH BÁO: Phục hồi từ file:\n" + path
                        + "\n\nToàn bộ dữ liệu hiện tại trong LibraryManagementDB sẽ bị GHI ĐÈ.\nBạn có chắc chắn muốn tiếp tục?",
                "Xác nhận phục hồi CSDL",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm1 != JOptionPane.YES_OPTION) {
            return;
        }

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        String res = backupRestoreBUS.restoreDatabase(path);
        setCursor(Cursor.getDefaultCursor());

        if ("OK".equals(res)) {
            lblStatus.setForeground(ThemeConfig.ACCENT_EMERALD);
            lblStatus.setText("Phục hồi CSDL thành công từ: " + path);
            JOptionPane.showMessageDialog(this,
                    "Phục hồi CSDL thành công!\nVui lòng làm mới dữ liệu hoặc chuyển tab để cập nhật trạng thái mới nhất.",
                    "Hoàn tất phục hồi", JOptionPane.INFORMATION_MESSAGE);
        } else {
            lblStatus.setForeground(ThemeConfig.DANGER);
            lblStatus.setText(res);
            JOptionPane.showMessageDialog(this, res, "Lỗi phục hồi CSDL", JOptionPane.ERROR_MESSAGE);
        }
    }
}
