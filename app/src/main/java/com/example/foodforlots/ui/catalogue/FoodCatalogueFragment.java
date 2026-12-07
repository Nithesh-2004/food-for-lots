package com.example.foodforlots.ui.catalogue;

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

public class FoodCatalogueFragment extends Fragment {

    private TextView tvTitle;
    private RecyclerView rvProducts;
    private ProductAdapter productAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_food_catalogue, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvTitle = view.findViewById(R.id.tv_title);
        rvProducts = view.findViewById(R.id.rv_products);

        String category = getArguments() != null ? getArguments().getString("category") : null;
        if (category != null) {
            tvTitle.setText(category + " Specialities");
        } else {
            tvTitle.setText("All Food Products");
        }

        rvProducts.setLayoutManager(new LinearLayoutManager(requireContext()));
        productAdapter = new ProductAdapter(new ProductAdapter.OnProductActionListener() {
            @Override
            public void onAddToCart(Product product) {
                CartManager.addProduct(FoodCatalogueFragment.this, product);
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
        rvProducts.setAdapter(productAdapter);

        AppDatabase db = AppDatabase.getDatabase(requireContext());
        if (category != null) {
            db.productDao().getProductsByCategory(category).observe(getViewLifecycleOwner(), products -> {
                if (products != null) productAdapter.setProducts(products);
            });
        } else {
            db.productDao().getAllProducts().observe(getViewLifecycleOwner(), products -> {
                if (products != null) productAdapter.setProducts(products);
            });
        }
    }
}
