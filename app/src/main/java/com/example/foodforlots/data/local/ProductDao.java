package com.example.foodforlots.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ProductDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertProducts(List<Product> products);

    @Query("SELECT * FROM products")
    LiveData<List<Product>> getAllProducts();

    @Query("SELECT * FROM products ORDER BY rating DESC, id ASC LIMIT 3")
    LiveData<List<Product>> getPopularProducts();

    @Query("SELECT * FROM products WHERE category = :category")
    LiveData<List<Product>> getProductsByCategory(String category);

    @Query("SELECT * FROM products WHERE restaurantId = :restaurantId")
    LiveData<List<Product>> getProductsByRestaurant(int restaurantId);

    @Query("SELECT * FROM products WHERE isFavorite = 1")
    LiveData<List<Product>> getFavoriteProducts();

    @Query("SELECT * FROM products WHERE name LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%'")
    LiveData<List<Product>> searchProducts(String query);

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    Product getProductById(int id);

    @Query("SELECT * FROM products WHERE name = :name LIMIT 1")
    Product getProductByName(String name);

    @Query("UPDATE products SET isVegetarian = :isVegetarian WHERE name = :name")
    void setVegetarianByName(String name, boolean isVegetarian);

    @Query("UPDATE products SET imageUrl = :imageUrl WHERE name = :name")
    void updateImageUrl(String name, String imageUrl);

    @Update
    void updateProduct(Product product);
}
