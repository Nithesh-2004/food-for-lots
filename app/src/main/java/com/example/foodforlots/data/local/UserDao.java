package com.example.foodforlots.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

@Dao
public interface UserDao {
    @Insert
    long insertUser(User user);

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    User getUserByEmail(String email);

    @Query("UPDATE users SET password = :passwordHash WHERE email = :email")
    void updatePassword(String email, String passwordHash);

    @Query("SELECT * FROM users")
    java.util.List<User> getAllUsers();
}
