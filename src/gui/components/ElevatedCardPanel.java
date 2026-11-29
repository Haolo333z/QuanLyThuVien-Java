package gui.components;

import utils.ThemeConfig;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.AWTEventListener;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Thẻ nổi 3D bo góc 14px, nền trắng, viền mảnh, bóng đổ nhiều lớp
 * kết hợp hiệu ứng nhấc nhẹ và nghiêng 3D tinh tế (subtle perspective tilt) theo vị trí con trỏ.
 */
public class ElevatedCardPanel extends JPanel {
    private static final int CORNER_RADIUS = 14;
    private static final int SHADOW_GAP = 8;

    private boolean hoverLiftEnabled = true;
    private float maxLiftPx = 2.6f;
    private float tiltStrength = 0.85f;

    private float hoverProgress = 0f;
    private float tiltX = 0f;       // -1 (trái) .. +1 (phải)
    private float tiltY = 0f;       // -1 (trên) .. +1 (dưới)
    private float targetTiltX = 0f;
    private float targetTiltY = 0f;
    private boolean hovering = false;

    private Timer animTimer;
    private AWTEventListener globalMouseListener;

    private Color accentBarColor = null;
    private JPanel headerPanel;
    private JLabel lblCardTitle;
    private JPanel bodyContainer;

    public ElevatedCardPanel() {
        this(null, new BorderLayout());
    }

    public ElevatedCardPanel(LayoutManager bodyLayout) {
        this(null, bodyLayout);
    }

    public ElevatedCardPanel(String title) {
        this(title, new BorderLayout(10, 10));
    }

    public ElevatedCardPanel(String title, LayoutManager bodyLayout) {
        setOpaque(false);
        super.setLayout(new BorderLayout(0, 10));
        super.setBorder(new EmptyBorder(14 + SHADOW_GAP / 2, 16 + SHADOW_GAP, 14 + SHADOW_GAP, 16 + SHADOW_GAP));

        bodyContainer = new JPanel(bodyLayout);
        bodyContainer.setOpaque(false);
        super.add(bodyContainer, BorderLayout.CENTER);

        if (title != null && !title.trim().isEmpty()) {
            setCardTitle(title);
        }
    }

    @Override
    public void addNotify() {
        super.addNotify();
        installGlobalMouseTracker();
    }

    @Override
    public void removeNotify() {
        uninstallGlobalMouseTracker();
        if (animTimer != null && animTimer.isRunning()) {
            animTimer.stop();
        }
        super.removeNotify();
    }

    private void installGlobalMouseTracker() {
        if (globalMouseListener != null) {
            return;
        }
        globalMouseListener = event -> {
            if (!hoverLiftEnabled || !isShowing() || !(event instanceof MouseEvent)) {
                return;
            }
            MouseEvent me = (MouseEvent) event;
            int id = me.getID();
            if (id != MouseEvent.MOUSE_MOVED
                    && id != MouseEvent.MOUSE_DRAGGED
                    && id != MouseEvent.MOUSE_ENTERED
                    && id != MouseEvent.MOUSE_EXITED) {
                return;
            }
            if (!(me.getSource() instanceof Component)) {
                return;
            }
            Component src = (Component) me.getSource();
            Window cardWin = SwingUtilities.getWindowAncestor(this);
            Window srcWin = SwingUtilities.getWindowAncestor(src);
            if (cardWin == null || cardWin != srcWin) {
                if (hovering) {
                    hovering = false;
                    targetTiltX = 0f;
                    targetTiltY = 0f;
                    startAnim();
                }
                return;
            }

            Point p = SwingUtilities.convertPoint(src, me.getPoint(), this);
            boolean inside = p.x >= SHADOW_GAP && p.x <= getWidth() - SHADOW_GAP
                    && p.y >= SHADOW_GAP && p.y <= getHeight() - SHADOW_GAP;

            if (inside && id != MouseEvent.MOUSE_EXITED) {
                float cx = getWidth() / 2f;
                float cy = getHeight() / 2f;
                float halfW = Math.max(40f, getWidth() / 2f);
                float halfH = Math.max(30f, getHeight() / 2f);
                float nx = clamp((p.x - cx) / halfW, -1f, 1f);
                float ny = clamp((p.y - cy) / halfH, -1f, 1f);

                boolean changed = !hovering
                        || Math.abs(nx - targetTiltX) > 0.03f
                        || Math.abs(ny - targetTiltY) > 0.03f;
                hovering = true;
                targetTiltX = nx;
                targetTiltY = ny;
                if (changed) {
                    startAnim();
                }
            } else if (hovering) {
                hovering = false;
                targetTiltX = 0f;
                targetTiltY = 0f;
                startAnim();
            }
        };
        Toolkit.getDefaultToolkit().addAWTEventListener(
                globalMouseListener,
                AWTEvent.MOUSE_EVENT_MASK | AWTEvent.MOUSE_MOTION_EVENT_MASK
        );
    }

