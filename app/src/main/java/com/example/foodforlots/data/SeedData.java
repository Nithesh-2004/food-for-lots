package com.example.foodforlots.data;

import android.content.Context;

import com.example.foodforlots.data.local.Address;
import com.example.foodforlots.data.local.AppDatabase;
import com.example.foodforlots.data.local.Product;
import com.example.foodforlots.data.local.Restaurant;
import com.example.foodforlots.data.local.User;
import com.example.foodforlots.util.PasswordHasher;

import java.util.ArrayList;
import java.util.List;

public class SeedData {

    public static void seedIfEmpty(Context context) {
        AppDatabase db = AppDatabase.getDatabase(context);
        AppDatabase.databaseWriteExecutor.execute(() -> {
            // Seed Demo User
            if (db.userDao().getUserByEmail("demo@foodforlots.com") == null) {
                db.userDao().insertUser(new User("Demo", "demo@foodforlots.com", "9876543210", PasswordHasher.hash("password123")));
            }

            // Existing versions stored passwords in plaintext. Upgrade those values at startup.
            for (User user : db.userDao().getAllUsers()) {
                if (!PasswordHasher.isHashed(user.password)) {
                    db.userDao().updatePassword(user.email, PasswordHasher.hash(user.password));
                }
            }

            // Seed Restaurants & Products
            if (db.restaurantDao().getRestaurantCount() == 0) {
                List<Restaurant> list = new ArrayList<>();
                list.add(new Restaurant("Spice Symphony", "Indian, Biryani", 4.5, "30-40 min", "20% OFF", "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=500"));
                list.add(new Restaurant("Pizza Paradise", "Italian, Fast Food", 4.3, "25-35 min", "15% OFF", "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=500"));
                list.add(new Restaurant("Burger Bistro", "American, Burgers", 4.2, "20-30 min", "Free Delivery", "https://images.unsplash.com/photo-1550547660-d9450f859349?w=500"));
                list.add(new Restaurant("Tokyo Treats", "Japanese, Sushi", 4.7, "35-45 min", "10% OFF", "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=500"));
                list.add(new Restaurant("Sweet Tooth", "Desserts, Bakery", 4.6, "15-25 min", "Buy 1 Get 1", "https://images.unsplash.com/photo-1551024709-8f23befc6f87?w=500"));
                db.restaurantDao().insertRestaurants(list);

                List<Product> products = new ArrayList<>();
                // Biryani / Indian
                products.add(new Product("Hyderabadi Chicken Biryani", "Aromatic basmati rice cooked with succulent chicken and rich spices.", "Biryani", 299.0, 4.8, 1, "Spice Symphony", "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=500", false));
                products.add(new Product("Paneer Butter Masala", "Cottage cheese cubes cooked in a rich, creamy tomato gravy.", "Biryani", 249.0, 4.5, 1, "Spice Symphony", "https://images.unsplash.com/photo-1631452180519-c014fe946bc7?w=500", false));
                
                // Pizza
                products.add(new Product("Margherita Pizza", "Classic delight with 100% real mozzarella cheese.", "Pizza", 199.0, 4.4, 2, "Pizza Paradise", "https://images.unsplash.com/photo-1604382354936-07c5d9983bd3?w=500", false));
                products.add(new Product("Pepperoni Feast Pizza", "Loaded with spicy pepperoni and gooey cheese.", "Pizza", 349.0, 4.6, 2, "Pizza Paradise", "https://images.unsplash.com/photo-1628840042765-356cda07504e?w=500", false));

                // Burger
                products.add(new Product("Classic Cheeseburger", "Juicy beef patty grilled to perfection with cheddar cheese.", "Burger", 149.0, 4.3, 3, "Burger Bistro", "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=500", false));
                products.add(new Product("Crispy Chicken Burger", "Crispy fried chicken thigh with lettuce and mayo.", "Burger", 179.0, 4.5, 3, "Burger Bistro", "https://images.unsplash.com/photo-1586190848861-99aa4a171e90?w=500", false));

                // Sushi
                products.add(new Product("Salmon Nigiri", "Fresh slices of raw salmon over seasoned rice.", "Sushi", 399.0, 4.9, 4, "Tokyo Treats", "https://images.unsplash.com/photo-1611143669185-af224c5e3252?w=500", false));
                products.add(new Product("California Roll", "Crab, avocado, and cucumber wrapped in sushi rice.", "Sushi", 349.0, 4.7, 4, "Tokyo Treats", "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=500", false));

                // Desserts
                products.add(new Product("Chocolate Lava Cake", "Warm chocolate cake with a molten chocolate center.", "Desserts", 129.0, 4.8, 5, "Sweet Tooth", "https://images.unsplash.com/photo-1606313564200-e75d5e30476c?w=500", false));
                products.add(new Product("Gulab Jamun (2 Pcs)", "Soft fried dough balls soaked in sweet rose syrup.", "Desserts", 79.0, 4.6, 5, "Sweet Tooth", "https://images.unsplash.com/photo-1541781774459-bb2af2f05b55?w=500", false));

                db.productDao().insertProducts(products);
            }

            updateRestaurantFoodPhotos(db);
            seedExpandedMenus(db);
            updateDietaryTypes(db);
            updateProductFoodPhotos(db);

            // Seed Address
            if (db.addressDao().getAddressCount() == 0) {
                db.addressDao().insert(new Address("Home", "Demo User", "9876543210", "Flat 402, Sunshine Apts", "MG Road", "Near City Mall", "Bengaluru", "Karnataka", "560001", true));
            }
        });
    }

