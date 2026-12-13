package com.library.ui;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;
import com.library.service.Library;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;

public class MainFrame extends JFrame {
    private static final String[] COLUMNS = {"ID", "Type", "Title", "Author", "Year", "Genre", "Status"};

    private final Library library = new Library();
    private final ItemFormPanel formPanel = new ItemFormPanel();
    private String activeFilter = "";

    private final JTextField searchField = new JTextField(20);

    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return (column == 0 || column == 4) ? Integer.class : String.class;
        }
    };
    private final JTable table = new JTable(tableModel);

    public MainFrame() {
        super("Personal Library Manager");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(950, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));
        setJMenuBar(buildMenuBar());
        add(buildTopPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildButtonPanel(), BorderLayout.SOUTH);
        configureTable();
        loadSampleData();
        refreshTable();
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem saveItem = new JMenuItem("Save...");
        JMenuItem loadItem = new JMenuItem("Load...");
        JMenuItem exitItem = new JMenuItem("Exit");
        saveItem.addActionListener(e -> saveToFile());
        loadItem.addActionListener(e -> loadFromFile());
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        bar.add(fileMenu);
        return bar;
    }

    private JPanel buildTopPanel() {
        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");
        searchButton.addActionListener(e -> applySearch());
        searchField.addActionListener(e -> applySearch());
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            applySearch();
        });
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search by title or author:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        top.add(formPanel, BorderLayout.CENTER);
        top.add(searchPanel, BorderLayout.SOUTH);
        return top;
    }

    private JPanel buildButtonPanel() {
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        JButton borrowButton = new JButton("Borrow");
        JButton returnButton = new JButton("Return");
        JButton clearButton = new JButton("Clear Form");
        addButton.addActionListener(e -> addItem());
        updateButton.addActionListener(e -> updateItem());
        deleteButton.addActionListener(e -> deleteItem());
        borrowButton.addActionListener(e -> borrowItem());
        returnButton.addActionListener(e -> returnItem());
        clearButton.addActionListener(e -> clearForm());
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        panel.add(addButton);
        panel.add(updateButton);
        panel.add(deleteButton);
        panel.add(borrowButton);
        panel.add(returnButton);
        panel.add(clearButton);
        return panel;
    }

    private void configureTable() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(24);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedIntoForm();
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showDetails();
                }
            }
        });
    }

    private void loadSampleData() {
        library.add(new Book(library.getNextId(), "The Silent Harbor", 2015, "Elena Marquez", "Mystery"));
        library.add(new Book(library.getNextId(), "Starlight Protocol", 2021, "Daniel Reyes", "Science Fiction"));
        library.add(new Book(library.getNextId(), "Roots of the Valley", 1998, "Amara Okafor", "History"));
        LibraryItem garden = new Book(library.getNextId(), "A Garden of Small Things", 2010, "Lina Torres", "Fiction");
        garden.borrow("Alex Rivera");
        library.add(garden);
        library.add(new Magazine(library.getNextId(), "Tech Weekly", 2024, "Northwind Media", 18));
        library.add(new Magazine(library.getNextId(), "Home and Garden Monthly", 2022, "Greenleaf Publishing", 7));
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (LibraryItem item : library.search(activeFilter)) {
            tableModel.addRow(new Object[]{item.getId(), item.getType(), item.getTitle(), item.getCreator(),
                    item.getYear(), item.getCategory(), item.getStatus()});
        }
    }

    private LibraryItem getSelectedItem() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        int id = (Integer) tableModel.getValueAt(modelRow, 0);
        return library.findById(id);
    }

    private void loadSelectedIntoForm() {
        LibraryItem item = getSelectedItem();
        if (item != null) {
            formPanel.showItem(item);
        }
    }

    private void clearForm() {
        table.clearSelection();
        formPanel.clear();
    }

    private void addItem() {
        LibraryItem item = formPanel.buildItem(library.getNextId());
        if (item == null) {
            return;
        }
        library.add(item);
        clearForm();
        refreshTable();
    }

    private void updateItem() {
        LibraryItem selected = getSelectedItem();
        if (selected == null) {
            showInfo("Select a row in the table first.");
            return;
        }
        LibraryItem replacement = formPanel.buildItem(selected.getId());
        if (replacement == null) {
            return;
        }
        library.update(replacement);
        clearForm();
        refreshTable();
    }

    private void deleteItem() {
        LibraryItem selected = getSelectedItem();
        if (selected == null) {
            showInfo("Select a row in the table first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this, "Delete this item: " + selected.getTitle() + "?",
                "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            library.remove(selected.getId());
            clearForm();
            refreshTable();
        }
    }

    private void borrowItem() {
        LibraryItem item = getSelectedItem();
        if (item == null) {
            showInfo("Select a row in the table first.");
            return;
        }
        if (item.isBorrowed()) {
            showInfo("This item is already borrowed by " + item.getBorrowerName() + ".");
            return;
        }
        String name = JOptionPane.showInputDialog(this, "Enter the borrower name:", "Borrow item",
                JOptionPane.QUESTION_MESSAGE);
        if (name == null) {
            return;
        }
        try {
            item.borrow(name);
            clearForm();
            refreshTable();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private void returnItem() {
        LibraryItem item = getSelectedItem();
        if (item == null) {
            showInfo("Select a row in the table first.");
            return;
        }
        try {
            item.returnItem();
            clearForm();
            refreshTable();
        } catch (IllegalStateException ex) {
            showInfo(ex.getMessage());
        }
    }

    private void applySearch() {
        activeFilter = searchField.getText().trim();
        clearForm();
        refreshTable();
    }

    private void showDetails() {
        LibraryItem item = getSelectedItem();
        if (item != null) {
            JOptionPane.showMessageDialog(this, item.getDetails(), "Item details", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void saveToFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        try {
            library.saveToFile(file);
            showInfo("Library saved to " + file.getName() + ".");
        } catch (IOException ex) {
            showError("Could not save the file: " + ex.getMessage());
        }
    }

    private void loadFromFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            library.loadFromFile(chooser.getSelectedFile());
            activeFilter = "";
            searchField.setText("");
            clearForm();
            refreshTable();
        } catch (IOException ex) {
            showError("Could not load the file: " + ex.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }
}