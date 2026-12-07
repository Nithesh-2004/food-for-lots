package com.example.foodforlots;

import android.os.Bundle;
import android.content.res.ColorStateList;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.foodforlots.data.SeedData;
import com.example.foodforlots.data.local.AppDatabase;
import com.example.foodforlots.util.SharedPrefManager;
import com.example.foodforlots.util.BackgroundStyle;

public class MainActivity extends AppCompatActivity {

    private NavController navController;
    private LinearLayout bottomNavigationView;
    private TextView cartBadge;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SharedPrefManager prefManager = new SharedPrefManager(this);
        if (prefManager.isDarkMode()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_main);

        View navHostView = findViewById(R.id.nav_host_fragment);
        View bottomNavView = findViewById(R.id.bottom_navigation);
        ViewCompat.setOnApplyWindowInsetsListener(navHostView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            // Keep every fragment, including the cart header, below the status bar.
            v.setPadding(0, systemBars.top, 0, 0);
            return insets;
        });
        ViewCompat.setOnApplyWindowInsetsListener(bottomNavView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, 0, 0, systemBars.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(navHostView);
        ViewCompat.requestApplyInsets(bottomNavView);

        // Seed data if database is empty
        SeedData.seedIfEmpty(this);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
            bottomNavigationView = findViewById(R.id.bottom_navigation);
            cartBadge = findViewById(R.id.tv_cart_badge);
            setNavigationClickListeners();
            observeCartCount();

            // Hide bottom navigation on auth screens
            navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
                int id = destination.getId();
                applyCurrentBackground(navHostFragment, prefManager);
                if (id == R.id.nav_login || id == R.id.nav_register) {
                    bottomNavigationView.setVisibility(View.GONE);
                } else {
                    bottomNavigationView.setVisibility(View.VISIBLE);
                    updateSelectedNavigation(id);
                }
            });

            // Redirect to login if not logged in
            if (!prefManager.isLoggedIn()) {
                navController.navigate(R.id.nav_login);
            }
        }
    }

    private void applyCurrentBackground(NavHostFragment navHostFragment, SharedPrefManager prefManager) {
        View navHostView = navHostFragment.getView();
        if (navHostView == null) {
            return;
        }
        navHostView.post(() -> {
            Fragment currentFragment = navHostFragment.getChildFragmentManager().getPrimaryNavigationFragment();
            if (currentFragment != null && currentFragment.getView() != null) {
                BackgroundStyle.apply(currentFragment.getView(), prefManager);
            }
        });
    }

    private void setNavigationClickListeners() {
        bindNavigationItem(R.id.nav_item_home, R.id.nav_home);
        bindNavigationItem(R.id.nav_item_search, R.id.nav_search);
        bindNavigationItem(R.id.nav_item_restaurants, R.id.nav_restaurant_list);
        bindNavigationItem(R.id.nav_item_cart, R.id.nav_cart);
        bindNavigationItem(R.id.nav_item_orders, R.id.nav_order_history);
        bindNavigationItem(R.id.nav_item_favorites, R.id.nav_favorites);
        bindNavigationItem(R.id.nav_item_profile, R.id.nav_settings);
    }

    private void bindNavigationItem(int viewId, int destinationId) {
        findViewById(viewId).setOnClickListener(v -> {
            if (navController.getCurrentDestination() == null
                    || navController.getCurrentDestination().getId() != destinationId) {
                navController.navigate(destinationId);
            }
        });
    }

    private void observeCartCount() {
        AppDatabase.getDatabase(this).cartDao().getCartItemsLiveData().observe(this, cartItems -> {
            int count = 0;
            if (cartItems != null) {
                for (com.example.foodforlots.data.local.CartItem item : cartItems) {
                    count += item.quantity;
                }
            }
            cartBadge.setVisibility(count == 0 ? View.GONE : View.VISIBLE);
            cartBadge.setText(count > 99 ? "99+" : String.valueOf(count));
        });
    }

    private void updateSelectedNavigation(int destinationId) {
        updateNavigationItem(R.id.nav_icon_container_home, R.id.nav_icon_home, R.id.nav_label_home, R.id.nav_home,
                R.drawable.ic_nav_home_outline, R.drawable.ic_nav_home_outline, destinationId);
        updateNavigationItem(R.id.nav_icon_container_search, R.id.nav_icon_search, R.id.nav_label_search, R.id.nav_search,
                R.drawable.ic_nav_search_outline, R.drawable.ic_nav_search_outline, destinationId);
        updateNavigationItem(R.id.nav_icon_container_restaurants, R.id.nav_icon_restaurants, R.id.nav_label_restaurants, R.id.nav_restaurant_list,
                R.drawable.ic_nav_restaurant_outline, R.drawable.ic_nav_restaurant_outline, destinationId);
        updateNavigationItem(R.id.nav_icon_container_cart, R.id.nav_icon_cart, R.id.nav_label_cart, R.id.nav_cart,
                R.drawable.ic_nav_cart_outline, R.drawable.ic_nav_cart_outline, destinationId);
        updateNavigationItem(R.id.nav_icon_container_orders, R.id.nav_icon_orders, R.id.nav_label_orders, R.id.nav_order_history,
                R.drawable.ic_nav_orders_outline, R.drawable.ic_nav_orders_outline, destinationId);
        updateNavigationItem(R.id.nav_icon_container_favorites, R.id.nav_icon_favorites, R.id.nav_label_favorites, R.id.nav_favorites,
                R.drawable.ic_nav_favorite_outline, R.drawable.ic_nav_favorite_outline, destinationId);
        updateNavigationItem(R.id.nav_icon_container_profile, R.id.nav_icon_profile, R.id.nav_label_profile, R.id.nav_settings,
                R.drawable.ic_nav_profile_outline, R.drawable.ic_nav_profile_outline, destinationId);
    }

    private void updateNavigationItem(int iconContainerId, int iconId, int labelId, int itemDestination,
                                      int outlineIcon, int filledIcon, int currentDestination) {
        boolean selected = itemDestination == currentDestination;
        ImageView icon = findViewById(iconId);
        icon.setImageResource(selected ? filledIcon : outlineIcon);
        FrameLayout iconContainer = findViewById(iconContainerId);
        iconContainer.setBackgroundResource(selected ? R.drawable.bg_selected_nav_icon : 0);
        int color = getColor(selected ? R.color.white : R.color.text_secondary);
        icon.setImageTintList(ColorStateList.valueOf(color));
        TextView label = findViewById(labelId);
        label.setTextColor(getColor(selected ? R.color.primary_purple : R.color.text_secondary));
    }
}
