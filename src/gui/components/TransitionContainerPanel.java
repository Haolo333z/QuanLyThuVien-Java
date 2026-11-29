package gui.components;

import utils.ThemeConfig;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Container chuyển màn hình có hiệu ứng trượt nhẹ (Slide-in 20px) kết hợp hiện dần (Fade-in ~200ms).
 */
public class TransitionContainerPanel extends JPanel {
    private static final int DURATION_MS = 200;
    private static final int FRAME_MS = 16;
    private static final int SLIDE_DISTANCE_PX = 20;

    private final CardLayout cardLayout = new CardLayout();
    private final Map<String, Component> cards = new LinkedHashMap<>();

    private String currentKey = null;
    private float alpha = 1f;
    private int slideOffset = 0;
    private long animStartTime = 0L;
    private Timer timer;

    public TransitionContainerPanel() {
        setLayout(cardLayout);
        setBackground(ThemeConfig.BG_MAIN);
        setDoubleBuffered(true);
    }

    public void addCard(Component comp, String key) {
        cards.put(key, comp);
        add(comp, key);
        if (currentKey == null) {
            currentKey = key;
        }
    }

    public void playEntrance() {
        if (currentKey == null) {
            return;
        }
        startTransitionAnimation();
    }

    public void showCard(String key) {
        if (!cards.containsKey(key)) {
            return;
        }
        boolean alreadyShown = key.equals(currentKey);
        currentKey = key;
        cardLayout.show(this, key);

        if (alreadyShown) {
            repaint();
            return;
        }
        startTransitionAnimation();
    }

    private void startTransitionAnimation() {
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }

        alpha = 0.06f;
        slideOffset = SLIDE_DISTANCE_PX;
        animStartTime = System.currentTimeMillis();

        timer = new Timer(FRAME_MS, e -> {
            long elapsed = System.currentTimeMillis() - animStartTime;
            float t = Math.min(1f, elapsed / (float) DURATION_MS);
            float eased = 1f - (float) Math.pow(1f - t, 3);
            alpha = 0.06f + 0.94f * eased;
            slideOffset = Math.round(SLIDE_DISTANCE_PX * (1f - eased));
            repaint();
            if (t >= 1f) {
                alpha = 1f;
                slideOffset = 0;
                timer.stop();
            }
        });
        timer.start();
    }

    @Override
    public void removeNotify() {
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }
        super.removeNotify();
    }

    @Override
    public void paint(Graphics g) {
        if (alpha >= 0.99f && slideOffset == 0) {
            super.paint(g);
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(getBackground());
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0.05f, Math.min(1f, alpha))));
        g2.translate(slideOffset, 0);
        super.paint(g2);
        g2.dispose();
    }
}