    private void uninstallGlobalMouseTracker() {
        if (globalMouseListener != null) {
            Toolkit.getDefaultToolkit().removeAWTEventListener(globalMouseListener);
            globalMouseListener = null;
        }
    }

    private static float clamp(float val, float min, float max) {
        return Math.max(min, Math.min(max, val));
    }

    private void startAnim() {
        if (animTimer != null && animTimer.isRunning()) {
            return;
        }
        animTimer = new Timer(16, e -> {
            float targetHover = hovering ? 1f : 0f;
            hoverProgress += (targetHover - hoverProgress) * 0.20f;
            tiltX += (targetTiltX - tiltX) * 0.18f;
            tiltY += (targetTiltY - tiltY) * 0.18f;

            boolean doneHover = Math.abs(targetHover - hoverProgress) < 0.01f;
            boolean doneTiltX = Math.abs(targetTiltX - tiltX) < 0.01f;
            boolean doneTiltY = Math.abs(targetTiltY - tiltY) < 0.01f;

            if (doneHover && doneTiltX && doneTiltY) {
                hoverProgress = targetHover;
                tiltX = targetTiltX;
                tiltY = targetTiltY;
                animTimer.stop();
            }
            repaint();
        });
        animTimer.start();
    }

    public void enableHoverLift(boolean enabled) {
        this.hoverLiftEnabled = enabled;
        if (!enabled) {
            hovering = false;
            hoverProgress = 0f;
            tiltX = 0f;
            tiltY = 0f;
            targetTiltX = 0f;
            targetTiltY = 0f;
            repaint();
        }
    }

    public void setElevationProfile(float maxLiftPx, float tiltStrength) {
        this.maxLiftPx = Math.max(0f, Math.min(6f, maxLiftPx));
        this.tiltStrength = Math.max(0f, Math.min(1.5f, tiltStrength));
        repaint();
    }

    public void setAccentBarColor(Color color) {
        this.accentBarColor = color;
        repaint();
    }

