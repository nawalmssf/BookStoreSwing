package com.bookstoreswing.ui.components;

import javax.swing.*;
import java.awt.*;

public class Toast {

    public static void showToast(Window parent, String message) {
        JWindow toast = new JWindow(parent);
        toast.setBackground(new Color(0, 0, 0, 0)); // Transparent background

        JPanel panel = new JPanel();
        panel.setBackground(new Color(50, 40, 35, 200)); // Slight transparency
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel label = new JLabel(message);
        label.setFont(new Font("Georgia", Font.PLAIN, 14));
        label.setForeground(new Color(240, 220, 200));

        panel.add(label);
        toast.add(panel);
        toast.pack();

        // Position: centered horizontally, slightly above bottom
        int x = parent.getX() + (parent.getWidth() - toast.getWidth()) / 2;
        int y = parent.getY() + parent.getHeight() - 120;
        toast.setLocation(x, y);

        toast.setVisible(true);

        // Auto-close
        Timer timer = new Timer(1800, e -> toast.dispose());
        timer.setRepeats(false);
        timer.start();
    }
}
