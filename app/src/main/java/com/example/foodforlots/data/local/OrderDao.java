package com.example.foodforlots.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface OrderDao {
    @Insert
    long insertOrder(Order order);

    @Insert
    void insertOrderItems(List<OrderItem> items);

    @Query("SELECT * FROM orders ORDER BY id DESC")
    LiveData<List<Order>> getAllOrders();

    @Query("SELECT * FROM orders WHERE status = :status ORDER BY id DESC")
    LiveData<List<Order>> getOrdersByStatus(String status);

    @Query("UPDATE orders SET status = 'Delivered' WHERE status = 'Preparing' AND deliveryAt > 0 AND deliveryAt <= :now")
    void markDueOrdersDelivered(long now);

    @Query("UPDATE orders SET status = 'Cancelled' WHERE id = :orderId AND status = 'Preparing'")
    void cancelPreparingOrder(int orderId);

    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    LiveData<List<OrderItem>> getOrderItems(int orderId);

    @Query("DELETE FROM orders")
    void clearAllOrders();

    @Query("DELETE FROM order_items")
    void clearAllOrderItems();
}
