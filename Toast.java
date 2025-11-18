import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.concurrent.*;

public class Toast {
    public enum Type { INFO, SUCCESS, ERROR }

    // A simple request holder for queued toasts
    private static class ToastRequest {
        final JFrame parent;
        final String message;
        final int durationMs;
        final Type type;

        ToastRequest(JFrame parent, String message, int durationMs, Type type) {
            this.parent = parent;
            this.message = message;
            this.durationMs = durationMs;
            this.type = type;
        }
    }

    // Single queue processed by a background worker so toasts don't overlap
    private static final BlockingQueue<ToastRequest> QUEUE = new LinkedBlockingQueue<>();
    private static final Object WORKER_LOCK = new Object();
    private static volatile boolean workerRunning = false;

    public static void showToast(JFrame parent, String message, int durationMs) {
        showToast(parent, message, durationMs, Type.INFO);
    }

    public static void showToast(JFrame parent, String message, int durationMs, Type type) {
        if (parent == null) return;
        ToastRequest req = new ToastRequest(parent, message, Math.max(500, durationMs), type);
        QUEUE.offer(req);
        startWorkerIfNeeded();
    }

    private static void startWorkerIfNeeded() {
        if (workerRunning) return;
        synchronized (WORKER_LOCK) {
            if (workerRunning) return;
            workerRunning = true;
            Thread worker = new Thread(() -> {
                try {
                    while (true) {
                        ToastRequest req = QUEUE.take(); // blocks until next
                        CountDownLatch done = new CountDownLatch(1);
                        // schedule display on EDT and wait for it to finish
                        SwingUtilities.invokeLater(() -> displayToast(req, () -> done.countDown()));
                        // wait until toast signals completion
                        try {
                            done.await();
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                        // small gap between toasts to avoid jarring transitions
                        Thread.sleep(120);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    workerRunning = false;
                }
            }, "Toast-Queue-Worker");
            worker.setDaemon(true);
            worker.start();
        }
    }

    // Display a single toast on the EDT. Calls onDone.run() when finished.
    private static void displayToast(ToastRequest req, Runnable onDone) {
        final JFrame parent = req.parent;
        final String message = req.message;
        final int durationMs = req.durationMs;
        final Type type = req.type;

        final JWindow toast = new JWindow(parent);
        toast.setBackground(new Color(0,0,0,0));

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(50, 50, 50, 220));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            }
        };

        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 14));
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));

        JLabel iconLabel = new JLabel();
        iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        iconLabel.setOpaque(false);
        iconLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        switch (type) {
            case SUCCESS:
                iconLabel.setText("\u2713"); // check
                iconLabel.setForeground(new Color(46, 204, 113));
                break;
            case ERROR:
                iconLabel.setText("\u2716"); // cross
                iconLabel.setForeground(new Color(231, 76, 60));
                break;
            default:
                iconLabel.setText("\u2139"); // info
                iconLabel.setForeground(new Color(52, 152, 219));
                break;
        }

        JLabel msg = new JLabel(message);
        msg.setForeground(Color.WHITE);
        msg.setFont(UIConstants.DEFAULT_FONT);

        panel.add(iconLabel);
        panel.add(msg);

        toast.add(panel);
        toast.pack();

        // position: bottom center of parent, start slightly lower for slide-in
        Point parentLoc = parent.getLocationOnScreen();
        int x = parentLoc.x + (parent.getWidth() - toast.getWidth()) / 2;
        int targetY = parentLoc.y + parent.getHeight() - toast.getHeight() - 40;
        int startY = targetY + 30; // start below
        toast.setLocation(x, startY);

        // show and animate (slide up + fade)
        toast.setOpacity(0f);
        toast.setVisible(true);

        final int fps = 60;
        final int interval = 1000 / fps;
        final int fadeInMs = 180;
        final int fadeOutMs = 300;
        final int visibleMs = Math.max(0, durationMs - fadeInMs - fadeOutMs);

        // slide + fade in
        Timer animIn = new Timer(interval, null);
        long startTime = System.currentTimeMillis();
        animIn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                long elapsed = System.currentTimeMillis() - startTime;
                float t = Math.min(1f, (float) elapsed / fadeInMs);
                float ease = (float) (1 - Math.pow(1 - t, 3));
                int curY = (int) (startY + (targetY - startY) * ease);
                toast.setLocation(x, curY);
                toast.setOpacity(Math.min(1f, t));
                if (t >= 1f) {
                    ((Timer)e.getSource()).stop();
                    // visible timer then fade out
                    new Timer(visibleMs, ev -> startFadeOut()).start();
                }
            }

            void startFadeOut() {
                Timer animOut = new Timer(interval, null);
                long outStart = System.currentTimeMillis();
                animOut.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        long elapsed = System.currentTimeMillis() - outStart;
                        float t = Math.min(1f, (float) elapsed / fadeOutMs);
                        float ease = (float) (1 - Math.pow(t, 2));
                        toast.setOpacity(Math.max(0f, ease));
                        int curY = (int) (targetY + 10 * t); // slight slide down
                        toast.setLocation(x, curY);
                        if (t >= 1f) {
                            toast.setVisible(false);
                            toast.dispose();
                            ((Timer)e.getSource()).stop();
                            // signal worker that this toast is done
                            try {
                                onDone.run();
                            } catch (Exception ex) {
                                // swallow to avoid interfering with worker
                            }
                        }
                    }
                });
                animOut.start();
            }
        });
        animIn.start();
    }
}
