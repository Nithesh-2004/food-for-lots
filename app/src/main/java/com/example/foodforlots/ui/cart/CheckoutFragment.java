package com.example.foodforlots.ui.cart;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.foodforlots.R;
import com.example.foodforlots.data.local.Address;
import com.example.foodforlots.data.local.AppDatabase;
import com.example.foodforlots.data.local.CartItem;
import com.example.foodforlots.data.local.Order;
import com.example.foodforlots.data.local.OrderItem;
import com.example.foodforlots.data.local.Product;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public class CheckoutFragment extends Fragment {

    private TextView tvAddressLabel, tvAddressDetails;
    private Button btnChangeAddress, btnPlaceOrder;

    private Address selectedAddress;
    private double totalAmount = 0.0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_checkout, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvAddressLabel = view.findViewById(R.id.tv_address_label);
        tvAddressDetails = view.findViewById(R.id.tv_address_details);
        btnChangeAddress = view.findViewById(R.id.btn_change_address);
        btnPlaceOrder = view.findViewById(R.id.btn_place_order);

        totalAmount = getArguments() != null ? getArguments().getDouble("totalAmount", 0.0) : 0.0;

        btnChangeAddress.setOnClickListener(v -> Navigation.findNavController(view).navigate(R.id.nav_address_list));

        btnPlaceOrder.setOnClickListener(v -> placeOrder());

        loadAddress();
    }

    private void loadAddress() {
        AppDatabase db = AppDatabase.getDatabase(requireContext());
        db.addressDao().getAllAddresses().observe(getViewLifecycleOwner(), addresses -> {
            if (addresses != null && !addresses.isEmpty()) {
                selectedAddress = addresses.get(0);
                for (Address a : addresses) {
                    if (a.isDefault) {
                        selectedAddress = a;
                        break;
                    }
                }
                tvAddressLabel.setText(selectedAddress.label + " Address (" + selectedAddress.recipientName + ")");
                tvAddressDetails.setText(selectedAddress.houseBuilding + ", " + selectedAddress.streetArea + ", " + selectedAddress.city + " - " + selectedAddress.postalCode);
            } else {
                tvAddressLabel.setText("No Saved Address");
                tvAddressDetails.setText("Please add an address to proceed.");
            }
        });
    }

    private void placeOrder() {
        if (selectedAddress == null) {
            Toast.makeText(requireContext(), "Please add/select a delivery address first!", Toast.LENGTH_SHORT).show();
            return;
        }

        AppDatabase db = AppDatabase.getDatabase(requireContext());
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<CartItem> cartItems = db.cartDao().getCartItemsDirect();
            if (cartItems == null || cartItems.isEmpty()) {
                requireActivity().runOnUiThread(() -> 
                    Toast.makeText(requireContext(), "Cart is empty!", Toast.LENGTH_SHORT).show()
                );
                return;
            }

            String dateStr = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date());
            String addressSummary = selectedAddress.houseBuilding + ", " + selectedAddress.streetArea + ", " + selectedAddress.city;

            // A realistic delivery window is randomly chosen once and then persisted with the order.
            int deliveryMinutes = ThreadLocalRandom.current().nextInt(10, 21);
            long deliveryAt = System.currentTimeMillis() + deliveryMinutes * 60_000L;
            Order order = new Order(dateStr, totalAmount, "Preparing", addressSummary, deliveryAt);
            long orderId = db.orderDao().insertOrder(order);

            List<OrderItem> orderItems = new ArrayList<>();
            for (CartItem ci : cartItems) {
                Product p = db.productDao().getProductById(ci.productId);
                if (p != null) {
                    orderItems.add(new OrderItem((int) orderId, p.name, ci.quantity, p.price));
                }
            }
            db.orderDao().insertOrderItems(orderItems);

            // Clear Cart
            db.cartDao().clearCart();

            requireActivity().runOnUiThread(() -> {
                Toast.makeText(requireContext(), "🎉 Order Placed Successfully!", Toast.LENGTH_LONG).show();
                Navigation.findNavController(requireView()).navigate(R.id.nav_order_history);
            });
        });
    }
}
