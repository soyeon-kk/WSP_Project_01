package com.example.photoviewer;

public class PostItem {
    private int id;
    private String title;
    private String text;
    private String date;
    private String imageUrl;
    private String author;

    public PostItem(int id, String title, String text, String date, String imageUrl, String author) {
        this.id = id;
        this.title = title;
        this.text = text;
        this.date = date;
        this.imageUrl = imageUrl;
        this.author = author;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getText() { return text; }
    public String getDate() { return date; }
    public String getImageUrl() { return imageUrl; }
    public String getAuthor() { return author; }
}
