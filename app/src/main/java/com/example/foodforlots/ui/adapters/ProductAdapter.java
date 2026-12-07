package com.example.foodforlots.ui.adapters;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.foodforlots.R;
import com.example.foodforlots.data.local.AppDatabase;
import com.example.foodforlots.data.local.CartItem;
import com.example.foodforlots.data.local.Product;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    private List<Product> products = new ArrayList<>();
    private final OnProductActionListener listener;
    private final Map<Integer, Integer> cartQuantities = new HashMap<>();
    private LiveData<List<CartItem>> cartItemsLiveData;
    private Observer<List<CartItem>> cartObserver;

    public interface OnProductActionListener {
        void onAddToCart(Product product);
        void onToggleFavorite(Product product);
        void onOpenRestaurant(Product product);
    }

    public ProductAdapter(OnProductActionListener listener) {
        this.listener = listener;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = products.get(position);
        holder.tvName.setText(product.name);
        holder.tvRestaurant.setText(product.restaurantName);
        holder.tvPrice.setText("₹" + product.price);
        holder.tvRating.setText("★ " + product.rating);
        holder.ivDietaryMark.setImageResource(product.isVegetarian
                ? R.drawable.ic_veg_mark : R.drawable.ic_non_veg_mark);

        Glide.with(holder.itemView.getContext())
                .load(product.imageUrl)
                .placeholder(R.drawable.foodforlots_logo)
                .into(holder.ivImage);

        if (product.isFavorite) {
            holder.ivFavorite.setColorFilter(ContextCompat.getColor(holder.itemView.getContext(), R.color.primary_orange));
        } else {
            holder.ivFavorite.setColorFilter(ContextCompat.getColor(holder.itemView.getContext(), R.color.text_hint));
        }

        holder.ivFavorite.setOnClickListener(v -> listener.onToggleFavorite(product));
        holder.itemView.setOnClickListener(v -> listener.onOpenRestaurant(product));
        holder.ivImage.setOnClickListener(v -> showProductDetails(v, product));
        holder.ivDietaryMark.setOnClickListener(v -> showProductDetails(v, product));
        holder.btnAddToCart.setOnClickListener(v -> listener.onAddToCart(product));
        holder.btnIncreaseQuantity.setOnClickListener(v -> listener.onAddToCart(product));
        holder.btnDecreaseQuantity.setOnClickListener(v -> decreaseQuantity(holder.itemView, product));

        int quantity = cartQuantities.containsKey(product.id) ? cartQuantities.get(product.id) : 0;
        holder.btnAddToCart.setVisibility(quantity > 0 ? View.GONE : View.VISIBLE);
        holder.quantityStepper.setVisibility(quantity > 0 ? View.VISIBLE : View.GONE);
        holder.tvQuantity.setText(String.valueOf(quantity));
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        if (cartObserver != null) return;
        cartItemsLiveData = AppDatabase.getDatabase(recyclerView.getContext().getApplicationContext())
                .cartDao().getCartItemsLiveData();
        cartObserver = this::setCartItems;
        cartItemsLiveData.observeForever(cartObserver);
    }

    @Override
    public void onDetachedFromRecyclerView(@NonNull RecyclerView recyclerView) {
        if (cartItemsLiveData != null && cartObserver != null) {
            cartItemsLiveData.removeObserver(cartObserver);
            cartItemsLiveData = null;
            cartObserver = null;
        }
        super.onDetachedFromRecyclerView(recyclerView);
    }

    private void setCartItems(List<CartItem> cartItems) {
        cartQuantities.clear();
        if (cartItems != null) {
            for (CartItem item : cartItems) {
                cartQuantities.put(item.productId, item.quantity);
            }
        }
        notifyDataSetChanged();
    }

    private void decreaseQuantity(View itemView, Product product) {
        AppDatabase db = AppDatabase.getDatabase(itemView.getContext().getApplicationContext());
        AppDatabase.databaseWriteExecutor.execute(() -> {
            CartItem cartItem = db.cartDao().getCartItemByProductId(product.id);
            if (cartItem == null) return;
            if (cartItem.quantity <= 1) {
                db.cartDao().deleteByProductId(product.id);
            } else {
                cartItem.quantity -= 1;
                db.cartDao().update(cartItem);
            }
        });
    }

    private void showProductDetails(View anchor, Product product) {
        View dialogView = LayoutInflater.from(anchor.getContext())
                .inflate(R.layout.dialog_product_details, null, false);
        ((TextView) dialogView.findViewById(R.id.tv_dialog_product_name)).setText(product.name);
        ((TextView) dialogView.findViewById(R.id.tv_dialog_restaurant)).setText(product.restaurantName);
        ((TextView) dialogView.findViewById(R.id.tv_dialog_rating)).setText("★ " + product.rating);
        ((TextView) dialogView.findViewById(R.id.tv_dialog_description)).setText(product.description);
        Glide.with(anchor.getContext()).load(product.imageUrl)
                .placeholder(R.drawable.foodforlots_logo)
                .centerCrop()
                .into((ImageView) dialogView.findViewById(R.id.iv_dialog_product_image));

        AlertDialog dialog = new AlertDialog.Builder(anchor.getContext()).setView(dialogView).create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setWindowAnimations(0);
        }
        dialogView.findViewById(R.id.btn_dialog_close).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage, ivFavorite, ivDietaryMark;
        TextView tvName, tvRestaurant, tvPrice, tvRating, tvQuantity, btnDecreaseQuantity, btnIncreaseQuantity;
        Button btnAddToCart;
        LinearLayout quantityStepper;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_product_image);
            ivFavorite = itemView.findViewById(R.id.iv_favorite);
            ivDietaryMark = itemView.findViewById(R.id.iv_dietary_mark);
            tvName = itemView.findViewById(R.id.tv_product_name);
            tvRestaurant = itemView.findViewById(R.id.tv_restaurant_name);
            tvPrice = itemView.findViewById(R.id.tv_product_price);
            tvRating = itemView.findViewById(R.id.tv_product_rating);
            btnAddToCart = itemView.findViewById(R.id.btn_add_to_cart);
            quantityStepper = itemView.findViewById(R.id.ll_quantity_stepper);
            tvQuantity = itemView.findViewById(R.id.tv_product_quantity);
            btnDecreaseQuantity = itemView.findViewById(R.id.btn_decrease_quantity);
            btnIncreaseQuantity = itemView.findViewById(R.id.btn_increase_quantity);
        }
    }
}
