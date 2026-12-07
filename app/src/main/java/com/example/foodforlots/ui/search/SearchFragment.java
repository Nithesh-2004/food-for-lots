package com.example.foodforlots.ui.search;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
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

public class SearchFragment extends Fragment {

    private EditText etSearchQuery;
    private ImageView ivClearSearch;
    private TextView tvEmptyState;
    private RecyclerView rvSearchResults;
    private ProductAdapter productAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etSearchQuery = view.findViewById(R.id.et_search_query);
        ivClearSearch = view.findViewById(R.id.iv_clear_search);
        tvEmptyState = view.findViewById(R.id.tv_empty_state);
        rvSearchResults = view.findViewById(R.id.rv_search_results);

        rvSearchResults.setLayoutManager(new LinearLayoutManager(requireContext()));
        productAdapter = new ProductAdapter(new ProductAdapter.OnProductActionListener() {
            @Override
            public void onAddToCart(Product product) {
                CartManager.addProduct(SearchFragment.this, product);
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
        rvSearchResults.setAdapter(productAdapter);

        ivClearSearch.setOnClickListener(v -> etSearchQuery.setText(""));

        etSearchQuery.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (!query.isEmpty()) {
                    ivClearSearch.setVisibility(View.VISIBLE);
                    performSearch(query);
                } else {
                    ivClearSearch.setVisibility(View.GONE);
                    performSearch("");
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Initial search to display products
        performSearch("");
    }

    private void performSearch(String query) {
        AppDatabase db = AppDatabase.getDatabase(requireContext());
        db.productDao().searchProducts(query).observe(getViewLifecycleOwner(), products -> {
            if (products == null || products.isEmpty()) {
                tvEmptyState.setVisibility(View.VISIBLE);
                rvSearchResults.setVisibility(View.GONE);
            } else {
                tvEmptyState.setVisibility(View.GONE);
                rvSearchResults.setVisibility(View.VISIBLE);
                productAdapter.setProducts(products);
            }
        });
    }
}
