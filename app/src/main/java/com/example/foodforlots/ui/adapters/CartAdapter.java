package com.example.foodforlots.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.foodforlots.R;
import com.example.foodforlots.data.local.CartItemWithProduct;

import java.util.ArrayList;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    private List<CartItemWithProduct> items = new ArrayList<>();
    private final OnCartActionListener listener;

    public interface OnCartActionListener {
        void onQuantityChange(CartItemWithProduct item, int newQuantity);
        void onRemoveItem(CartItemWithProduct item);
    }

    public CartAdapter(OnCartActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<CartItemWithProduct> items) {
        this.items = items;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CartItemWithProduct item = items.get(position);
        holder.tvName.setText(item.product.name);
        holder.tvPrice.setText("₹" + (item.product.price * item.cartItem.quantity));
        holder.tvQuantity.setText(String.valueOf(item.cartItem.quantity));

        Glide.with(holder.itemView.getContext())
                .load(item.product.imageUrl)
                .placeholder(R.drawable.foodforlots_logo)
                .into(holder.ivImage);

        holder.btnIncrement.setOnClickListener(v -> listener.onQuantityChange(item, item.cartItem.quantity + 1));
        holder.btnDecrement.setOnClickListener(v -> {
            if (item.cartItem.quantity > 1) {
                listener.onQuantityChange(item, item.cartItem.quantity - 1);
            } else {
                listener.onRemoveItem(item);
            }
        });

        holder.btnRemove.setOnClickListener(v -> listener.onRemoveItem(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvName, tvPrice, tvQuantity, btnIncrement, btnDecrement, btnRemove;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_cart_image);
            tvName = itemView.findViewById(R.id.tv_cart_item_name);
            tvPrice = itemView.findViewById(R.id.tv_cart_item_price);
            tvQuantity = itemView.findViewById(R.id.tv_quantity);
            btnIncrement = itemView.findViewById(R.id.btn_increment);
            btnDecrement = itemView.findViewById(R.id.btn_decrement);
            btnRemove = itemView.findViewById(R.id.btn_remove_item);
        }
    }
}
