package com.example.foodforlots.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "restaurants")
public class Restaurant {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String name;
    public String cuisine;
    public double rating;
    public String deliveryTime;
    public String offer;
    public String imageUrl;

    public Restaurant(String name, String cuisine, double rating, String deliveryTime, String offer, String imageUrl) {
        this.name = name;
        this.cuisine = cuisine;
        this.rating = rating;
        this.deliveryTime = deliveryTime;
        this.offer = offer;
        this.imageUrl = imageUrl;
    }
}
