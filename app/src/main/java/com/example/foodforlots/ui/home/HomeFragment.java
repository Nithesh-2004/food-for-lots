package com.example.foodforlots.ui.home;

import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foodforlots.R;
import com.bumptech.glide.Glide;
import com.example.foodforlots.data.local.AppDatabase;
import com.example.foodforlots.data.local.Product;
import com.example.foodforlots.ui.adapters.CategoryAdapter;
import com.example.foodforlots.ui.adapters.ProductAdapter;
import com.example.foodforlots.util.SharedPrefManager;
import com.example.foodforlots.util.CartManager;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.Arrays;
import java.util.List;

public class HomeFragment extends Fragment {

    private TextView tvGreeting, tvViewCatalogue, tvViewRestaurants, btnBannerOrder;
    private ShapeableImageView ivProfile;
    private LinearLayout llSearchBar;
    private RecyclerView rvCategories, rvFeaturedProducts;

    private ProductAdapter productAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvGreeting = view.findViewById(R.id.tv_greeting);
        ivProfile = view.findViewById(R.id.iv_profile);
        llSearchBar = view.findViewById(R.id.ll_search_bar);
        tvViewCatalogue = view.findViewById(R.id.tv_view_all_catalogue);
        tvViewRestaurants = view.findViewById(R.id.tv_view_all_restaurants);
        btnBannerOrder = view.findViewById(R.id.btn_banner_order);
        rvCategories = view.findViewById(R.id.rv_categories);
        rvFeaturedProducts = view.findViewById(R.id.rv_featured_products);

        SharedPrefManager pref = new SharedPrefManager(requireContext());
        tvGreeting.setText("Hello, " + pref.getUserName() + "!");
        loadProfilePhoto(pref);

        ivProfile.setOnClickListener(v -> Navigation.findNavController(view).navigate(R.id.nav_settings));
        llSearchBar.setOnClickListener(v -> Navigation.findNavController(view).navigate(R.id.nav_search));
        tvViewCatalogue.setOnClickListener(v -> Navigation.findNavController(view).navigate(R.id.nav_food_catalogue));
        tvViewRestaurants.setOnClickListener(v -> Navigation.findNavController(view).navigate(R.id.nav_restaurant_list));
        btnBannerOrder.setOnClickListener(v -> Navigation.findNavController(view).navigate(R.id.nav_restaurant_list));

        // Categories
        List<String> categories = Arrays.asList("Pizza", "Burger", "Biryani", "Sushi", "Desserts");
        CategoryAdapter categoryAdapter = new CategoryAdapter(categories, category -> {
            Bundle bundle = new Bundle();
            bundle.putString("category", category);
            Navigation.findNavController(view).navigate(R.id.nav_food_catalogue, bundle);
        });
        rvCategories.setAdapter(categoryAdapter);

        // Featured Products — keep Home focused on the three most popular dishes.
        rvFeaturedProducts.setLayoutManager(new LinearLayoutManager(requireContext()));
        productAdapter = new ProductAdapter(new ProductAdapter.OnProductActionListener() {
            @Override
            public void onAddToCart(Product product) {
                CartManager.addProduct(HomeFragment.this, product);
            }

            @Override
            public void onToggleFavorite(Product product) {
                AppDatabase db = AppDatabase.getDatabase(requireContext());
                AppDatabase.databaseWriteExecutor.execute(() -> {
                    product.isFavorite = !product.isFavorite;
                    db.productDao().updateProduct(product);
                });
            }

            @Override
            public void onOpenRestaurant(Product product) {
                openRestaurant(view, product);
            }
        });
        rvFeaturedProducts.setAdapter(productAdapter);

        AppDatabase.getDatabase(requireContext()).productDao().getPopularProducts().observe(getViewLifecycleOwner(), products -> {
            if (products != null) {
                productAdapter.setProducts(products);
            }
        });
    }

    private void loadProfilePhoto(SharedPrefManager pref) {
        String imageUri = pref.getProfileImageUri();
        if (imageUri.isEmpty()) {
            ivProfile.setPadding(12, 12, 12, 12);
            ivProfile.setImageResource(R.drawable.ic_profile);
            ivProfile.setImageTintList(ColorStateList.valueOf(requireContext().getColor(R.color.primary_purple)));
        } else {
            ivProfile.setPadding(0, 0, 0, 0);
            ivProfile.setImageTintList(null);
            Glide.with(this).load(Uri.parse(imageUri)).centerCrop().into(ivProfile);
        }
    }

    private void openRestaurant(View view, Product product) {
        Bundle bundle = new Bundle();
        bundle.putInt("restaurantId", product.restaurantId);
        bundle.putString("restaurantName", product.restaurantName);
        Navigation.findNavController(view).navigate(R.id.nav_restaurant_menu, bundle);
    }
}
