package com.example.foodforlots.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface AddressDao {
    @Insert
    long insert(Address address);

    @Update
    void update(Address address);

    @Delete
    void delete(Address address);

    @Query("SELECT COUNT(*) FROM addresses")
    int getAddressCount();

    @Query("SELECT * FROM addresses")
    LiveData<List<Address>> getAllAddresses();

    @Query("SELECT * FROM addresses WHERE isDefault = 1 LIMIT 1")
    Address getDefaultAddress();

    @Query("SELECT * FROM addresses WHERE id = :addressId LIMIT 1")
    Address getAddressById(int addressId);

    @Query("UPDATE addresses SET isDefault = 0")
    void resetDefaultAddress();
}
