package gui;

import bus.NhanVienBUS;
import dto.NhanVienDTO;
import gui.components.AnimatedButton;
import gui.components.ElevatedCardPanel;
import utils.Session;
import utils.ThemeConfig;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class LoginFrame extends JFrame {
    private JLabel lblUser;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private AnimatedButton btnLogin;
    private NhanVienBUS nhanVienBUS = new NhanVienBUS();

    public LoginFrame() {
        ThemeConfig.applyGlobalTheme();
        initUI();
    }

    private void initUI() {
        setTitle("Đăng Nhập - Hệ Thống Quản Lý Thư Viện");
        setSize(780, 470);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        FadeContainer root = new FadeContainer(new BorderLayout());
        root.setBackground(ThemeConfig.BG_MAIN);

        // 1. PANEL TRÁI (Gradient Deep Indigo -> Dark Slate + Icon Sách nổi 3D chuyển động nhẹ)
        JPanel brandPanel = new JPanel(new BorderLayout()) {
            private double phase = 0.0;
            private final Timer floatTimer = new Timer(24, ev -> {
                phase += 0.055;
                if (phase > Math.PI * 2) phase -= Math.PI * 2;
                repaint();
            });
            {
                floatTimer.start();
            }

            @Override
            public void removeNotify() {
                floatTimer.stop();
                super.removeNotify();
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(
                        0, 0, ThemeConfig.PRIMARY,
                        0, getHeight(), ThemeConfig.SIDEBAR_DEEP
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                double drift = Math.sin(phase) * 4.0;

                // Vòng tròn trang trí chuyển động nhẹ tạo chiều sâu 3D
                g2.setColor(new Color(255, 255, 255, 16));
                g2.fillOval(-50, Math.round((float) (-40 + drift)), 200, 200);
                g2.fillOval(getWidth() - 120, Math.round((float) (getHeight() - 140 - drift)), 220, 220);

                // Vẽ biểu tượng quyển sách cách điệu 3D lơ lửng nhẹ
                int cx = getWidth() / 2;
                int cy = Math.round((float) (135 + Math.sin(phase) * 3.0));
                g2.setColor(new Color(15, 23, 42, 48));
                g2.fillOval(cx - 34, 178, 68, 12);

                g2.setColor(new Color(255, 255, 255, 28));
                g2.fillOval(cx - 44, cy - 44, 88, 88);

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new RoundRectangle2D.Float(cx - 24, cy - 16, 22, 32, 4, 4));
                g2.draw(new RoundRectangle2D.Float(cx + 2, cy - 16, 22, 32, 4, 4));
                g2.setColor(ThemeConfig.ACCENT_AMBER);
                g2.fillRoundRect(cx - 3, cy - 18, 6, 36, 3, 3);

                g2.dispose();
            }
        };
        brandPanel.setPreferredSize(new Dimension(285, 0));
        brandPanel.setBorder(new EmptyBorder(210, 24, 30, 24));

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));

        JLabel lblBrand = new JLabel("QUẢN LÝ THƯ VIỆN");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("<html><div style='text-align:center; color:#CBD5E1;'>"
                + "Nền tảng vận hành nội bộ thư viện,<br/>quản lý mượn – trả & kho sách</div></html>");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setBorder(new EmptyBorder(10, 0, 0, 0));
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        brandText.add(lblBrand);
        brandText.add(lblSub);
        brandPanel.add(brandText, BorderLayout.CENTER);

        // 2. PANEL PHẢI (Card nổi 2.5D chứa form đăng nhập nội bộ)
        JPanel rightWrapper = new JPanel(new GridBagLayout());
        rightWrapper.setBackground(ThemeConfig.BG_MAIN);
        rightWrapper.setBorder(new EmptyBorder(24, 28, 24, 28));

        ElevatedCardPanel formCard = new ElevatedCardPanel(new BorderLayout(0, 16));
        formCard.setPreferredSize(new Dimension(405, 335));
        formCard.setContentPadding(24, 24, 24, 24);
        formCard.setElevationProfile(4.0f, 1.0f);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 3));
        titleBox.setOpaque(false);
        JLabel lblTitle = new JLabel("ĐĂNG NHẬP HỆ THỐNG");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(ThemeConfig.TEXT_PRIMARY);
        JLabel lblHint = new JLabel("Nhập thông tin tài khoản nhân viên để tiếp tục");
        lblHint.setFont(ThemeConfig.FONT_SMALL);
        lblHint.setForeground(ThemeConfig.TEXT_SECONDARY);
        titleBox.add(lblTitle);
        titleBox.add(lblHint);

        JPanel formPanel = new JPanel(new GridLayout(4, 1, 0, 8));
        formPanel.setOpaque(false);

        lblUser = ThemeConfig.createFieldLabel("Tên đăng nhập:");
        txtUsername = new JTextField();
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUsername.putClientProperty("JTextField.placeholderText", "Nhập tên đăng nhập...");

        JLabel lblPass = ThemeConfig.createFieldLabel("Mật khẩu:");
        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.putClientProperty("JTextField.placeholderText", "Nhập mật khẩu...");

        formPanel.add(lblUser);
        formPanel.add(txtUsername);
        formPanel.add(lblPass);
        formPanel.add(txtPassword);

        btnLogin = new AnimatedButton("Đăng nhập ngay", ThemeConfig.PRIMARY);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setPreferredSize(new Dimension(0, 42));

        JPanel cardBody = formCard.getBodyContainer();
        cardBody.add(titleBox, BorderLayout.NORTH);
        cardBody.add(formPanel, BorderLayout.CENTER);
        cardBody.add(btnLogin, BorderLayout.SOUTH);

        rightWrapper.add(formCard);

        root.add(brandPanel, BorderLayout.WEST);
        root.add(rightWrapper, BorderLayout.CENTER);
        setContentPane(root);

        btnLogin.addActionListener(e -> xuLyDangNhap());
        getRootPane().setDefaultButton(btnLogin);
        ThemeConfig.applyInputMotion(formPanel);

        // Chạy hiệu ứng Fade-in mượt khi mở cửa sổ
        SwingUtilities.invokeLater(root::startFadeIn);
    }

    private void xuLyDangNhap() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu!",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Chỉ xác thực tài khoản nội bộ trong bảng NhanVien (Admin / ThuThu), tự động nhận diện vai trò từ CSDL
        NhanVienDTO nv = nhanVienBUS.dangNhap(user, pass);
        if (nv != null) {
            Session.setCurrentUser(nv);
            JOptionPane.showMessageDialog(this, "Đăng nhập thành công! Xin chào " + nv.getHoTen());
            dispose();
            new MainFrame(nv).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Sai tên đăng nhập, mật khẩu hoặc tài khoản không có quyền truy cập!",
                    "Đăng nhập thất bại", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class FadeContainer extends JPanel {
        private float alpha = 0f;
        private int slideY = 12;
        private Timer fadeTimer;

        public FadeContainer(LayoutManager layout) {
            super(layout);
        }

        public void startFadeIn() {
            if (fadeTimer != null && fadeTimer.isRunning()) {
                fadeTimer.stop();
            }
            alpha = 0.08f;
            slideY = 12;
            long start = System.currentTimeMillis();
            fadeTimer = new Timer(16, e -> {
                float t = Math.min(1f, (System.currentTimeMillis() - start) / 260f);
                float eased = 1f - (float) Math.pow(1f - t, 3);
                alpha = 0.08f + 0.92f * eased;
                slideY = Math.round(12f * (1f - eased));
                repaint();
                if (t >= 1f) {
                    alpha = 1f;
                    slideY = 0;
                    fadeTimer.stop();
                }
            });
            fadeTimer.start();
        }

        @Override
        public void paint(Graphics g) {
            if (alpha >= 0.99f && slideY == 0) {
                super.paint(g);
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(ThemeConfig.BG_MAIN);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0.05f, Math.min(1f, alpha))));
            g2.translate(0, slideY);
            super.paint(g2);
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        ThemeConfig.applyGlobalTheme();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
