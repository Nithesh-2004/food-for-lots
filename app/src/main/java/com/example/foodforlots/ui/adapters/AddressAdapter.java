package com.example.foodforlots.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foodforlots.R;
import com.example.foodforlots.data.local.Address;

import java.util.ArrayList;
import java.util.List;

public class AddressAdapter extends RecyclerView.Adapter<AddressAdapter.ViewHolder> {

    private List<Address> addresses = new ArrayList<>();
    private final OnAddressActionListener listener;

    public interface OnAddressActionListener {
        void onSetDefault(Address address);
        void onDelete(Address address);
        void onSelect(Address address);
    }

    public AddressAdapter(OnAddressActionListener listener) {
        this.listener = listener;
    }

    public void setAddresses(List<Address> addresses) {
        this.addresses = addresses;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_address, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Address address = addresses.get(position);
        holder.tvLabel.setText(address.label);
        holder.tvRecipientInfo.setText(address.recipientName + " • " + address.phone);
        holder.tvAddressFull.setText(address.houseBuilding + ", " + address.streetArea + ", " + address.city + " - " + address.postalCode);

        if (address.isDefault) {
            holder.tvDefaultBadge.setVisibility(View.VISIBLE);
            holder.btnSetDefault.setVisibility(View.GONE);
        } else {
            holder.tvDefaultBadge.setVisibility(View.GONE);
            holder.btnSetDefault.setVisibility(View.VISIBLE);
        }

        holder.btnSetDefault.setOnClickListener(v -> listener.onSetDefault(address));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(address));
        holder.itemView.setOnClickListener(v -> listener.onSelect(address));
    }

    @Override
    public int getItemCount() {
        return addresses.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvLabel, tvDefaultBadge, tvRecipientInfo, tvAddressFull;
        ImageView btnDelete;
        Button btnSetDefault;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvLabel = itemView.findViewById(R.id.tv_address_label);
            tvDefaultBadge = itemView.findViewById(R.id.tv_default_badge);
            tvRecipientInfo = itemView.findViewById(R.id.tv_recipient_info);
            tvAddressFull = itemView.findViewById(R.id.tv_address_full);
            btnDelete = itemView.findViewById(R.id.btn_delete_address);
            btnSetDefault = itemView.findViewById(R.id.btn_set_default);
        }
    }
}
