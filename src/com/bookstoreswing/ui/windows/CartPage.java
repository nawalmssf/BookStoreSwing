package com.bookstoreswing.ui.windows;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;

import com.bookstoreswing.app.MainApp;
import com.bookstoreswing.model.CartItem;
import com.bookstoreswing.service.CartService;
import com.bookstoreswing.ui.components.HeaderPanel;
import com.bookstoreswing.utils.ImageLoader;
public class CartPage extends JFrame {

    private final CartService cartService;
    private JPanel listPanel;
    private JLabel totalLabel;
    private JLabel subtitleLabel;
    private Image bgImage;

    private static final double TAX_RATE = 0.08;

    public CartPage(CartService cartService) {
        this.cartService = cartService;

        bgImage = ImageLoader.loadImage("assets/background/bg.jpg");

        setTitle("Your Cart");
        setSize(1100, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // ---------- ROOT WITH BACKGROUND ----------
        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null) {
                    g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        setContentPane(root);

        // HEADER
        HeaderPanel header = new HeaderPanel("Antiquarian");
        root.add(header, BorderLayout.NORTH);
        header.setActivePage("Cart");

        header.addHomeListener(e -> { new HomeWindow().setVisible(true); dispose(); });
        header.addBooksListener(e -> { new BookWindow().setVisible(true); dispose(); });
        header.addFavoriteListener(e -> { new FavoriteWindow(MainApp.FAVORITES).setVisible(true); dispose(); });
        header.addCartListener(e -> {}); // already here

        // 🔍 enable header search
        header.setSearchListener(e -> {
            String q = e.getActionCommand();
            if (q == null) q = "";
            q = q.trim();
            if (q.isEmpty()) {
                new BookWindow().setVisible(true);
            } else {
                new BookWindow(q).setVisible(true);
            }
            dispose();
        });

        root.add(header, BorderLayout.NORTH);

        // ---------- TOP SUBTITLE ----------
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 25, 15, 25));

        JLabel titleLabel = new JLabel("Your Cart");
        titleLabel.setFont(new Font("Georgia", Font.BOLD, 34));
        titleLabel.setForeground(new Color(245, 230, 210));

        subtitleLabel = new JLabel();
        subtitleLabel.setFont(new Font("Tahoma", Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(230, 210, 180));

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);

