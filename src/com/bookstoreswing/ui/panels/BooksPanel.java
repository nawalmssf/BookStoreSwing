package com.bookstoreswing.ui.panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.bookstoreswing.model.Book;
import com.bookstoreswing.service.BookService;
import com.bookstoreswing.service.CartService;
import com.bookstoreswing.ui.components.BookCardPanel;

public class BooksPanel extends JPanel {

    private final BookService bookService;
    private final CartService cartService;

    private JPanel booksGridPanel;
    private JComboBox<String> categoryComboBox;
    private JTextField searchField;

    // NORMAL
    public BooksPanel(CartService cartService) {
        this.bookService = new BookService();
        this.cartService = cartService;
        initializeUI();
    }

    // SEARCH MODE
    public BooksPanel(CartService cartService, String query) {
        this(cartService);
        if (query != null && !query.isEmpty()) applySearch(query);
    }


    private void initializeUI() {
        setOpaque(false);
        setLayout(new BorderLayout());

        add(createHeaderPanel(), BorderLayout.NORTH);

        booksGridPanel = new JPanel(new GridLayout(0, 3, 20, 20));
        booksGridPanel.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(booksGridPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);

        loadBooks("All books");
    }


    private JPanel createHeaderPanel() {

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));

        // ---------------- TITLE ----------------
        JLabel title = new JLabel("Our Collection");
        title.setForeground(new Color(245, 235, 220));
        title.setFont(new Font("Serif", Font.BOLD, 32));

        JLabel subtitle = new JLabel("Browse through our extensive collection of rare and vintage literature");
        subtitle.setForeground(new Color(210, 190, 170));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.add(title, BorderLayout.NORTH);
        titlePanel.add(subtitle, BorderLayout.SOUTH);

        // ---------------- SEARCH FIELD ----------------
        searchField = new JTextField("Search by title or authors...");
        searchField.setForeground(new Color(70, 50, 40));
        searchField.setBackground(new Color(230, 210, 190));
        searchField.setCaretColor(new Color(70, 50, 40));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 180, 160), 2),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        searchField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) {
                if (searchField.getText().contains("Search")) searchField.setText("");
            }
            @Override public void focusLost(java.awt.event.FocusEvent e) {
                if (searchField.getText().isEmpty()) searchField.setText("Search by title or authors...");
            }
        });

        JButton searchBtn = new JButton("🔍");
        searchBtn.setPreferredSize(new Dimension(45, 35));
        searchBtn.setBackground(new Color(180, 150, 130));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setBorder(BorderFactory.createLineBorder(new Color(200, 180, 160), 1));

        searchBtn.addActionListener(e -> applySearch(searchField.getText().trim()));

        JPanel searchBox = new JPanel(new BorderLayout());
        searchBox.setOpaque(false);
        searchBox.add(searchField, BorderLayout.CENTER);
        searchBox.add(searchBtn, BorderLayout.EAST);

        // ---------------- DROPDOWN ----------------
        categoryComboBox = new JComboBox<>();
        String[] categories = {"All books", "Romance", "Historical", "Fantasy", "Guerre"};
        for (String c : categories) categoryComboBox.addItem(c);

        categoryComboBox.addActionListener(e ->
                loadBooks(categoryComboBox.getSelectedItem().toString())
        );

        JPanel filterRow = new JPanel(new BorderLayout());
        filterRow.setOpaque(false);
        filterRow.add(searchBox, BorderLayout.CENTER);
        filterRow.add(categoryComboBox, BorderLayout.EAST);

        // ---------------- CATEGORY BUTTON BAR (RESTORED) ----------------
        JPanel categoriesBarPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        categoriesBarPanel.setOpaque(false);

        for (String category : categories) {
            JButton btn = new JButton(category);
            btn.setFont(new Font("SansSerif", Font.PLAIN, 14));
            btn.setForeground(new Color(245, 235, 220));
            btn.setBackground(new Color(100, 80, 70));
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 180, 160), 1),
                    BorderFactory.createEmptyBorder(10, 20, 10, 20)
            ));

            btn.addActionListener(e -> {
                categoryComboBox.setSelectedItem(category);
                loadBooks(category);
            });

            categoriesBarPanel.add(btn);
        }

        // ---------------- FINAL HEADER ASSEMBLY ----------------
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(titlePanel, BorderLayout.NORTH);
        top.add(filterRow, BorderLayout.CENTER);
        top.add(categoriesBarPanel, BorderLayout.SOUTH);

        header.add(top, BorderLayout.NORTH);

        return header;
    }


    private void loadBooks(String category) {
        List<Book> books;

        if (category.equals("All books"))
            books = bookService.getAllBooks();
        else
            books = bookService.getBooksByCategory(category);

        updateGrid(books);
    }


    public void applySearch(String query) {
        if (query == null) query = "";
        final String q = query.toLowerCase();

        List<Book> all = bookService.getAllBooks();

        List<Book> result = all.stream()
                .filter(b ->
                        b.getTitle().toLowerCase().contains(q) ||
                        b.getAuthor().toLowerCase().contains(q)
                )
                .collect(Collectors.toList());

        updateGrid(result);
    }


    private void updateGrid(List<Book> books) {
        booksGridPanel.removeAll();

        if (books.isEmpty()) {
            JLabel msg = new JLabel("No books found");
            msg.setForeground(new Color(210, 190, 170));
            msg.setHorizontalAlignment(SwingConstants.CENTER);
            booksGridPanel.setLayout(new BorderLayout());
            booksGridPanel.add(msg, BorderLayout.CENTER);

        } else {
            booksGridPanel.setLayout(new GridLayout(0, 3, 20, 20));
            for (Book b : books)
                booksGridPanel.add(new BookCardPanel(b, cartService));
        }

        booksGridPanel.revalidate();
        booksGridPanel.repaint();
    }
}
