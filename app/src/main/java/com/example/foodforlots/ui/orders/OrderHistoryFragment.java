package com.example.foodforlots.ui.orders;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.appcompat.app.AlertDialog;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foodforlots.R;
import com.example.foodforlots.data.local.AppDatabase;
import com.example.foodforlots.ui.adapters.OrderAdapter;
import com.google.android.material.tabs.TabLayout;

public class OrderHistoryFragment extends Fragment {

    private TabLayout tabLayoutOrders;
    private TextView tvEmptyOrders;
    private RecyclerView rvOrderHistory;
    private OrderAdapter orderAdapter;
    private final Handler deliveryRefreshHandler = new Handler(Looper.getMainLooper());
    private final Runnable deliveryRefreshRunnable = new Runnable() {
        @Override
        public void run() {
            refreshDeliveryStatuses();
            deliveryRefreshHandler.postDelayed(this, 30_000L);
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_order_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tabLayoutOrders = view.findViewById(R.id.tab_layout_orders);
        tvEmptyOrders = view.findViewById(R.id.tv_empty_orders);
        rvOrderHistory = view.findViewById(R.id.rv_order_history);

        rvOrderHistory.setLayoutManager(new LinearLayoutManager(requireContext()));
        orderAdapter = new OrderAdapter(order -> onOrderSelected(view, order));
        rvOrderHistory.setAdapter(orderAdapter);

        tabLayoutOrders.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                filterOrders(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        filterOrders(0);
        refreshDeliveryStatuses();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshDeliveryStatuses();
        deliveryRefreshHandler.removeCallbacks(deliveryRefreshRunnable);
        deliveryRefreshHandler.postDelayed(deliveryRefreshRunnable, 30_000L);
    }

    @Override
    public void onPause() {
        deliveryRefreshHandler.removeCallbacks(deliveryRefreshRunnable);
        super.onPause();
    }

    private void onOrderSelected(View view, com.example.foodforlots.data.local.Order order) {
        if ("Preparing".equals(order.status)) {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Cancel this order?")
                    .setMessage("This order is being prepared. Cancelling it cannot be undone.")
                    .setNegativeButton("Keep order", null)
                    .setPositiveButton("Cancel order", (dialog, which) ->
                            AppDatabase.databaseWriteExecutor.execute(() ->
                                    AppDatabase.getDatabase(requireContext()).orderDao()
                                            .cancelPreparingOrder(order.id)))
                    .show();
        } else {
            Bundle bundle = new Bundle();
            bundle.putInt("orderId", order.id);
            bundle.putString("orderStatus", order.status);
            bundle.putDouble("totalAmount", order.totalAmount);
            Navigation.findNavController(view).navigate(R.id.nav_order_detail, bundle);
        }
    }

    private void refreshDeliveryStatuses() {
        if (!isAdded()) return;
        AppDatabase.databaseWriteExecutor.execute(() ->
                AppDatabase.getDatabase(requireContext()).orderDao()
                        .markDueOrdersDelivered(System.currentTimeMillis()));
        // Refreshes visible ETA labels even when no order has changed status yet.
        if (orderAdapter != null) {
            orderAdapter.notifyDataSetChanged();
        }
    }

    private void filterOrders(int tabPosition) {
        AppDatabase db = AppDatabase.getDatabase(requireContext());
        if (tabPosition == 0) {
            db.orderDao().getAllOrders().observe(getViewLifecycleOwner(), orders -> updateList(orders));
        } else {
            String status = "Preparing";
            if (tabPosition == 2) status = "Delivered";
            if (tabPosition == 3) status = "Cancelled";

            db.orderDao().getOrdersByStatus(status).observe(getViewLifecycleOwner(), orders -> updateList(orders));
        }
    }

    private void updateList(java.util.List<com.example.foodforlots.data.local.Order> orders) {
        if (orders == null || orders.isEmpty()) {
            tvEmptyOrders.setVisibility(View.VISIBLE);
            rvOrderHistory.setVisibility(View.GONE);
        } else {
            tvEmptyOrders.setVisibility(View.GONE);
            rvOrderHistory.setVisibility(View.VISIBLE);
            orderAdapter.setOrders(orders);
        }
    }
}