        // ---------- LIST PANEL + SCROLL ----------
        listPanel = new JPanel();
        listPanel.setOpaque(false);
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 25, 20, 25));
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(headerPanel, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);

        root.add(center, BorderLayout.CENTER);

        // ---------- BOTTOM TOTAL ----------
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 30, 15));
        bottom.setOpaque(false);

        totalLabel = new JLabel("Total: 0,00 €");
        totalLabel.setFont(new Font("Georgia", Font.BOLD, 22));
        totalLabel.setForeground(new Color(250, 230, 180));

        bottom.add(totalLabel);
        root.add(bottom, BorderLayout.SOUTH);

        refreshList();
    }

    // ============================================================
    // REFRESH LIST
    // ============================================================
    private void refreshList() {
        listPanel.removeAll();

        List<CartItem> items = cartService.getItems();
        int totalQty = items.stream().mapToInt(CartItem::getQuantity).sum();

        subtitleLabel.setText(totalQty + " items in your collection");

        if (items.isEmpty()) {
            listPanel.add(createEmptyPanel());
        } else {
            for (CartItem item : items) {
                listPanel.add(new BookItemPanel(item));
                listPanel.add(Box.createVerticalStrut(18));
            }

            listPanel.add(Box.createVerticalStrut(25));
            listPanel.add(createSummaryBox());
        }

        totalLabel.setText("Total: " + formatPrice(cartService.getTotal() / 100.0));

        listPanel.revalidate();
        listPanel.repaint();
    }

    // ============================================================
    // EMPTY CART PANEL
    // ============================================================
    private JPanel createEmptyPanel() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(40, 0, 40, 0));

        JLabel msg = new JLabel("Your cart is empty");
        msg.setFont(new Font("Georgia", Font.BOLD, 28));
        msg.setForeground(new Color(245, 230, 210));
        msg.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel msg2 = new JLabel("Explore our collection of antique and rare books to discover literary treasures");
        msg2.setFont(new Font("Georgia", Font.PLAIN, 18));
        msg2.setForeground(new Color(240, 220, 190));
        msg2.setAlignmentX(Component.CENTER_ALIGNMENT);

        p.add(msg);
        p.add(Box.createVerticalStrut(15));
        p.add(msg2);

        return p;
    }

    // ============================================================
    // SUMMARY BOX (FINALIZE BUTTON CENTERED)
    // ============================================================
    private JPanel createSummaryBox() {
        // OUTER BOX
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBorder(new LineBorder(new Color(200, 181, 122), 2, true));
        box.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.setMaximumSize(new Dimension(900, 250));
        box.setPreferredSize(new Dimension(900, 250));

        double sub = cartService.getTotal() / 100.0;
        double taxes = sub * TAX_RATE;
        double finalTotal = sub + taxes;

        JLabel title = new JLabel("Summary");
        title.setFont(new Font("Georgia", Font.BOLD, 24));
        title.setForeground(new Color(245, 230, 210));
        title.setBorder(BorderFactory.createEmptyBorder(12, 20, 10, 20));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        box.add(title);

        box.add(createRow("Sub total", formatPrice(sub)));
        box.add(createRow("Taxes (8%)", formatPrice(taxes)));

        // Divider line
        JPanel line = new JPanel();
        line.setBackground(new Color(230, 210, 180));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        box.add(Box.createVerticalStrut(10));
        box.add(line);
        box.add(Box.createVerticalStrut(10));

        box.add(createRow("Total", formatPrice(finalTotal)));

        // FINALIZE BUTTON (centered properly!)
        JButton finalizeButton = new JButton("finalize the order");
        finalizeButton.setFont(new Font("Georgia", Font.BOLD, 16));
        finalizeButton.setBackground(new Color(200, 181, 122));
        finalizeButton.setForeground(new Color(35, 30, 30));
        finalizeButton.setFocusPainted(false);
        finalizeButton.setBorder(BorderFactory.createEmptyBorder(10, 50, 10, 50));
        finalizeButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        finalizeButton.addActionListener(e -> {
            new CheckoutWindow(cartService).setVisible(true);
            dispose();
        });

        box.add(Box.createVerticalStrut(20));
        box.add(finalizeButton);
        box.add(Box.createVerticalStrut(15));

        return box;
    }

    // ============================================================
    // PRICE ROW CREATOR
    // ============================================================
    private JPanel createRow(String left, String right) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(4, 25, 4, 25));

        JLabel l = new JLabel(left);
        l.setFont(new Font("Georgia", Font.PLAIN, 18));
        l.setForeground(new Color(240, 220, 190));

        JLabel r = new JLabel(right);
        r.setFont(new Font("Georgia", Font.PLAIN, 18));
        r.setForeground(new Color(240, 220, 190));
        r.setHorizontalAlignment(SwingConstants.RIGHT);

        row.add(l, BorderLayout.WEST);
        row.add(r, BorderLayout.EAST);

        return row;
    }

    // ============================================================
    // FORMAT PRICE
    // ============================================================
    private String formatPrice(double d) {
        return String.format("%.2f €", d).replace('.', ',');
    }

    // ============================================================
    // CART ITEM PANEL
    // ============================================================
    private class BookItemPanel extends JPanel {

        private final CartItem item;
        private final JLabel qtyLabel;

        public BookItemPanel(CartItem item) {
            this.item = item;

            setOpaque(false);
            setLayout(new BorderLayout(15, 0));
            setBorder(new LineBorder(new Color(200, 181, 122), 2, true));
            setPreferredSize(new Dimension(850, 170));

            // Book Image
            ImageIcon coverIcon = ImageLoader.loadIcon("assets/" + item.getBook().getImagePath(), 120, 160);
            JLabel cover = new JLabel(coverIcon);
            add(cover, BorderLayout.WEST);

            // Center info
            JPanel center = new JPanel();
            center.setOpaque(false);
            center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
            center.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JLabel title = new JLabel(item.getBook().getTitle());
            title.setFont(new Font("Georgia", Font.BOLD, 18));
            title.setForeground(new Color(247, 223, 173));

            JLabel author = new JLabel(item.getBook().getAuthor());
            author.setForeground(new Color(240, 230, 210));

            JLabel price = new JLabel(formatPrice(item.getBook().getPrice() / 100.0));
            price.setForeground(new Color(240, 225, 190));
            price.setFont(new Font("Georgia", Font.PLAIN, 16));

            center.add(title);
            center.add(author);
            center.add(Box.createVerticalStrut(8));
            center.add(price);

            add(center, BorderLayout.CENTER);

            // Right side controls
            JPanel right = new JPanel();
            right.setOpaque(false);
            right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
            right.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JButton minus = new JButton(ImageLoader.loadIcon("assets/icons/minus.png", 22, 22));
            JButton plus = new JButton(ImageLoader.loadIcon("assets/icons/plus.png", 22, 22));
            JButton trash = new JButton(ImageLoader.loadIcon("assets/icons/trash.png", 26, 26));

            for (JButton b : new JButton[]{minus, plus, trash}) {
                b.setContentAreaFilled(false);
                b.setBorder(null);
                b.setFocusPainted(false);
            }

            qtyLabel = new JLabel("" + item.getQuantity());
            qtyLabel.setFont(new Font("Georgia", Font.BOLD, 16));
            qtyLabel.setForeground(new Color(250, 230, 200));

            JPanel qtyPanel = new JPanel();
            qtyPanel.setOpaque(false);
            qtyPanel.add(minus);
            qtyPanel.add(qtyLabel);
            qtyPanel.add(plus);

            right.add(trash);
            right.add(Box.createVerticalStrut(20));
            right.add(qtyPanel);

            add(right, BorderLayout.EAST);

            minus.addActionListener(e -> {
                int idx = cartService.getItems().indexOf(item);
                cartService.decreaseQuantity(idx);
                refreshList();
            });

            plus.addActionListener(e -> {
                int idx = cartService.getItems().indexOf(item);
                cartService.increaseQuantity(idx);
                refreshList();
            });

            trash.addActionListener(e -> {
                int idx = cartService.getItems().indexOf(item);
                cartService.removeAt(idx);
                refreshList();
            });
        }
    }
}
