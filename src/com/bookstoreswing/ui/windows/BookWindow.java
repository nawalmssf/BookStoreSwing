package com.bookstoreswing.ui.windows;

import javax.swing.*;
import java.awt.*;

import com.bookstoreswing.ui.components.HeaderPanel;
import com.bookstoreswing.ui.panels.BooksPanel;
import com.bookstoreswing.app.MainApp;
import com.bookstoreswing.utils.ImageLoader;

public class BookWindow extends JFrame {

    private final Color OVERLAY_COLOR = new Color(20, 10, 10, 180);

    // we keep the panel as a field so we can reuse/apply search
    private BooksPanel panel;

    // ---------- DEFAULT: no initial search ----------
    public BookWindow() {
        init(null);
    }

    // ---------- WITH INITIAL QUERY (used from HomeWindow) ----------
    public BookWindow(String initialQuery) {
        init(initialQuery);
    }

    // ---------- COMMON INIT ----------
    private void init(String initialQuery) {
        setTitle("Antiquarian - Books Collection");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        Image bg = ImageLoader.loadBackgroundImage(getWidth(), getHeight());

        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bg != null) {
                    g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
                }
                g.setColor(OVERLAY_COLOR);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        root.setOpaque(false);
        setContentPane(root);

        // ===== HEADER =====
        HeaderPanel header = new HeaderPanel("Antiquarian");
        header.setActivePage("Books");

        header.addHomeListener(e -> {
            dispose();
            new HomeWindow().setVisible(true);
        });
        header.addBooksListener(e -> {}); // already here
        header.addFavoriteListener(e -> {
            dispose();
            new FavoriteWindow(MainApp.FAVORITES).setVisible(true);
        });
        header.addCartListener(e -> {
            dispose();
            new CartPage(MainApp.CART).setVisible(true);
        });

        root.add(header, BorderLayout.NORTH);

        // ===== BOOKS CONTENT =====
        panel = new BooksPanel(MainApp.CART);

        // if we were called with a query (from Home search), apply it once
        if (initialQuery != null && !initialQuery.trim().isEmpty()) {
            panel.applySearch(initialQuery.trim());
        }

        // header search: filter current BooksPanel
        header.setSearchListener(evt -> {
            String q = evt.getActionCommand();
            if (q == null) q = "";
            q = q.trim();
            panel.applySearch(q); // empty string = show all
        });

        JScrollPane scroll = new JScrollPane(panel);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        root.add(scroll, BorderLayout.CENTER);
    }
}
