package gui.components;

import utils.ThemeConfig;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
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
 * Nút điều hướng bo góc cho Sidebar với hiệu ứng:
 * - Chuyển màu & trượt nhẹ sang phải khi hover
 * - Co giãn vạch sáng active mượt mà khi chuyển mục
 * - Gợn sóng ripple lan tỏa tại điểm click
 */
public class SidebarNavButton extends JButton {
    private static final int RIPPLE_DURATION_MS = 300;

    private boolean active = false;
    private boolean hovering = false;
    private boolean pressed = false;
    private float hoverProgress = 0f;
    private float activeProgress = 0f;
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

    public SidebarNavButton(String text) {
        super(text);
        setHorizontalAlignment(SwingConstants.LEFT);
        setFont(new Font("Segoe UI", Font.PLAIN, 14));
        setForeground(new Color(226, 232, 240));
        setBorder(new EmptyBorder(10, 20, 10, 14));
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovering = true;
                startAnim();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovering = false;
                pressed = false;
                startAnim();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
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

    public void setActive(boolean active) {
        this.active = active;
        setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 14));
        setForeground(active ? Color.WHITE : new Color(226, 232, 240));
        if (!active) {
            this.activeProgress = 0f;
            this.hovering = false;
            this.hoverProgress = 0f;
        }
        startAnim();
        repaint();
    }

    private void startAnim() {
        if (animTimer != null && animTimer.isRunning()) {
            return;
        }
        animTimer = new Timer(16, e -> {
            float targetHover = hovering ? 1f : 0f;
            float targetActive = active ? 1f : 0f;

            hoverProgress += (targetHover - hoverProgress) * 0.24f;
            activeProgress += (targetActive - activeProgress) * 0.22f;

            boolean doneHover = Math.abs(targetHover - hoverProgress) < 0.015f;
            boolean doneActive = Math.abs(targetActive - activeProgress) < 0.015f;
            if (doneHover) hoverProgress = targetHover;
            if (doneActive) activeProgress = targetActive;

            long now = System.currentTimeMillis();
            Iterator<Ripple> it = ripples.iterator();
            while (it.hasNext()) {
                if (now - it.next().startTime >= RIPPLE_DURATION_MS) {
                    it.remove();
                }
            }

            if (doneHover && doneActive && ripples.isEmpty()) {
                animTimer.stop();
            }
            repaint();
        });
        animTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        RoundRectangle2D pill = new RoundRectangle2D.Float(0, 1, w, h - 2, 10, 10);

        if (activeProgress > 0.01f || hoverProgress > 0.01f) {
            int alpha = Math.round(activeProgress * 58 + hoverProgress * (active ? 18 : 38));
            g2.setColor(new Color(255, 255, 255, Math.min(90, alpha)));
            g2.fill(pill);

            // Viền highlight nhẹ tạo độ nổi 3D cho mục đang chọn/hover
            g2.setColor(new Color(255, 255, 255, Math.round((activeProgress * 36 + hoverProgress * 22))));
            g2.draw(new RoundRectangle2D.Float(0.5f, 1.5f, w - 1f, h - 3f, 10, 10));
        }

        // Hiệu ứng Ripple tại điểm click
        if (!ripples.isEmpty()) {
            Shape oldClip = g2.getClip();
            g2.clip(new Area(pill));
            long now = System.currentTimeMillis();
            double maxRadius = Math.hypot(w, h) * 0.85;
            for (Ripple rp : ripples) {
                float t = Math.min(1f, (now - rp.startTime) / (float) RIPPLE_DURATION_MS);
                float eased = 1f - (float) Math.pow(1f - t, 3);
                double r = 4.0 + maxRadius * eased;
                int alpha = Math.max(0, Math.round(80 * (1f - t)));
                g2.setColor(new Color(255, 255, 255, alpha));
                g2.fill(new Ellipse2D.Double(rp.x - r, rp.y - r, r * 2.0, r * 2.0));
            }
            g2.setClip(oldClip);
        }

        // Vạch sáng active bên trái chỉ hiển thị ở đúng mục đang chọn
        if (active && activeProgress > 0.04f) {
            float fullH = Math.max(10f, h - 14f);
            float barH = Math.max(6f, fullH * activeProgress);
            float barY = (h - barH) / 2f;
            g2.setColor(new Color(
                    ThemeConfig.ACCENT_CYAN.getRed(),
                    ThemeConfig.ACCENT_CYAN.getGreen(),
                    ThemeConfig.ACCENT_CYAN.getBlue(),
                    Math.min(255, Math.round(255 * activeProgress))
            ));
            g2.fillRoundRect(4, Math.round(barY), 4, Math.round(barH), 4, 4);
        } else if (!active && hovering && hoverProgress > 0.1f) {
            float barH = (h - 20f) * hoverProgress;
            float barY = (h - barH) / 2f;
            g2.setColor(new Color(217, 119, 6, Math.round(hoverProgress * 190)));
            g2.fillRoundRect(4, Math.round(barY), 3, Math.round(barH), 3, 3);
        }

        g2.dispose();

        // Trượt nhẹ nhãn sang phải khi hover và nhấn lún 1px khi click
        int xShift = Math.round(hoverProgress * 3f);
        int yShift = pressed ? 1 : 0;
        Graphics2D gText = (Graphics2D) g.create();
        gText.translate(xShift, yShift);
        super.paintComponent(gText);
        gText.dispose();
    }
}
