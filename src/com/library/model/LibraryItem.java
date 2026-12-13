package com.library.model;

import java.time.Year;

public abstract class LibraryItem implements Borrowable {
    public static final int MIN_YEAR = 1450;

    private final int id;
    private String title;
    private int year;
    private boolean borrowed;
    private String borrowerName;

    protected LibraryItem(int id, String title, int year) {
        this.id = id;
        this.borrowerName = "";
        setTitle(title);
        setYear(year);
    }

    public static int currentYear() {
        return Year.now().getValue();
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public final void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        this.title = title.trim();
    }

    public int getYear() {
        return year;
    }

    public final void setYear(int year) {
        if (year < MIN_YEAR || year > currentYear()) {
            throw new IllegalArgumentException("Year must be between " + MIN_YEAR + " and " + currentYear() + ".");
        }
        this.year = year;
    }

    public String getBorrowerName() {
        return borrowerName;
    }

    public String getStatus() {
        return borrowed ? "Borrowed" : "Available";
    }

    protected String statusText() {
        return borrowed ? "Borrowed by " + borrowerName : "Available";
    }

    @Override
    public void borrow(String name) {
        if (borrowed) {
            throw new IllegalStateException("This item is already borrowed.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Borrower name cannot be empty.");
        }
        borrowed = true;
        borrowerName = name.trim();
    }

    @Override
    public void returnItem() {
        if (!borrowed) {
            throw new IllegalStateException("This item is not currently borrowed.");
        }
        borrowed = false;
        borrowerName = "";
    }

    @Override
    public boolean isBorrowed() {
        return borrowed;
    }

    public abstract String getDetails();

    public abstract String getCreator();

    public abstract String getCategory();

    public abstract String getType();

    @Override
    public String toString() {
        return getType() + "[id=" + id + ", title=" + title + ", year=" + year + ", status=" + getStatus() + "]";
    }
}
