package com.library.ui;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.GridLayout;

public class ItemFormPanel extends JPanel {
    private static final String[] TYPES = {"Book", "Magazine"};
    private static final String[] GENRES = {"Fiction", "Non-Fiction", "Fantasy", "Science Fiction", "Mystery",
            "Biography", "History", "Science", "Technology", "Other"};

    private final JComboBox<String> typeCombo = new JComboBox<>(TYPES);
    private final JTextField titleField = new JTextField();
    private final JLabel creatorLabel = new JLabel("Author:");
    private final JTextField creatorField = new JTextField();
    private final JTextField yearField = new JTextField();
    private final JComboBox<String> genreCombo = new JComboBox<>(GENRES);
    private final JTextField issueField = new JTextField();

    public ItemFormPanel() {
        super(new GridLayout(3, 4, 8, 8));
        setBorder(BorderFactory.createTitledBorder("Item details"));
        add(new JLabel("Type:"));
        add(typeCombo);
        add(new JLabel("Title:"));
        add(titleField);
        add(creatorLabel);
        add(creatorField);
        add(new JLabel("Year:"));
        add(yearField);
        add(new JLabel("Genre:"));
        add(genreCombo);
        add(new JLabel("Issue #:"));
        add(issueField);
        typeCombo.addActionListener(e -> updateTypeControls());
        updateTypeControls();
    }

    public void showItem(LibraryItem item) {
        typeCombo.setSelectedItem(item.getType());
        titleField.setText(item.getTitle());
        creatorField.setText(item.getCreator());
        yearField.setText(String.valueOf(item.getYear()));
        if (item instanceof Book book) {
            DefaultComboBoxModel<String> model = (DefaultComboBoxModel<String>) genreCombo.getModel();
            if (model.getIndexOf(book.getGenre()) < 0) {
                genreCombo.addItem(book.getGenre());
            }
            genreCombo.setSelectedItem(book.getGenre());
            issueField.setText("");
        } else if (item instanceof Magazine magazine) {
            issueField.setText(String.valueOf(magazine.getIssueNumber()));
        }
    }

    public void clear() {
        titleField.setText("");
        creatorField.setText("");
        yearField.setText("");
        issueField.setText("");
        genreCombo.setSelectedIndex(0);
        typeCombo.setSelectedIndex(0);
        updateTypeControls();
    }

    public LibraryItem buildItem(int id) {
        boolean isBook = "Book".equals(typeCombo.getSelectedItem());
        String title = titleField.getText().trim();
        String creator = creatorField.getText().trim();
        if (title.isEmpty()) {
            showError("Title cannot be empty.");
            return null;
        }
        if (creator.isEmpty()) {
            showError((isBook ? "Author" : "Publisher") + " cannot be empty.");
            return null;
        }
        int year;
        try {
            year = Integer.parseInt(yearField.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Year must be a whole number between " + LibraryItem.MIN_YEAR + " and "
                    + LibraryItem.currentYear() + ".");
            return null;
        }
        int issue = 0;
        if (!isBook) {
            try {
                issue = Integer.parseInt(issueField.getText().trim());
            } catch (NumberFormatException ex) {
                showError("Issue number must be a whole number.");
                return null;
            }
        }
        try {
            if (isBook) {
                return new Book(id, title, year, creator, (String) genreCombo.getSelectedItem());
            }
            return new Magazine(id, title, year, creator, issue);
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
            return null;
        }
    }

    private void updateTypeControls() {
        boolean isBook = "Book".equals(typeCombo.getSelectedItem());
        genreCombo.setEnabled(isBook);
        issueField.setEnabled(!isBook);
        creatorLabel.setText(isBook ? "Author:" : "Publisher:");
        if (isBook) {
            issueField.setText("");
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