    /** Adds new menu items once, including for people who already had the app installed. */
    private static void seedExpandedMenus(AppDatabase db) {
        List<Product> additions = new ArrayList<>();

        // Spice Symphony — Indian
        additions.add(new Product("Butter Chicken", "Tender chicken simmered in a velvety tomato butter sauce.", "Biryani", 289.0, 4.7, 1, "Spice Symphony", "https://images.unsplash.com/photo-1603894584373-5ac82b2ae398?w=500", false));
        additions.add(new Product("Vegetable Dum Biryani", "Fragrant basmati rice layered with vegetables and warming spices.", "Biryani", 229.0, 4.5, 1, "Spice Symphony", "https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=500", false));
        additions.add(new Product("Garlic Butter Naan", "Fresh tandoor-baked naan brushed with garlic butter.", "Biryani", 59.0, 4.4, 1, "Spice Symphony", "https://images.unsplash.com/photo-1601050690597-df0568f70950?w=500", false));
        additions.add(new Product("Tandoori Chicken Tikka", "Char-grilled chicken tikka with mint chutney and onions.", "Biryani", 269.0, 4.6, 1, "Spice Symphony", "https://images.unsplash.com/photo-1599487488170-d11ec9c172f0?w=500", false));

        // Pizza Paradise — Italian
        additions.add(new Product("Four Cheese Pizza", "Mozzarella, parmesan, ricotta and cheddar on a crisp base.", "Pizza", 329.0, 4.6, 2, "Pizza Paradise", "https://images.unsplash.com/photo-1579751626657-72bc17010498?w=500", false));
        additions.add(new Product("BBQ Chicken Pizza", "Smoky barbecue chicken, onions and melty mozzarella.", "Pizza", 379.0, 4.7, 2, "Pizza Paradise", "https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=500", false));
        additions.add(new Product("Truffle Mushroom Pizza", "Roasted mushrooms, truffle cream and herbs.", "Pizza", 359.0, 4.5, 2, "Pizza Paradise", "https://images.unsplash.com/photo-1594007654729-407eedc4be65?w=500", false));
        additions.add(new Product("Garlic Breadsticks", "Oven-baked breadsticks served with rich marinara dip.", "Pizza", 129.0, 4.4, 2, "Pizza Paradise", "https://images.unsplash.com/photo-1619531040576-f9416740661b?w=500", false));

        // Burger Bistro — American
        additions.add(new Product("Smoky BBQ Burger", "Flame-grilled patty, cheddar, onion rings and barbecue sauce.", "Burger", 219.0, 4.6, 3, "Burger Bistro", "https://images.unsplash.com/photo-1553979459-d2229ba7433b?w=500", false));
        additions.add(new Product("Spicy Veggie Burger", "Crispy vegetable patty with jalapeños and chipotle mayo.", "Burger", 159.0, 4.4, 3, "Burger Bistro", "https://images.unsplash.com/photo-1520072959219-c595dc870360?w=500", false));
        additions.add(new Product("Loaded Cheese Fries", "Golden fries with cheese sauce, herbs and a smoky kick.", "Burger", 139.0, 4.5, 3, "Burger Bistro", "https://images.unsplash.com/photo-1573080496219-bb080dd4f877?w=500", false));
        additions.add(new Product("Classic Chicken Wings", "Six crispy wings tossed in the house hot sauce.", "Burger", 239.0, 4.5, 3, "Burger Bistro", "https://images.unsplash.com/photo-1527477396000-e27163b481c2?w=500", false));

        // Tokyo Treats — Japanese
        additions.add(new Product("Spicy Tuna Roll", "Tuna, cucumber and spicy mayo rolled in seasoned rice.", "Sushi", 379.0, 4.7, 4, "Tokyo Treats", "https://images.unsplash.com/photo-1579584425555-c3ce17fd4351?w=500", false));
        additions.add(new Product("Chicken Teriyaki Bowl", "Glazed chicken with steamed rice, greens and sesame.", "Sushi", 319.0, 4.6, 4, "Tokyo Treats", "https://images.unsplash.com/photo-1547592180-85f173990554?w=500", false));
        additions.add(new Product("Miso Ramen", "Comforting broth with noodles, egg, scallions and nori.", "Sushi", 289.0, 4.5, 4, "Tokyo Treats", "https://images.unsplash.com/photo-1562376552-0d160a2f238d?w=500", false));
        additions.add(new Product("Edamame with Sea Salt", "Steamed edamame pods finished with flaky sea salt.", "Sushi", 129.0, 4.3, 4, "Tokyo Treats", "https://www.heavenlynnhealthy.com/wp-content/uploads/2019/04/edamame-sesam.jpg", false));

        // Sweet Tooth — Desserts and bakery
        additions.add(new Product("New York Cheesecake", "Classic baked cheesecake with a buttery biscuit base.", "Desserts", 169.0, 4.7, 5, "Sweet Tooth", "https://images.unsplash.com/photo-1524351199678-941a58a3df50?w=500", false));
        additions.add(new Product("Belgian Waffle", "Golden waffle served with chocolate sauce and fresh berries.", "Desserts", 189.0, 4.6, 5, "Sweet Tooth", "https://images.unsplash.com/photo-1562376552-0d160a2f238d?w=500", false));
        additions.add(new Product("Chocolate Brownie Sundae", "Fudgy brownie, vanilla ice cream and hot chocolate sauce.", "Desserts", 179.0, 4.8, 5, "Sweet Tooth", "https://images.unsplash.com/photo-1564355808539-22fda35bed7e?w=500", false));
        additions.add(new Product("Almond Croissant", "Buttery laminated pastry filled with almond cream.", "Desserts", 109.0, 4.4, 5, "Sweet Tooth", "https://images.unsplash.com/photo-1555507036-ab1f4038808a?w=500", false));

        for (Product product : additions) {
            if (db.productDao().getProductByName(product.name) == null) {
                db.productDao().insertProducts(java.util.Collections.singletonList(product));
            }
        }
    }

