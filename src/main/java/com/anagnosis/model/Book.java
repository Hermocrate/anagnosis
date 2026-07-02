package com.anagnosis.model;

import java.time.LocalDate;
import java.util.UUID;

public class Book {
    private final String id;
    private String title;
    private String author;
    private String genre;
    private String year;
    private boolean owned;
    private BookStatus status;
    private String comment;
    private LocalDate addedDate;
    private LocalDate readDate;
    private String coverPath;

    public Book(String title, String author, String genre, String year, boolean owned, BookStatus status, String comment, LocalDate readDate, String coverPath) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.year = year;
        this.owned = owned;
        this.status = status;
        this.comment = comment;
        this.addedDate = LocalDate.now();
        this.readDate = readDate;
        this.coverPath = coverPath;
    }

    public Book(String id, String title, String author, String genre, String year, boolean owned, BookStatus status, String comment, LocalDate addedDate, LocalDate readDate, String coverPath) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.year = year;
        this.owned = owned;
        this.status = status;
        this.comment = comment;
        this.addedDate = addedDate;
        this.readDate = readDate;
        this.coverPath = coverPath;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }
    public boolean isOwned() { return owned; }
    public void setOwned(boolean owned) { this.owned = owned; }
    public BookStatus getStatus() { return status; }
    public void setStatus(BookStatus status) { this.status = status; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public LocalDate getAddedDate() { return addedDate; }
    public void setAddedDate(LocalDate addedDate) { this.addedDate = addedDate; }
    public LocalDate getReadDate() { return readDate; }
    public void setReadDate(LocalDate readDate) { this.readDate = readDate; }
    public String getCoverPath() { return coverPath; }
    public void setCoverPath(String coverPath) { this.coverPath = coverPath; }
}
