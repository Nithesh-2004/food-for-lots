package com.example.foodforlots.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "products")
public class Product {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String name;
    public String description;
    public String category; // e.g. "Pizza", "Burger", "Biryani", "Sushi", "Desserts"
    public double price;
    public double rating;
    public int restaurantId;
    public String restaurantName;
    public String imageUrl;
    public boolean isFavorite;
    public boolean isVegetarian;

    public Product(String name, String description, String category, double price, double rating, int restaurantId, String restaurantName, String imageUrl, boolean isFavorite) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.price = price;
        this.rating = rating;
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.imageUrl = imageUrl;
        this.isFavorite = isFavorite;
    }
}