    /** Uses cuisine-specific food photography instead of a generic launcher image. */
    private static void updateRestaurantFoodPhotos(AppDatabase db) {
        db.restaurantDao().updateImageUrl("Spice Symphony", "https://images.unsplash.com/photo-1585937421612-70a008356fbe?w=900");
        db.restaurantDao().updateImageUrl("Pizza Paradise", "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=900");
        db.restaurantDao().updateImageUrl("Burger Bistro", "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=900");
        db.restaurantDao().updateImageUrl("Tokyo Treats", "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=900");
        db.restaurantDao().updateImageUrl("Sweet Tooth", "https://images.unsplash.com/photo-1551024506-0bccd828d307?w=900");
    }

    /** Keeps the four easily-misidentified dishes paired with specific food photography. */
    private static void updateProductFoodPhotos(AppDatabase db) {
        db.productDao().updateImageUrl("Edamame with Sea Salt", "https://images.unsplash.com/photo-1774988209357-118055b25210?auto=format&fit=crop&w=700&q=85");
        db.productDao().updateImageUrl("Crispy Chicken Burger", "https://images.unsplash.com/photo-1778449690398-25637cfdb822?auto=format&fit=crop&w=700&q=85");
        db.productDao().updateImageUrl("Gulab Jamun (2 Pcs)", "https://images.unsplash.com/photo-1593701461250-d7b22dfd3a77?auto=format&fit=crop&w=700&q=85");
        db.productDao().updateImageUrl("Garlic Butter Naan", "https://images.unsplash.com/photo-1725483990150-61a9fbd746d1?auto=format&fit=crop&w=700&q=85");
        db.productDao().updateImageUrl("Belgian Waffle", "https://images.unsplash.com/photo-1562376552-0d160a2f238d?auto=format&fit=crop&w=700&q=85");
    }

    private static void updateDietaryTypes(AppDatabase db) {
        String[] vegetarianItems = {
                "Paneer Butter Masala", "Vegetable Dum Biryani", "Garlic Butter Naan",
                "Margherita Pizza", "Four Cheese Pizza", "Truffle Mushroom Pizza", "Garlic Breadsticks",
                "Spicy Veggie Burger", "Loaded Cheese Fries", "Edamame with Sea Salt", "Miso Ramen",
                "Chocolate Lava Cake", "Gulab Jamun (2 Pcs)", "New York Cheesecake", "Belgian Waffle",
                "Chocolate Brownie Sundae", "Almond Croissant"
        };
        for (String name : vegetarianItems) {
            db.productDao().setVegetarianByName(name, true);
        }
    }
}
