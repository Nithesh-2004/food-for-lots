package com.example.foodforlots.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foodforlots.R;
import com.example.foodforlots.data.local.Order;

import java.util.ArrayList;
import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    private List<Order> orders = new ArrayList<>();
    private final OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    public OrderAdapter(OnOrderClickListener listener) {
        this.listener = listener;
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orders.get(position);
        holder.tvOrderId.setText("Order #" + order.id);
        holder.tvOrderStatus.setText(order.status);
        holder.tvOrderDate.setText(order.date);
        holder.tvAddressSummary.setText(order.addressSummary);
        holder.tvOrderTotal.setText("₹" + order.totalAmount);

        if ("Preparing".equals(order.status) && order.deliveryAt > 0) {
            long remainingMillis = Math.max(0L, order.deliveryAt - System.currentTimeMillis());
            long remainingMinutes = Math.max(1L, (remainingMillis + 59_999L) / 60_000L);
            holder.tvDeliveryEta.setText("Will be delivered in " + remainingMinutes + " min");
            holder.tvDeliveryEta.setVisibility(View.VISIBLE);
        } else {
            holder.tvDeliveryEta.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> listener.onOrderClick(order));
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvOrderStatus, tvOrderDate, tvDeliveryEta, tvAddressSummary, tvOrderTotal;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tv_order_id);
            tvOrderStatus = itemView.findViewById(R.id.tv_order_status);
            tvOrderDate = itemView.findViewById(R.id.tv_order_date);
            tvDeliveryEta = itemView.findViewById(R.id.tv_delivery_eta);
            tvAddressSummary = itemView.findViewById(R.id.tv_address_summary);
            tvOrderTotal = itemView.findViewById(R.id.tv_order_total);
        }
    }
}
