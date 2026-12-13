package com.library.model;

public class Book extends LibraryItem {
    private String author;
    private String genre;

    public Book(int id, String title, int year, String author, String genre) {
        super(id, title, year);
        setAuthor(author);
        setGenre(genre);
    }

    public String getAuthor() {
        return author;
    }

    public final void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author cannot be empty.");
        }
        this.author = author.trim();
    }

    public String getGenre() {
        return genre;
    }

    public final void setGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            throw new IllegalArgumentException("Genre cannot be empty.");
        }
        this.genre = genre.trim();
    }

    @Override
    public String getDetails() {
        return "Type: Book\nTitle: " + getTitle() + "\nAuthor: " + author + "\nYear: " + getYear()
                + "\nGenre: " + genre + "\nStatus: " + statusText();
    }

    @Override
    public String getCreator() {
        return author;
    }

    @Override
    public String getCategory() {
        return genre;
    }

    @Override
    public String getType() {
        return "Book";
    }

    @Override
    public String toString() {
        return "Book[id=" + getId() + ", title=" + getTitle() + ", author=" + author + ", year=" + getYear()
                + ", genre=" + genre + ", status=" + getStatus() + "]";
    }
}
