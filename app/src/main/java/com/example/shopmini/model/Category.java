package com.example.shopmini.model;

public class Category {
    private  String slug;
    private String name;
    private String url;

    public Category(){}

    public Category(String slug, String name) {
        this.slug = slug;
        this.name = name;
    }

    public String getSlug() {
        return slug;
    }

    public String getName() {
        return name;
    }

    public String getUrl() {
        return url;
    }
}
