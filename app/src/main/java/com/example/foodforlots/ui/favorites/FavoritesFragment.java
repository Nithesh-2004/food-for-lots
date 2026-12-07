package com.example.foodforlots.ui.favorites;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foodforlots.R;
import com.example.foodforlots.data.local.AppDatabase;
import com.example.foodforlots.data.local.CartItem;
import com.example.foodforlots.data.local.Product;
import com.example.foodforlots.ui.adapters.ProductAdapter;
import com.example.foodforlots.util.CartManager;

public class FavoritesFragment extends Fragment {

    private TextView tvEmptyFavorites;
    private RecyclerView rvFavorites;
    private ProductAdapter productAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favorites, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvEmptyFavorites = view.findViewById(R.id.tv_empty_favorites);
        rvFavorites = view.findViewById(R.id.rv_favorites);

        rvFavorites.setLayoutManager(new LinearLayoutManager(requireContext()));
        productAdapter = new ProductAdapter(new ProductAdapter.OnProductActionListener() {
            @Override
            public void onAddToCart(Product product) {
                CartManager.addProduct(FavoritesFragment.this, product);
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
                Bundle bundle = new Bundle();
                bundle.putInt("restaurantId", product.restaurantId);
                bundle.putString("restaurantName", product.restaurantName);
                Navigation.findNavController(view).navigate(R.id.nav_restaurant_menu, bundle);
            }
        });
        rvFavorites.setAdapter(productAdapter);

        AppDatabase.getDatabase(requireContext()).productDao().getFavoriteProducts().observe(getViewLifecycleOwner(), products -> {
            if (products == null || products.isEmpty()) {
                tvEmptyFavorites.setVisibility(View.VISIBLE);
                rvFavorites.setVisibility(View.GONE);
            } else {
                tvEmptyFavorites.setVisibility(View.GONE);
                rvFavorites.setVisibility(View.VISIBLE);
                productAdapter.setProducts(products);
            }
        });
    }
}
