package com.example.foodforlots.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "addresses")
public class Address {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String label; // Home, Work, etc.
    public String recipientName;
    public String phone;
    public String houseBuilding;
    public String streetArea;
    public String landmark;
    public String city;
    public String state;
    public String postalCode;
    public boolean isDefault;

    public Address(String label, String recipientName, String phone, String houseBuilding, String streetArea, String landmark, String city, String state, String postalCode, boolean isDefault) {
        this.label = label;
        this.recipientName = recipientName;
        this.phone = phone;
        this.houseBuilding = houseBuilding;
        this.streetArea = streetArea;
        this.landmark = landmark;
        this.city = city;
        this.state = state;
        this.postalCode = postalCode;
        this.isDefault = isDefault;
    }
}
