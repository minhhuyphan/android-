package com.example.tvphim.activity;

public class Movie {
    private int id;
    private int imageRes;
    private String name;
    private String status;
    private String genre;

    public Movie(int id, int imageRes, String name, String status, String genre) {
        this.id = id;
        this.imageRes = imageRes;
        this.name = name;
        this.status = status;
        this.genre = genre;
    }

    public int getId() { return id; }
    public int getImageRes() { return imageRes; }
    public String getName() { return name; }
    public String getStatus() { return status; }
    public String getGenre() { return genre; }
}
