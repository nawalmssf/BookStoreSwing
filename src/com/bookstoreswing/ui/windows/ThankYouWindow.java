package com.bookstoreswing.ui.windows;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;

import com.bookstoreswing.ui.components.HeaderPanel;
import com.bookstoreswing.utils.ImageLoader;
import com.bookstoreswing.app.MainApp;

public class ThankYouWindow extends JFrame {

    private Image bgImage;

    public ThankYouWindow(double totalAmount) {

        bgImage = ImageLoader.loadImage("assets/background/bg.jpg");

        setTitle("Order Confirmation");
        setSize(1100, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null)
                    g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
            }
        };
        setContentPane(root);

        // ===== NAVBAR =====
        HeaderPanel header = new HeaderPanel("Antiquarian");
        header.setActivePage(""); // none highlighted on this page
        root.add(header, BorderLayout.NORTH);

        header.addHomeListener(e -> {
            dispose();
            new HomeWindow().setVisible(true);
        });
        header.addBooksListener(e -> {
            dispose();
            new BookWindow().setVisible(true);
        });
        header.addFavoriteListener(e -> {
            dispose();
            new FavoriteWindow(MainApp.FAVORITES).setVisible(true);
        });
        header.addCartListener(e -> {
            dispose();
            new CartPage(MainApp.CART).setVisible(true);
        });

        // 🔍 HEADER SEARCH WORKS FROM THANK-YOU PAGE
        header.setSearchListener(e -> {
            String q = e.getActionCommand();
            if (q == null) q = "";
            q = q.trim();

            if (q.isEmpty()) {
                new BookWindow().setVisible(true);   // show all books
            } else {
                new BookWindow(q).setVisible(true);  // filtered books view
            }
            dispose();
        });

        // ===== MAIN CONFIRMATION BOX =====
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBorder(new LineBorder(new Color(200, 181, 122), 3, true));
        box.setPreferredSize(new Dimension(650, 380));
        box.setMaximumSize(new Dimension(650, 380));

        // check icon
        JLabel check = new JLabel("\u2714", SwingConstants.CENTER);
        check.setFont(new Font("Serif", Font.BOLD, 55));
        check.setForeground(new Color(200, 181, 122));
        check.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(Box.createVerticalStrut(20));
        box.add(check);

        JLabel title = new JLabel("Thank you for your order");
        title.setFont(new Font("Georgia", Font.BOLD, 30));
        title.setForeground(new Color(245, 230, 210));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(Box.createVerticalStrut(15));
        box.add(title);

        JLabel desc = new JLabel(
                "<html><center>Your order has been successfully received.<br>" +
                        "We are preparing your valuable items with the utmost care.</center></html>"
        );
        desc.setFont(new Font("Georgia", Font.PLAIN, 16));
        desc.setForeground(new Color(235, 220, 200));
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(Box.createVerticalStrut(15));
        box.add(desc);

        JPanel infoBox = new JPanel(new GridLayout(2, 2));
        infoBox.setOpaque(false);
        infoBox.setBorder(new LineBorder(new Color(200, 181, 122), 2));

        JLabel lbl1 = new JLabel("total amount");
        JLabel lbl2 = new JLabel("payment method");
        lbl1.setFont(new Font("Georgia", Font.BOLD, 16));
        lbl2.setFont(new Font("Georgia", Font.BOLD, 16));
        lbl1.setForeground(new Color(245, 230, 210));
        lbl2.setForeground(new Color(245, 230, 210));

        JLabel val1 = new JLabel(String.format("%.2f €", totalAmount).replace('.', ','));
        JLabel val2 = new JLabel("bank transfer");
        val1.setHorizontalAlignment(SwingConstants.RIGHT);
        val2.setHorizontalAlignment(SwingConstants.RIGHT);
        val1.setFont(new Font("Georgia", Font.PLAIN, 16));
        val2.setFont(new Font("Georgia", Font.PLAIN, 16));
        val1.setForeground(new Color(245, 230, 210));
        val2.setForeground(new Color(245, 230, 210));

        infoBox.add(lbl1);
        infoBox.add(val1);
        infoBox.add(lbl2);
        infoBox.add(val2);

        box.add(Box.createVerticalStrut(20));
        box.add(infoBox);
        box.add(Box.createVerticalStrut(20));

        JLabel finalMsg = new JLabel(
                "<html><center>You will receive a confirmation email shortly.<br>" +
                        "Old books deserve to be cherished...</center></html>"
        );
        finalMsg.setFont(new Font("Georgia", Font.PLAIN, 14));
        finalMsg.setForeground(new Color(245, 230, 210));
        finalMsg.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(finalMsg);
        box.add(Box.createVerticalStrut(25));

        JButton back = new JButton("Back to Home");
        back.setFont(new Font("Georgia", Font.BOLD, 18));
        back.setBackground(new Color(200, 181, 122));
        back.setForeground(new Color(35, 30, 30));
        back.setFocusPainted(false);
        back.setAlignmentX(Component.CENTER_ALIGNMENT);
        back.setBorder(BorderFactory.createEmptyBorder(8, 25, 8, 25));

        back.addActionListener(e -> {
            dispose();
            new HomeWindow().setVisible(true);
        });

        box.add(back);

        // ===== PERFECT CENTERING OF THE BOX =====
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        centerPanel.add(box, gbc);

        root.add(centerPanel, BorderLayout.CENTER);
    }
}
