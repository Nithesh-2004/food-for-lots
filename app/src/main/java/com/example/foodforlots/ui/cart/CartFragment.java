package com.example.foodforlots.ui.cart;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foodforlots.R;
import com.example.foodforlots.data.local.AppDatabase;
import com.example.foodforlots.data.local.CartItem;
import com.example.foodforlots.data.local.CartItemWithProduct;
import com.example.foodforlots.data.local.Product;
import com.example.foodforlots.ui.adapters.CartAdapter;

import java.util.ArrayList;
import java.util.List;

public class CartFragment extends Fragment {

    private TextView tvSubtotal, tvDeliveryFee, tvPackagingFee, tvTotalAmount, tvEmptyCart, btnClearCart,
            tvApplyCoupon, tvCouponDiscount;
    private CardView cvCheckoutSummary;
    private LinearLayout llCouponDiscount;
    private RecyclerView rvCartItems;
    private Button btnProceedCheckout;

    private CartAdapter cartAdapter;
    private double currentTotal = 0.0;
    private double couponDiscount = 0.0;
    private String couponRestaurant = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_cart, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvSubtotal = view.findViewById(R.id.tv_subtotal);
        tvDeliveryFee = view.findViewById(R.id.tv_delivery_fee);
        tvPackagingFee = view.findViewById(R.id.tv_packaging_fee);
        tvTotalAmount = view.findViewById(R.id.tv_total_amount);
        tvEmptyCart = view.findViewById(R.id.tv_empty_cart);
        btnClearCart = view.findViewById(R.id.btn_clear_cart);
        cvCheckoutSummary = view.findViewById(R.id.cv_checkout_summary);
        rvCartItems = view.findViewById(R.id.rv_cart_items);
        btnProceedCheckout = view.findViewById(R.id.btn_proceed_checkout);
        tvApplyCoupon = view.findViewById(R.id.tv_apply_coupon);
        tvCouponDiscount = view.findViewById(R.id.tv_coupon_discount);
        llCouponDiscount = view.findViewById(R.id.ll_coupon_discount);

        rvCartItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        cartAdapter = new CartAdapter(new CartAdapter.OnCartActionListener() {
            @Override
            public void onQuantityChange(CartItemWithProduct item, int newQuantity) {
                AppDatabase db = AppDatabase.getDatabase(requireContext());
                AppDatabase.databaseWriteExecutor.execute(() -> {
                    item.cartItem.quantity = newQuantity;
                    db.cartDao().update(item.cartItem);
                });
            }

            @Override
            public void onRemoveItem(CartItemWithProduct item) {
                AppDatabase db = AppDatabase.getDatabase(requireContext());
                AppDatabase.databaseWriteExecutor.execute(() -> 
                    db.cartDao().deleteByProductId(item.product.id)
                );
            }
        });
        rvCartItems.setAdapter(cartAdapter);

