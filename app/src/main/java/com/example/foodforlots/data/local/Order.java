package com.example.foodforlots.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "orders")
public class Order {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String date;
    public double totalAmount;
    public String status; // Preparing, Delivered, Cancelled
    public String addressSummary;
    /** Epoch time when this order becomes delivered. */
    public long deliveryAt;

    public Order(String date, double totalAmount, String status, String addressSummary, long deliveryAt) {
        this.date = date;
        this.totalAmount = totalAmount;
        this.status = status;
        this.addressSummary = addressSummary;
        this.deliveryAt = deliveryAt;
    }
}
