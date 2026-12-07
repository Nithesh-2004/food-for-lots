package com.example.foodforlots.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface RestaurantDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertRestaurants(List<Restaurant> restaurants);

    @Query("SELECT COUNT(*) FROM restaurants")
    int getRestaurantCount();

    @Query("SELECT * FROM restaurants")
    LiveData<List<Restaurant>> getAllRestaurants();

    @Query("SELECT * FROM restaurants WHERE id = :restaurantId LIMIT 1")
    LiveData<Restaurant> getRestaurantById(int restaurantId);

    @Query("SELECT * FROM restaurants WHERE name LIKE '%' || :query || '%' OR cuisine LIKE '%' || :query || '%'")
    LiveData<List<Restaurant>> searchRestaurants(String query);

    @Query("UPDATE restaurants SET imageUrl = :imageUrl WHERE name = :name")
    void updateImageUrl(String name, String imageUrl);
}
