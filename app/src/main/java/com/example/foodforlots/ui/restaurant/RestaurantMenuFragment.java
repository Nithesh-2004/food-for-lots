package com.example.foodforlots.ui.restaurant;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.foodforlots.R;
import com.example.foodforlots.data.local.AppDatabase;
import com.example.foodforlots.data.local.CartItem;
import com.example.foodforlots.data.local.Product;
import com.example.foodforlots.data.local.Restaurant;
import com.example.foodforlots.ui.adapters.ProductAdapter;
import com.example.foodforlots.util.CartManager;
import androidx.navigation.Navigation;

public class RestaurantMenuFragment extends Fragment {

    private TextView tvRestaurantName, tvRestaurantCuisine, tvRestaurantRating, tvRestaurantDelivery, tvRestaurantOffer;
    private ImageView restaurantHero;
    private RecyclerView rvMenuProducts;
    private ProductAdapter productAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_restaurant_menu, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvRestaurantName = view.findViewById(R.id.tv_restaurant_name);
        tvRestaurantCuisine = view.findViewById(R.id.tv_restaurant_cuisine);
        tvRestaurantRating = view.findViewById(R.id.tv_restaurant_rating);
        tvRestaurantDelivery = view.findViewById(R.id.tv_restaurant_delivery);
        tvRestaurantOffer = view.findViewById(R.id.tv_restaurant_offer);
        restaurantHero = view.findViewById(R.id.iv_restaurant_hero);
        rvMenuProducts = view.findViewById(R.id.rv_menu_products);

        int restaurantId = getArguments() != null ? getArguments().getInt("restaurantId", 1) : 1;
        String restaurantName = getArguments() != null ? getArguments().getString("restaurantName", "Restaurant Menu") : "Restaurant Menu";
        String cuisine = getArguments() != null ? getArguments().getString("cuisine", "Delicious Food") : "Delicious Food";
        double rating = getArguments() != null ? getArguments().getDouble("rating", 0) : 0;
        String deliveryTime = getArguments() != null ? getArguments().getString("deliveryTime", "") : "";
        String offer = getArguments() != null ? getArguments().getString("offer", "") : "";
        String imageUrl = getArguments() != null ? getArguments().getString("imageUrl", "") : "";

        tvRestaurantName.setText(restaurantName);
        tvRestaurantCuisine.setText(cuisine);
        tvRestaurantRating.setText("★ " + rating);
        tvRestaurantDelivery.setText(deliveryTime);
        tvRestaurantOffer.setText(offer);
        Glide.with(this).load(imageUrl).placeholder(R.drawable.foodforlots_logo).centerCrop().into(restaurantHero);
        view.findViewById(R.id.iv_back).setOnClickListener(v -> Navigation.findNavController(view).navigateUp());

        AppDatabase.getDatabase(requireContext()).restaurantDao().getRestaurantById(restaurantId)
                .observe(getViewLifecycleOwner(), this::bindRestaurantDetails);

        rvMenuProducts.setLayoutManager(new LinearLayoutManager(requireContext()));
        productAdapter = new ProductAdapter(new ProductAdapter.OnProductActionListener() {
            @Override
            public void onAddToCart(Product product) {
                CartManager.addProduct(RestaurantMenuFragment.this, product);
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
                // Already viewing this restaurant's menu.
            }
        });
        rvMenuProducts.setAdapter(productAdapter);

        AppDatabase.getDatabase(requireContext()).productDao().getProductsByRestaurant(restaurantId).observe(getViewLifecycleOwner(), products -> {
            if (products != null) {
                productAdapter.setProducts(products);
            }
        });
    }

    private void bindRestaurantDetails(Restaurant restaurant) {
        if (restaurant == null) return;
        tvRestaurantName.setText(restaurant.name);
        tvRestaurantCuisine.setText(restaurant.cuisine);
        tvRestaurantRating.setText("★ " + restaurant.rating);
        tvRestaurantDelivery.setText(restaurant.deliveryTime);
        tvRestaurantOffer.setText(restaurant.offer);
        Glide.with(this).load(restaurant.imageUrl)
                .placeholder(R.drawable.foodforlots_logo)
                .centerCrop()
                .into(restaurantHero);
    }
}