    public void setCardTitle(String title) {
        if (headerPanel == null) {
            headerPanel = new JPanel(new BorderLayout(8, 0));
            headerPanel.setOpaque(false);
            headerPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeConfig.BORDER),
                    new EmptyBorder(0, 0, 8, 0)
            ));
            lblCardTitle = new JLabel(title);
            lblCardTitle.setFont(ThemeConfig.FONT_CARD_TITLE);
            lblCardTitle.setForeground(ThemeConfig.TEXT_PRIMARY);
            headerPanel.add(lblCardTitle, BorderLayout.WEST);
            super.add(headerPanel, BorderLayout.NORTH);
        } else {
            lblCardTitle.setText(title);
        }
        revalidate();
        repaint();
    }

    public void setHeaderAccessory(JComponent accessory) {
        if (headerPanel != null && accessory != null) {
            headerPanel.add(accessory, BorderLayout.EAST);
            headerPanel.revalidate();
        }
    }

    public JPanel getBodyContainer() {
        return bodyContainer;
    }

    public void setContentPadding(int top, int left, int bottom, int right) {
        super.setBorder(new EmptyBorder(top + SHADOW_GAP / 2, left + SHADOW_GAP, bottom + SHADOW_GAP, right + SHADOW_GAP));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        float hp = hoverLiftEnabled ? hoverProgress : 0f;
        float tx = hoverLiftEnabled ? tiltX * tiltStrength * hp : 0f;
        float ty = hoverLiftEnabled ? tiltY * tiltStrength * hp : 0f;

        float liftOffset = maxLiftPx * hp;
        float x = SHADOW_GAP + tx * 1.4f;
        float y = SHADOW_GAP - liftOffset + ty * 1.1f;
        float w = Math.max(12, getWidth() - SHADOW_GAP * 2);
        float h = Math.max(12, getHeight() - SHADOW_GAP * 2);

        // Bóng đổ nhiều lớp hướng ngược với góc nghiêng tạo chiều sâu 3D nổi khối
        float shadowShiftX = -tx * 3.0f;
        float shadowShiftY = -ty * 2.0f;
        int layers = 5;
        for (int i = layers; i >= 1; i--) {
            int alpha = Math.round((6 + hp * 8) * (layers - i + 1) / (float) layers);
            g2.setColor(new Color(15, 23, 42, Math.min(36, alpha)));
            float spread = i * 0.85f + hp * 1.6f;
            float yDrop = i * 1.05f + 1.2f + hp * 2.8f;
            g2.fill(new RoundRectangle2D.Float(
                    x + shadowShiftX * (i / (float) layers) - spread * 0.4f,
                    y + shadowShiftY * (i / (float) layers) + yDrop,
                    w + spread * 0.8f,
                    h,
                    CORNER_RADIUS + i * 0.7f,
                    CORNER_RADIUS + i * 0.7f
            ));
        }

        // Độ dày cạnh 3D tinh tế dưới card khi nghiêng/nâng
        if (hp > 0.05f || h > 40) {
            g2.setColor(new Color(203, 213, 225, Math.round(130 + hp * 80)));
            g2.fill(new RoundRectangle2D.Float(x, y + 2.0f + hp * 0.8f, w, h, CORNER_RADIUS, CORNER_RADIUS));
        }

        // Biến đổi nghiêng 3D cực nhẹ chỉ áp dụng lên lớp vỏ thẻ (giữ text bên trong luôn sắc nét)
        AffineTransform oldTx = g2.getTransform();
        if (Math.abs(tx) > 0.01f || Math.abs(ty) > 0.01f) {
            float cx = x + w / 2f;
            float cy = y + h / 2f;
            g2.translate(cx, cy);
            // Giới hạn shear <= 0.005 để tạo độ nghiêng 3D tinh tế không làm méo cạnh
            g2.shear(ty * 0.0045, tx * 0.0035);
            g2.translate(-cx, -cy);
        }

        RoundRectangle2D cardShape = new RoundRectangle2D.Float(x, y, w, h, CORNER_RADIUS, CORNER_RADIUS);
        g2.setColor(ThemeConfig.SURFACE);
        g2.fill(cardShape);

        // Ánh sáng phản chiếu mềm (specular highlight) theo vị trí chuột
        if (hp > 0.03f) {
            Shape prevClip = g2.getClip();
            g2.clip(cardShape);
            float lightX = x + w * (0.5f + tiltX * 0.35f);
            float lightY = y + h * (0.5f + tiltY * 0.35f);
            float radius = Math.max(w, h) * 0.65f;
            RadialGradientPaint sheen = new RadialGradientPaint(
                    new Point2D.Float(lightX, lightY),
                    Math.max(40f, radius),
                    new float[]{0f, 1f},
                    new Color[]{
                            new Color(59, 130, 246, Math.round(18 * hp)),
                            new Color(219, 234, 254, 0)
                    }
            );
            g2.setPaint(sheen);
            g2.fill(cardShape);
            g2.setClip(prevClip);
        }

        // Dải màu nhấn bo tròn ở cạnh trái (nếu có)
        if (accentBarColor != null) {
            Shape prevClip = g2.getClip();
            g2.clip(cardShape);
            g2.setColor(accentBarColor);
            g2.fillRoundRect(Math.round(x), Math.round(y), 6, Math.round(h), 4, 4);
            g2.setClip(prevClip);
        }

        // Viền card mảnh phản hồi hover
        g2.setColor(hp > 0.15f
                ? ThemeConfig.blend(ThemeConfig.BORDER, ThemeConfig.PRIMARY, hp * 0.42f)
                : ThemeConfig.BORDER);
        g2.setStroke(new BasicStroke(1f));
        g2.draw(cardShape);

        g2.setTransform(oldTx);
        g2.dispose();
        super.paintComponent(g);
    }
}
