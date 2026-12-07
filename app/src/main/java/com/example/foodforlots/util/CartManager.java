package com.example.foodforlots.util;

import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.foodforlots.data.local.AppDatabase;
import com.example.foodforlots.data.local.CartItem;
import com.example.foodforlots.data.local.Product;

import java.util.List;

/** Centralizes the one-restaurant-per-order rule. */
public final class CartManager {
    private CartManager() { }

    public static void addProduct(Fragment fragment, Product product) {
        AppDatabase db = AppDatabase.getDatabase(fragment.requireContext());
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<CartItem> cartItems = db.cartDao().getCartItemsDirect();
            Product cartRestaurantProduct = cartItems.isEmpty()
                    ? null : db.productDao().getProductById(cartItems.get(0).productId);

            if (cartRestaurantProduct == null
                    || cartRestaurantProduct.restaurantId == product.restaurantId) {
                addToCart(db, product);
                showAddedMessage(fragment, product.name);
                return;
            }

            fragment.requireActivity().runOnUiThread(() -> {
                if (!fragment.isAdded()) return;
                new AlertDialog.Builder(fragment.requireContext())
                        .setTitle("Start a new order?")
                        .setMessage("Your cart contains items from " + cartRestaurantProduct.restaurantName
                                + ". Orders can only include food from one restaurant at a time.")
                        .setNegativeButton("Keep current cart", null)
                        .setPositiveButton("Clear cart & add", (dialog, which) ->
                                AppDatabase.databaseWriteExecutor.execute(() -> {
                                    db.cartDao().clearCart();
                                    db.cartDao().insertOrUpdate(new CartItem(product.id, 1));
                                    showAddedMessage(fragment, product.name);
                                }))
                        .show();
            });
        });
    }

    private static void addToCart(AppDatabase db, Product product) {
        CartItem item = db.cartDao().getCartItemByProductId(product.id);
        if (item == null) {
            db.cartDao().insertOrUpdate(new CartItem(product.id, 1));
        } else {
            item.quantity += 1;
            db.cartDao().update(item);
        }
    }

    private static void showAddedMessage(Fragment fragment, String productName) {
        fragment.requireActivity().runOnUiThread(() -> {
            if (fragment.isAdded()) {
                Toast.makeText(fragment.requireContext(), productName + " added to cart!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
