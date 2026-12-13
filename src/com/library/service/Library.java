package com.library.service;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Library {
    private final ArrayList<LibraryItem> items = new ArrayList<>();
    private int nextId = 1;

    public int getNextId() {
        return nextId;
    }

    public void add(LibraryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }
        if (findById(item.getId()) != null) {
            throw new IllegalArgumentException("An item with this id already exists.");
        }
        items.add(item);
        nextId = Math.max(nextId, item.getId() + 1);
    }

    public boolean remove(int id) {
        return items.removeIf(item -> item.getId() == id);
    }

    public boolean update(LibraryItem replacement) {
        for (int i = 0; i < items.size(); i++) {
            LibraryItem old = items.get(i);
            if (old.getId() == replacement.getId()) {
                if (old.isBorrowed()) {
                    replacement.borrow(old.getBorrowerName());
                }
                items.set(i, replacement);
                return true;
            }
        }
        return false;
    }

    public LibraryItem findById(int id) {
        for (LibraryItem item : items) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    public List<LibraryItem> getAll() {
        return new ArrayList<>(items);
    }

    public List<LibraryItem> search(String keyword) {
        String key = keyword == null ? "" : keyword.trim().toLowerCase();
        ArrayList<LibraryItem> result = new ArrayList<>();
        for (LibraryItem item : items) {
            if (key.isEmpty()
                    || item.getTitle().toLowerCase().contains(key)
                    || item.getCreator().toLowerCase().contains(key)) {
                result.add(item);
            }
        }
        return result;
    }

    public int size() {
        return items.size();
    }

    public void saveToFile(File file) throws IOException {
        try (BufferedWriter out = new BufferedWriter(new FileWriter(file))) {
            for (LibraryItem item : items) {
                String line;
                if (item instanceof Book book) {
                    line = String.join("\t", "BOOK", String.valueOf(book.getId()), clean(book.getTitle()),
                            String.valueOf(book.getYear()), clean(book.getAuthor()), clean(book.getGenre()),
                            clean(book.getBorrowerName()));
                } else if (item instanceof Magazine magazine) {
                    line = String.join("\t", "MAGAZINE", String.valueOf(magazine.getId()), clean(magazine.getTitle()),
                            String.valueOf(magazine.getYear()), clean(magazine.getPublisher()),
                            String.valueOf(magazine.getIssueNumber()), clean(magazine.getBorrowerName()));
                } else {
                    continue;
                }
                out.write(line);
                out.newLine();
            }
        }
    }

    public void loadFromFile(File file) throws IOException {
        ArrayList<LibraryItem> loaded = new ArrayList<>();
        int maxId = 0;
        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = in.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    LibraryItem item = parseLine(line);
                    loaded.add(item);
                    maxId = Math.max(maxId, item.getId());
                } catch (RuntimeException e) {
                    throw new IOException("Invalid data on line " + lineNumber + ".", e);
                }
            }
        }
        items.clear();
        items.addAll(loaded);
        nextId = maxId + 1;
    }

    private LibraryItem parseLine(String line) {
        String[] parts = line.split("\t", -1);
        if (parts.length != 7) {
            throw new IllegalArgumentException("Wrong number of fields.");
        }
        int id = Integer.parseInt(parts[1].trim());
        int year = Integer.parseInt(parts[3].trim());
        LibraryItem item;
        if (parts[0].equals("BOOK")) {
            item = new Book(id, parts[2], year, parts[4], parts[5]);
        } else if (parts[0].equals("MAGAZINE")) {
            item = new Magazine(id, parts[2], year, parts[4], Integer.parseInt(parts[5].trim()));
        } else {
            throw new IllegalArgumentException("Unknown item type.");
        }
        if (!parts[6].trim().isEmpty()) {
            item.borrow(parts[6]);
        }
        return item;
    }

    private String clean(String text) {
        return text.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ');
    }
}
