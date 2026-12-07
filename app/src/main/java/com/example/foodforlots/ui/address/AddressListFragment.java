package com.example.foodforlots.ui.address;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foodforlots.R;
import com.example.foodforlots.data.local.Address;
import com.example.foodforlots.data.local.AppDatabase;
import com.example.foodforlots.ui.adapters.AddressAdapter;

public class AddressListFragment extends Fragment {

    private RecyclerView rvAddresses;
    private Button btnAddAddress;
    private AddressAdapter addressAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_address_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvAddresses = view.findViewById(R.id.rv_addresses);
        btnAddAddress = view.findViewById(R.id.btn_add_address);

        btnAddAddress.setOnClickListener(v -> Navigation.findNavController(view).navigate(R.id.nav_add_edit_address));

        rvAddresses.setLayoutManager(new LinearLayoutManager(requireContext()));
        addressAdapter = new AddressAdapter(new AddressAdapter.OnAddressActionListener() {
            @Override
            public void onSetDefault(Address address) {
                AppDatabase db = AppDatabase.getDatabase(requireContext());
                AppDatabase.databaseWriteExecutor.execute(() -> {
                    db.addressDao().resetDefaultAddress();
                    address.isDefault = true;
                    db.addressDao().update(address);
                });
            }

            @Override
            public void onDelete(Address address) {
                new AlertDialog.Builder(requireContext())
                        .setTitle("Delete Address")
                        .setMessage("Are you sure you want to delete this address?")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            AppDatabase db = AppDatabase.getDatabase(requireContext());
                            AppDatabase.databaseWriteExecutor.execute(() -> db.addressDao().delete(address));
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }

            @Override
            public void onSelect(Address address) {
                Bundle bundle = new Bundle();
                bundle.putInt("addressId", address.id);
                Navigation.findNavController(view).navigate(R.id.nav_add_edit_address, bundle);
            }
        });
        rvAddresses.setAdapter(addressAdapter);

        AppDatabase.getDatabase(requireContext()).addressDao().getAllAddresses().observe(getViewLifecycleOwner(), addresses -> {
            if (addresses != null) {
                addressAdapter.setAddresses(addresses);
            }
        });
    }
}
