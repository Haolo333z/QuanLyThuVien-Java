package gui.components;

import utils.ThemeConfig;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Nút bấm 3D bo góc 10px có:
 * - Chuyển màu mượt & nâng nhẹ khi hover
 * - Nhấn lún xuống cạnh nổi 3D khi click
 * - Hiệu ứng gợn sóng sáng (ripple) lan tỏa từ đúng điểm click chuột
 */
public class AnimatedButton extends JButton {
    private static final int ARC = 10;
    private static final int BOTTOM_LIP = 3;
    private static final int RIPPLE_DURATION_MS = 320;

    private Color baseColor;
    private Color hoverColor;
    private float hoverProgress = 0f;
    private boolean hovering = false;
    private boolean pressed = false;
    private Timer animTimer;

    private static class Ripple {
        final int x;
        final int y;
        final long startTime;

        Ripple(int x, int y) {
            this.x = x;
            this.y = y;
            this.startTime = System.currentTimeMillis();
        }
    }

    private final List<Ripple> ripples = new ArrayList<>();

    public AnimatedButton(String text) {
        this(text, ThemeConfig.PRIMARY);
    }

    public AnimatedButton(String text, Color baseColor) {
        super(text);
        setButtonColors(baseColor);
        setForeground(Color.WHITE);
        setFont(ThemeConfig.FONT_BODY_BOLD);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(9, 18, 10, 18));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    hovering = true;
                    startAnim();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovering = false;
                pressed = false;
                startAnim();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled() && SwingUtilities.isLeftMouseButton(e)) {
                    pressed = true;
                    if (ripples.size() >= 3) {
                        ripples.remove(0);
                    }
                    ripples.add(new Ripple(e.getX(), e.getY()));
                    startAnim();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();
            }
        });
    }

    @Override
    public void removeNotify() {
        if (animTimer != null && animTimer.isRunning()) {
            animTimer.stop();
        }
        ripples.clear();
        super.removeNotify();
    }

    public void setButtonColors(Color baseColor) {
        this.baseColor = baseColor != null ? baseColor : ThemeConfig.PRIMARY;
        this.hoverColor = brightenOrShift(this.baseColor);
        repaint();
    }

    private Color brightenOrShift(Color c) {
        if (c.equals(ThemeConfig.PRIMARY)) {
            return ThemeConfig.PRIMARY_HOVER;
        }
        int r = Math.min(255, Math.round(c.getRed() * 1.14f + 10));
        int g = Math.min(255, Math.round(c.getGreen() * 1.14f + 10));
        int b = Math.min(255, Math.round(c.getBlue() * 1.14f + 10));
        return new Color(r, g, b);
    }

    private Color darken(Color c, float factor) {
        return new Color(
                Math.max(0, Math.round(c.getRed() * factor)),
                Math.max(0, Math.round(c.getGreen() * factor)),
                Math.max(0, Math.round(c.getBlue() * factor))
        );
    }

    private void startAnim() {
        if (animTimer != null && animTimer.isRunning()) {
            return;
        }
        animTimer = new Timer(16, e -> {
            float target = hovering ? 1f : 0f;
            float step = 0.18f;
            boolean hoverDone;
            if (Math.abs(target - hoverProgress) <= step) {
                hoverProgress = target;
                hoverDone = true;
            } else {
                hoverProgress += (target > hoverProgress ? step : -step);
                hoverDone = false;
            }

            long now = System.currentTimeMillis();
            Iterator<Ripple> it = ripples.iterator();
            while (it.hasNext()) {
                if (now - it.next().startTime >= RIPPLE_DURATION_MS) {
                    it.remove();
                }
            }

            if (hoverDone && ripples.isEmpty()) {
                animTimer.stop();
            }
            repaint();
        });
        animTimer.start();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        FontMetrics fm = getFontMetrics(getFont());
        int textW = getText() != null ? fm.stringWidth(getText()) : 0;
        Insets ins = getMargin();
        int minW = textW + ins.left + ins.right + 8;
        int minH = Math.max(36, fm.getHeight() + ins.top + ins.bottom);
        return new Dimension(Math.max(d.width, minW), Math.max(d.height, minH));
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int bodyH = Math.max(10, h - BOTTOM_LIP - 2);
        float yOffset = pressed ? 3.0f : (1.5f - hoverProgress * 1.4f);

        Color fill = isEnabled()
                ? ThemeConfig.blend(baseColor, hoverColor, hoverProgress)
                : ThemeConfig.TEXT_SECONDARY;

        // Bóng mềm nhẹ bên dưới nút khi nổi/hover
        if (isEnabled() && !pressed) {
            int shadowAlpha = Math.round(20 + hoverProgress * 22);
            g2.setColor(new Color(15, 23, 42, shadowAlpha));
            g2.fill(new RoundRectangle2D.Float(1, yOffset + BOTTOM_LIP + 1.5f, w - 2, bodyH, ARC, ARC));
        }

        // Cạnh nổi 3D phía dưới nút (khi chưa nhấn lún)
        if (!pressed && isEnabled()) {
            g2.setColor(darken(fill, 0.70f));
            g2.fill(new RoundRectangle2D.Float(0, yOffset + BOTTOM_LIP, w, bodyH, ARC, ARC));
        }

        // Bề mặt nút chính
        RoundRectangle2D bodyShape = new RoundRectangle2D.Float(0, yOffset, w, bodyH, ARC, ARC);
        g2.setColor(fill);
        g2.fill(bodyShape);

        // Hiệu ứng gợn sóng sáng (Ripple) lan tỏa từ đúng điểm click
        if (!ripples.isEmpty()) {
            Shape oldClip = g2.getClip();
            g2.clip(new Area(bodyShape));
            long now = System.currentTimeMillis();
            double maxRadius = Math.hypot(w, h) * 0.95;
            for (Ripple rp : ripples) {
                float t = Math.min(1f, (now - rp.startTime) / (float) RIPPLE_DURATION_MS);
                float eased = 1f - (float) Math.pow(1f - t, 3);
                double r = 6.0 + maxRadius * eased;
                int alpha = Math.max(0, Math.round(115 * (1f - t)));
                g2.setColor(new Color(255, 255, 255, alpha));
                g2.fill(new Ellipse2D.Double(rp.x - r, rp.y - r, r * 2.0, r * 2.0));
            }
            g2.setClip(oldClip);
        }

        // Viền highlight cạnh trên tạo độ khối 3D
        if (isEnabled()) {
            g2.setColor(new Color(255, 255, 255, pressed ? 22 : Math.round(42 + hoverProgress * 22)));
            g2.draw(new RoundRectangle2D.Float(0.5f, yOffset + 0.5f, w - 1f, bodyH - 1f, ARC, ARC));
        }

        g2.dispose();

        // Vẽ text đồng bộ theo độ nâng/lún
        Graphics2D gText = (Graphics2D) g.create();
        gText.translate(0, Math.round(yOffset) - 2);
        super.paintComponent(gText);
        gText.dispose();
    }
}