        btnClearCart.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Clear Cart")
                    .setMessage("Are you sure you want to clear all items in your cart?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        AppDatabase db = AppDatabase.getDatabase(requireContext());
                        AppDatabase.databaseWriteExecutor.execute(() -> db.cartDao().clearCart());
                    })
                    .setNegativeButton("No", null)
                    .show();
        });

        btnProceedCheckout.setOnClickListener(v -> {
            if (currentTotal > 0) {
                Bundle bundle = new Bundle();
                bundle.putDouble("totalAmount", currentTotal);
                Navigation.findNavController(view).navigate(R.id.nav_checkout, bundle);
            } else {
                Toast.makeText(requireContext(), "Your cart is empty", Toast.LENGTH_SHORT).show();
            }
        });

        tvApplyCoupon.setOnClickListener(v -> toggleCoupon());

        loadCartData();
    }

    private void loadCartData() {
        AppDatabase db = AppDatabase.getDatabase(requireContext());
        db.cartDao().getCartItemsLiveData().observe(getViewLifecycleOwner(), cartItems -> {
            if (cartItems == null || cartItems.isEmpty()) {
                tvEmptyCart.setVisibility(View.VISIBLE);
                rvCartItems.setVisibility(View.GONE);
                cvCheckoutSummary.setVisibility(View.GONE);
                btnClearCart.setVisibility(View.GONE);
            } else {
                tvEmptyCart.setVisibility(View.GONE);
                rvCartItems.setVisibility(View.VISIBLE);
                cvCheckoutSummary.setVisibility(View.VISIBLE);
                btnClearCart.setVisibility(View.VISIBLE);

                AppDatabase.databaseWriteExecutor.execute(() -> {
                    List<CartItemWithProduct> list = new ArrayList<>();
                    double subtotal = 0.0;
                    for (CartItem ci : cartItems) {
                        Product p = db.productDao().getProductById(ci.productId);
                        if (p != null) {
                            list.add(new CartItemWithProduct(ci, p));
                            subtotal += p.price * ci.quantity;
                        }
                    }

                    double finalSubtotal = subtotal;
                    double deliveryFee = 40.0;
                    double packagingFee = 15.0;
                    String restaurantName = list.isEmpty() ? "" : list.get(0).product.restaurantName;
                    if (!restaurantName.equals(couponRestaurant)) {
                        couponDiscount = 0.0;
                        couponRestaurant = restaurantName;
                    }
                    double discount = couponDiscount > 0 ? calculateCouponDiscount(restaurantName, list, finalSubtotal, deliveryFee) : 0.0;
                    couponDiscount = discount;
                    currentTotal = finalSubtotal + deliveryFee + packagingFee - discount;

                    requireActivity().runOnUiThread(() -> {
                        cartAdapter.setItems(list);
                        tvSubtotal.setText("₹" + finalSubtotal);
                        tvDeliveryFee.setText("₹" + deliveryFee);
                        tvPackagingFee.setText("₹" + packagingFee);
                        tvApplyCoupon.setText(couponDiscount > 0
                                ? "Coupon applied: " + couponCode(restaurantName) + "  •  Remove"
                                : "Apply " + couponCode(restaurantName) + "  •  " + couponDescription(restaurantName));
                        llCouponDiscount.setVisibility(couponDiscount > 0 ? View.VISIBLE : View.GONE);
                        tvCouponDiscount.setText("-₹" + String.format(java.util.Locale.getDefault(), "%.0f", couponDiscount));
                        tvTotalAmount.setText("₹" + currentTotal);
                    });
                });
            }
        });
    }

    private void toggleCoupon() {
        if (couponRestaurant.isEmpty()) return;
        couponDiscount = couponDiscount > 0 ? 0.0 : 1.0; // Non-zero means selected; the exact discount is recalculated from cart data.
        loadCartData();
    }

    private String couponCode(String restaurant) {
        if ("Spice Symphony".equals(restaurant)) return "SPICE20";
        if ("Pizza Paradise".equals(restaurant)) return "PIZZA15";
        if ("Burger Bistro".equals(restaurant)) return "BURGERFREE";
        if ("Tokyo Treats".equals(restaurant)) return "TOKYO10";
        if ("Sweet Tooth".equals(restaurant)) return "SWEETBOGO";
        return "OFFER";
    }

    private String couponDescription(String restaurant) {
        if ("Burger Bistro".equals(restaurant)) return "Free delivery";
        if ("Sweet Tooth".equals(restaurant)) return "Buy 1 get 1";
        if ("Spice Symphony".equals(restaurant)) return "20% off";
        if ("Pizza Paradise".equals(restaurant)) return "15% off";
        return "10% off";
    }

    private double calculateCouponDiscount(String restaurant, List<CartItemWithProduct> items,
                                           double subtotal, double deliveryFee) {
        if ("Spice Symphony".equals(restaurant)) return subtotal * 0.20;
        if ("Pizza Paradise".equals(restaurant)) return subtotal * 0.15;
        if ("Burger Bistro".equals(restaurant)) return deliveryFee;
        if ("Tokyo Treats".equals(restaurant)) return subtotal * 0.10;
        if ("Sweet Tooth".equals(restaurant)) {
            int quantity = 0;
            double lowestPrice = Double.MAX_VALUE;
            for (CartItemWithProduct item : items) {
                quantity += item.cartItem.quantity;
                lowestPrice = Math.min(lowestPrice, item.product.price);
            }
            return quantity >= 2 ? lowestPrice : 0.0;
        }
        return 0.0;
    }
}
