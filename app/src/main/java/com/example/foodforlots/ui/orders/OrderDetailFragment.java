package com.example.foodforlots.ui.orders;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foodforlots.R;
import com.example.foodforlots.data.local.AppDatabase;
import com.example.foodforlots.ui.adapters.OrderItemAdapter;

public class OrderDetailFragment extends Fragment {

    private TextView tvOrderId, tvOrderStatus, tvOrderTotal;
    private RecyclerView rvOrderItems;
    private OrderItemAdapter orderItemAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_order_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvOrderId = view.findViewById(R.id.tv_order_id);
        tvOrderStatus = view.findViewById(R.id.tv_order_status);
        tvOrderTotal = view.findViewById(R.id.tv_order_total);
        rvOrderItems = view.findViewById(R.id.rv_order_items);

        int orderId = getArguments() != null ? getArguments().getInt("orderId", 0) : 0;
        String status = getArguments() != null ? getArguments().getString("orderStatus", "Preparing") : "Preparing";
        double totalAmount = getArguments() != null ? getArguments().getDouble("totalAmount", 0.0) : 0.0;

        tvOrderId.setText("Order #" + orderId);
        tvOrderStatus.setText("Status: " + status);
        tvOrderTotal.setText("Total Amount: ₹" + totalAmount);

        rvOrderItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        orderItemAdapter = new OrderItemAdapter();
        rvOrderItems.setAdapter(orderItemAdapter);

        AppDatabase.getDatabase(requireContext()).orderDao().getOrderItems(orderId).observe(getViewLifecycleOwner(), items -> {
            if (items != null) {
                orderItemAdapter.setItems(items);
            }
        });
    }
}
