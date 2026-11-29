package gui.components;

import utils.ThemeConfig;

import javax.swing.*;
import java.awt.*;

/**
 * JTabbedPane có hiệu ứng hiện dần (fade-reveal ~160ms) mỗi lần chuyển tab con.
 */
public class MotionTabbedPane extends JTabbedPane {
    private static final int DURATION_MS = 160;
    private float veilAlpha = 0f;
    private long startTime = 0L;
    private Timer animTimer;
    private boolean initialized = false;

    public MotionTabbedPane() {
        setFont(new Font("Segoe UI", Font.BOLD, 13));
        addChangeListener(e -> {
            if (initialized && isShowing()) {
                startReveal();
            }
        });
    }

    @Override
    public void addNotify() {
        super.addNotify();
        initialized = true;
    }

    @Override
    public void removeNotify() {
        if (animTimer != null && animTimer.isRunning()) {
            animTimer.stop();
        }
        super.removeNotify();
    }

    private void startReveal() {
        if (animTimer != null && animTimer.isRunning()) {
            animTimer.stop();
        }
        veilAlpha = 0.65f;
        startTime = System.currentTimeMillis();
        animTimer = new Timer(16, e -> {
            float t = Math.min(1f, (System.currentTimeMillis() - startTime) / (float) DURATION_MS);
            float eased = 1f - (float) Math.pow(1f - t, 3);
            veilAlpha = 0.65f * (1f - eased);
            Component sel = getSelectedComponent();
            if (sel != null) {
                repaint(sel.getBounds());
            } else {
                repaint();
            }
            if (t >= 1f) {
                veilAlpha = 0f;
                animTimer.stop();
            }
        });
        animTimer.start();
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        if (veilAlpha > 0.01f) {
            Component sel = getSelectedComponent();
            if (sel != null) {
                Rectangle r = sel.getBounds();
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(
                        ThemeConfig.BG_MAIN.getRed(),
                        ThemeConfig.BG_MAIN.getGreen(),
                        ThemeConfig.BG_MAIN.getBlue(),
                        Math.min(220, Math.round(255 * veilAlpha))
                ));
                g2.fillRect(r.x, r.y, r.width, r.height);
                g2.dispose();
            }
        }
    }
}
