package com.example.foodforlots.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface CartDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrUpdate(CartItem cartItem);

    @Query("SELECT * FROM cart_items")
    LiveData<List<CartItem>> getCartItemsLiveData();

    @Query("SELECT * FROM cart_items")
    List<CartItem> getCartItemsDirect();

    @Query("SELECT * FROM cart_items WHERE productId = :productId LIMIT 1")
    CartItem getCartItemByProductId(int productId);

    @Update
    void update(CartItem cartItem);

    @Query("DELETE FROM cart_items WHERE productId = :productId")
    void deleteByProductId(int productId);

    @Query("DELETE FROM cart_items")
    void clearCart();
}
