package com.example.foodforlots.ui.restaurant;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foodforlots.R;
import com.example.foodforlots.data.local.AppDatabase;
import com.example.foodforlots.ui.adapters.RestaurantAdapter;

public class RestaurantListFragment extends Fragment {

    private RecyclerView rvRestaurants;
    private RestaurantAdapter restaurantAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_restaurant_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvRestaurants = view.findViewById(R.id.rv_restaurants);
        rvRestaurants.setLayoutManager(new LinearLayoutManager(requireContext()));

        restaurantAdapter = new RestaurantAdapter(restaurant -> {
            Bundle bundle = new Bundle();
            bundle.putInt("restaurantId", restaurant.id);
            bundle.putString("restaurantName", restaurant.name);
            bundle.putString("cuisine", restaurant.cuisine);
            bundle.putDouble("rating", restaurant.rating);
            bundle.putString("deliveryTime", restaurant.deliveryTime);
            bundle.putString("offer", restaurant.offer);
            bundle.putString("imageUrl", restaurant.imageUrl);
            Navigation.findNavController(view).navigate(R.id.nav_restaurant_menu, bundle);
        });
        rvRestaurants.setAdapter(restaurantAdapter);

        AppDatabase.getDatabase(requireContext()).restaurantDao().getAllRestaurants().observe(getViewLifecycleOwner(), restaurants -> {
            if (restaurants != null) {
                restaurantAdapter.setRestaurants(restaurants);
            }
        });
    }
}
