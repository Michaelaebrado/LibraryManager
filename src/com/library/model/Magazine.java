package com.library.model;

public class Magazine extends LibraryItem {
    private String publisher;
    private int issueNumber;

    public Magazine(int id, String title, int year, String publisher, int issueNumber) {
        super(id, title, year);
        setPublisher(publisher);
        setIssueNumber(issueNumber);
    }

    public String getPublisher() {
        return publisher;
    }

    public final void setPublisher(String publisher) {
        if (publisher == null || publisher.trim().isEmpty()) {
            throw new IllegalArgumentException("Publisher cannot be empty.");
        }
        this.publisher = publisher.trim();
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    public final void setIssueNumber(int issueNumber) {
        if (issueNumber <= 0) {
            throw new IllegalArgumentException("Issue number must be a positive whole number.");
        }
        this.issueNumber = issueNumber;
    }

    @Override
    public String getDetails() {
        return "Type: Magazine\nTitle: " + getTitle() + "\nPublisher: " + publisher + "\nYear: " + getYear()
                + "\nIssue number: " + issueNumber + "\nStatus: " + statusText();
    }

    @Override
    public String getCreator() {
        return publisher;
    }

    @Override
    public String getCategory() {
        return "Magazine";
    }

    @Override
    public String getType() {
        return "Magazine";
    }

    @Override
    public String toString() {
        return "Magazine[id=" + getId() + ", title=" + getTitle() + ", publisher=" + publisher + ", year=" + getYear()
                + ", issue=" + issueNumber + ", status=" + getStatus() + "]";
    }
}
