package controller;

import java.awt.AWTException;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

/** Desktop tray notification with Dorkbox tray initialization and standard AWT fallback. */
public final class DesktopNotification {

    private DesktopNotification() {
    }

    public static void show(String title, String message) {
        try {
            dorkbox.systemTray.SystemTray.get();
        } catch (Throwable ignored) {
        }
        if (!SystemTray.isSupported()) return;
        try {
            BufferedImage image = ImageIO.read(DesktopNotification.class.getResource("/images/bell.png"));
            TrayIcon icon = new TrayIcon(image == null ? new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB)
                    : image, "Gati");
            icon.setImageAutoSize(true);
            SystemTray tray = SystemTray.getSystemTray();
            tray.add(icon);
            icon.displayMessage(title, message, TrayIcon.MessageType.INFO);
            java.util.Timer timer = new java.util.Timer();
            timer.schedule(new java.util.TimerTask() {
                @Override public void run() {
                    tray.remove(icon);
                    timer.cancel();
                }
            }, 5000);
        } catch (AWTException | IOException ignored) {
        }
    }
}
