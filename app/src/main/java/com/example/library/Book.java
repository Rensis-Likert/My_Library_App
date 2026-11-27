package com.example.bookshelf;

public class Book {
    private int id;
    private String title;
    private String author;
    private int yearPublished;
    private boolean available;

    public Book(int id, String title, String author, int yearPublished, boolean available) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.yearPublished = yearPublished;
        this.available = available;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getYearPublished() { return yearPublished; }
    public boolean isAvailable() { return available; }
}