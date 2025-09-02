package com.example.AraliyaHotels.model;

import java.text.NumberFormat;
import java.util.Locale;

public class Room {
    private String id;
    private String name;
    private String description;
    private double price;
    private double breakfastPrice;
    private String imageUrl;

    public Room(String id, String name, String description, double price, double breakfastPrice, String imageUrl) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.breakfastPrice = breakfastPrice;
        this.imageUrl = imageUrl;
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getName() {
        return name != null ? name : "";
    }

    public String getDescription() {
        return description != null ? description : "";
    }

    public double getPrice() {
        return price;
    }

    public double getBreakfastPrice() {
        return breakfastPrice;
    }

    public String getImageUrl() {
        return imageUrl != null ? imageUrl : "";
    }

    // Helper methods
    public String getFormattedPrice() {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(Locale.getDefault());
        return "Room Only: " + formatter.format(price);
    }

    public String getFormattedBreakfastPrice() {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(Locale.getDefault());
        return "Bed and Breakfast: " + formatter.format(breakfastPrice);
    }

    public boolean hasImage() {
        return imageUrl != null && !imageUrl.trim().isEmpty();
    }
}
