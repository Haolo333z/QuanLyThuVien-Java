package gui;

import bus.DocGiaBUS;
import bus.NhanVienBUS;
import dto.DocGiaDTO;
import dto.NhanVienDTO;
import gui.components.AnimatedButton;
import gui.components.ElevatedCardPanel;
import gui.components.SidebarNavButton;
import gui.components.TransitionContainerPanel;
import utils.Session;
import utils.ThemeConfig;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {
    private TransitionContainerPanel contentPanel;
    private final List<SidebarNavButton> navButtons = new ArrayList<>();

    private AnimatedButton btnDoiMatKhau;
    private AnimatedButton btnDangXuat;

    // Staff panels
    private ThongKePanel thongKePanel;
    private SachPanel sachPanel;
    private DocGiaPanel docGiaPanel;
    private MuonTraPanel muonTraPanel;
    private NhanVienPanel nhanVienPanel;
    private QuyDinhPanel quyDinhPanel;
    private NhatKyPanel nhatKyPanel;
    private BackupRestorePanel backupRestorePanel;

    // Reader portal panels
    private DocGiaOpacPanel docGiaOpacPanel;
    private DocGiaDatTruocPanel docGiaDatTruocPanel;
    private DocGiaHoSoPanel docGiaHoSoPanel;

    private String hoTen;
    private String vaiTro; // "Admin", "ThuThu", hoặc "DocGia"
    private String vaiTroDisplay;

    public MainFrame(NhanVienDTO currentUser) {
        ThemeConfig.applyGlobalTheme();
        if (currentUser != null) {
            Session.setCurrentUser(currentUser);
            this.hoTen = currentUser.getHoTen();
            this.vaiTro = currentUser.getVaiTro();
            this.vaiTroDisplay = "Admin".equalsIgnoreCase(this.vaiTro) ? "Quản trị viên (Admin)" : "Thủ thư";
        } else {
            this.hoTen = "Người dùng";
            this.vaiTro = "ThuThu";
            this.vaiTroDisplay = "Thủ thư";
        }
        initUI();
    }

    public MainFrame(DocGiaDTO currentDocGia) {
        ThemeConfig.applyGlobalTheme();
        if (currentDocGia != null) {
            Session.setCurrentDocGia(currentDocGia);
            this.hoTen = currentDocGia.getHoTen();
            this.vaiTro = "DocGia";
            this.vaiTroDisplay = "Độc giả (Mã ĐG: " + currentDocGia.getMaDocGia() + ")";
        } else {
            this.hoTen = "Độc giả";
            this.vaiTro = "DocGia";
            this.vaiTroDisplay = "Độc giả";
        }
        initUI();
    }

    public MainFrame(String hoTen, String vaiTro) {
        ThemeConfig.applyGlobalTheme();
        this.hoTen = hoTen;
        this.vaiTro = vaiTro;
        this.vaiTroDisplay = vaiTro;
        initUI();
    }

    private void initUI() {
        boolean isDocGia = "DocGia".equalsIgnoreCase(vaiTro);
        boolean isAdmin = "Admin".equalsIgnoreCase(vaiTro);

        setTitle(isDocGia ? "Cổng Độc Giả - Hệ Thống Quản Lý Thư Viện" : "Hệ Thống Quản Lý Thư Viện");
        setSize(1280, 760);
        setMinimumSize(new Dimension(1080, 660));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // 1. SIDEBAR GRADIENT DỌC (#1E3A8A -> #172554)
        JPanel sidebar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                        0, 0, ThemeConfig.PRIMARY,
                        0, getHeight(), ThemeConfig.PRIMARY_DARK
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        sidebar.setPreferredSize(new Dimension(248, 0));

        // Header Sidebar
        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(255, 255, 255, 30)),
                new EmptyBorder(24, 20, 18, 18)
        ));

        JLabel lblAppTitle = new JLabel(isDocGia ? "CỔNG ĐỘC GIẢ" : "QUẢN LÝ THƯ VIỆN");
        lblAppTitle.setForeground(Color.WHITE);
        lblAppTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblAppTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblUser = new JLabel("Xin chào: " + hoTen);
        lblUser.setForeground(new Color(226, 232, 240));
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblUser.setBorder(new EmptyBorder(10, 0, 3, 0));
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblRole = new JLabel("Vai trò: " + vaiTroDisplay);
        lblRole.setForeground(ThemeConfig.ACCENT_CYAN);
        lblRole.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblRole.setAlignmentX(Component.LEFT_ALIGNMENT);

        headerPanel.add(lblAppTitle);
        headerPanel.add(lblUser);
        headerPanel.add(lblRole);

        // Danh sách menu động theo vai trò
        JPanel menuPanel = new JPanel();
        menuPanel.setOpaque(false);
        menuPanel.setBorder(new EmptyBorder(14, 14, 10, 14));

        contentPanel = new TransitionContainerPanel();
        navButtons.clear();

        if (isDocGia) {
            menuPanel.setLayout(new GridLayout(6, 1, 0, 8));
            docGiaOpacPanel = new DocGiaOpacPanel();
            docGiaDatTruocPanel = new DocGiaDatTruocPanel();
            docGiaHoSoPanel = new DocGiaHoSoPanel();

            contentPanel.addCard(docGiaOpacPanel, "DG_OPAC");
            contentPanel.addCard(docGiaDatTruocPanel, "DG_DAT_TRUOC");
            contentPanel.addCard(docGiaHoSoPanel, "DG_HO_SO");

            addMenuTab(menuPanel, "Tra cứu sách (OPAC)", "DG_OPAC", () -> docGiaOpacPanel.refreshData());
            addMenuTab(menuPanel, "Đặt trước sách", "DG_DAT_TRUOC", () -> docGiaDatTruocPanel.refreshData());
            addMenuTab(menuPanel, "Thẻ & Lịch sử mượn", "DG_HO_SO", () -> docGiaHoSoPanel.refreshData());
        } else if (isAdmin) {
            menuPanel.setLayout(new GridLayout(8, 1, 0, 8));

            thongKePanel = new ThongKePanel();
            sachPanel = new SachPanel();
            docGiaPanel = new DocGiaPanel();
            muonTraPanel = new MuonTraPanel();
            nhanVienPanel = new NhanVienPanel();
            quyDinhPanel = new QuyDinhPanel();
            nhatKyPanel = new NhatKyPanel();
            backupRestorePanel = new BackupRestorePanel();

            contentPanel.addCard(thongKePanel, "THONG_KE");
            contentPanel.addCard(sachPanel, "SACH");
            contentPanel.addCard(docGiaPanel, "DOC_GIA");
            contentPanel.addCard(muonTraPanel, "MUON_TRA");
            contentPanel.addCard(nhanVienPanel, "NHAN_VIEN");
            contentPanel.addCard(quyDinhPanel, "QUY_DINH");
            contentPanel.addCard(nhatKyPanel, "NHAT_KY");
            contentPanel.addCard(backupRestorePanel, "SAO_LUU");

            addMenuTab(menuPanel, "Thống kê & Tổng quan", "THONG_KE", () -> thongKePanel.refreshData());
            addMenuTab(menuPanel, "Quản lý Sách", "SACH", () -> sachPanel.refreshData());
            addMenuTab(menuPanel, "Quản lý Độc giả", "DOC_GIA", () -> docGiaPanel.refreshData());
            addMenuTab(menuPanel, "Mượn / Trả sách", "MUON_TRA", () -> muonTraPanel.refreshData());
            addMenuTab(menuPanel, "Quản lý Nhân viên", "NHAN_VIEN", () -> nhanVienPanel.refreshData());
            addMenuTab(menuPanel, "Quy định thư viện", "QUY_DINH", () -> quyDinhPanel.refreshData());
            addMenuTab(menuPanel, "Nhật ký hệ thống", "NHAT_KY", () -> nhatKyPanel.refreshData());
            addMenuTab(menuPanel, "Sao lưu / Phục hồi", "SAO_LUU", () -> backupRestorePanel.refreshData());
        } else {
            // Thủ thư: chỉ hiển thị & khởi tạo các màn hình tương ứng nhiệm vụ được Admin giao
            List<Runnable> tabBuilders = new ArrayList<>();
            if (Session.hasPermission(NhanVienDTO.PERM_THONG_KE)) {
                tabBuilders.add(() -> {
                    thongKePanel = new ThongKePanel();
                    contentPanel.addCard(thongKePanel, "THONG_KE");
                    addMenuTab(menuPanel, "Thống kê & Tổng quan", "THONG_KE", () -> thongKePanel.refreshData());
                });
            }
            if (Session.hasPermission(NhanVienDTO.PERM_QUAN_LY_SACH)) {
                tabBuilders.add(() -> {
                    sachPanel = new SachPanel();
                    contentPanel.addCard(sachPanel, "SACH");
                    addMenuTab(menuPanel, "Quản lý Sách", "SACH", () -> sachPanel.refreshData());
                });
            }
            if (Session.hasPermission(NhanVienDTO.PERM_QUAN_LY_DOC_GIA)) {
                tabBuilders.add(() -> {
                    docGiaPanel = new DocGiaPanel();
                    contentPanel.addCard(docGiaPanel, "DOC_GIA");
                    addMenuTab(menuPanel, "Quản lý Độc giả", "DOC_GIA", () -> docGiaPanel.refreshData());
                });
            }
            if (Session.hasPermission(NhanVienDTO.PERM_MUON_TRA)) {
                tabBuilders.add(() -> {
                    muonTraPanel = new MuonTraPanel();
                    contentPanel.addCard(muonTraPanel, "MUON_TRA");
                    addMenuTab(menuPanel, "Mượn / Trả sách", "MUON_TRA", () -> muonTraPanel.refreshData());
                });
            }

            menuPanel.setLayout(new GridLayout(Math.max(6, tabBuilders.size()), 1, 0, 8));
            for (Runnable builder : tabBuilders) {
                builder.run();
            }

            if (navButtons.isEmpty()) {
                contentPanel.addCard(createNoPermissionPanel(), "NO_PERMISSION");
            }
        }

        if (!navButtons.isEmpty()) {
            navButtons.get(0).setActive(true);
        }

        // Footer: Đổi mật khẩu & Đăng xuất
        JPanel footerPanel = new JPanel(new GridLayout(2, 1, 0, 8));
        footerPanel.setOpaque(false);
        footerPanel.setBorder(new EmptyBorder(12, 14, 18, 14));

        btnDoiMatKhau = new AnimatedButton("Đổi mật khẩu", ThemeConfig.NEUTRAL);
        btnDoiMatKhau.setPreferredSize(new Dimension(0, 38));

        btnDangXuat = new AnimatedButton("Đăng xuất", ThemeConfig.DANGER);
        btnDangXuat.setPreferredSize(new Dimension(0, 40));

        footerPanel.add(btnDoiMatKhau);
        footerPanel.add(btnDangXuat);

        sidebar.add(headerPanel, BorderLayout.NORTH);
        sidebar.add(menuPanel, BorderLayout.CENTER);
        sidebar.add(footerPanel, BorderLayout.SOUTH);

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
        SwingUtilities.invokeLater(contentPanel::playEntrance);

        btnDoiMatKhau.addActionListener(e -> xuLyDoiMatKhau());

        btnDangXuat.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Bạn có chắc chắn muốn đăng xuất?",
                    "Xác nhận đăng xuất",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                Session.clear();
                dispose();
                new LoginFrame().setVisible(true);
            }
        });
    }

    private JPanel createNoPermissionPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(ThemeConfig.BG_MAIN);
        wrapper.setBorder(new EmptyBorder(24, 24, 24, 24));

        ElevatedCardPanel card = new ElevatedCardPanel("Thông báo phân quyền", new BorderLayout(10, 12));
        card.setAccentBarColor(ThemeConfig.ACCENT_AMBER);
        card.setPreferredSize(new Dimension(560, 190));

        JLabel lblMain = new JLabel(
                "<html><div style='text-align:center;'>"
                + "Tài khoản của bạn hiện chưa được Admin phân công nhiệm vụ nào.<br/>"
                + "Vui lòng liên hệ Quản trị viên."
                + "</div></html>",
                SwingConstants.CENTER
        );
        lblMain.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblMain.setForeground(ThemeConfig.TEXT_PRIMARY);

        JLabel lblSub = new JLabel(
                "Bạn vẫn có thể Đổi mật khẩu hoặc Đăng xuất bằng các nút ở thanh bên trái.",
                SwingConstants.CENTER
        );
        lblSub.setFont(ThemeConfig.FONT_BODY);
        lblSub.setForeground(ThemeConfig.TEXT_SECONDARY);

        card.getBodyContainer().add(lblMain, BorderLayout.CENTER);
        card.getBodyContainer().add(lblSub, BorderLayout.SOUTH);
        wrapper.add(card);
        return wrapper;
    }

    private void addMenuTab(JPanel menuPanel, String text, String cardKey, Runnable onShow) {
        SidebarNavButton btn = new SidebarNavButton(text);
        navButtons.add(btn);
        btn.addActionListener(e -> {
            for (SidebarNavButton item : navButtons) {
                item.setActive(item == btn);
            }
            menuPanel.repaint();
            if (onShow != null) {
                onShow.run();
            }
            contentPanel.showCard(cardKey);
        });
        menuPanel.add(btn);
    }

    private void xuLyDoiMatKhau() {
        boolean isDocGia = Session.isDocGia();
        int accountId = isDocGia ? Session.getCurrentMaDocGia() : Session.getCurrentMaNV();
        if (accountId <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Phiên đăng nhập không hợp lệ! Vui lòng đăng nhập lại.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JPasswordField txtOld = new JPasswordField();
        JPasswordField txtNew = new JPasswordField();
        JPasswordField txtConfirm = new JPasswordField();

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.setPreferredSize(new Dimension(350, 110));
        form.add(new JLabel("Mật khẩu hiện tại:"));
        form.add(txtOld);
        form.add(new JLabel("Mật khẩu mới (>= 6 ký tự):"));
        form.add(txtNew);
        form.add(new JLabel("Xác nhận mật khẩu mới:"));
        form.add(txtConfirm);

        int option = JOptionPane.showConfirmDialog(
                this,
                form,
                isDocGia ? "Đổi mật khẩu tài khoản Độc giả" : "Đổi mật khẩu cá nhân",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (option == JOptionPane.OK_OPTION) {
            String oldPass = new String(txtOld.getPassword());
            String newPass = new String(txtNew.getPassword());
            String confirmPass = new String(txtConfirm.getPassword());

            String msg = isDocGia
                    ? new DocGiaBUS().doiMatKhau(accountId, oldPass, newPass, confirmPass)
                    : new NhanVienBUS().doiMatKhau(accountId, oldPass, newPass, confirmPass);

            if ("OK".equals(msg)) {
                JOptionPane.showMessageDialog(this, "Đổi mật khẩu thành công!",
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, msg, "Không thể đổi mật khẩu", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        ThemeConfig.applyGlobalTheme();
        SwingUtilities.invokeLater(() -> {
            NhanVienDTO demoUser = new NhanVienDTO(1, "Lê Hữu Hào", "admin", "", "Admin", "", "", true);
            new MainFrame(demoUser).setVisible(true);
        });
    }
}
