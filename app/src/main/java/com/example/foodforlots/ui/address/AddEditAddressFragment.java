package com.example.foodforlots.ui.address;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.foodforlots.R;
import com.example.foodforlots.data.local.Address;
import com.example.foodforlots.data.local.AppDatabase;

public class AddEditAddressFragment extends Fragment {

    private EditText etLabel, etRecipientName, etPhone, etHouse, etStreet, etLandmark, etCity, etPin;
    private CheckBox cbDefault;
    private Button btnSave;
    private int addressId;
    private Address existingAddress;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_edit_address, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etLabel = view.findViewById(R.id.et_label);
        etRecipientName = view.findViewById(R.id.et_recipient_name);
        etPhone = view.findViewById(R.id.et_phone);
        etHouse = view.findViewById(R.id.et_house);
        etStreet = view.findViewById(R.id.et_street);
        etLandmark = view.findViewById(R.id.et_landmark);
        etCity = view.findViewById(R.id.et_city);
        etPin = view.findViewById(R.id.et_pin);
        cbDefault = view.findViewById(R.id.cb_default);
        btnSave = view.findViewById(R.id.btn_save_address);

        addressId = getArguments() != null ? getArguments().getInt("addressId", 0) : 0;
        if (addressId != 0) {
            btnSave.setText("UPDATE ADDRESS");
            loadAddress();
        }

        btnSave.setOnClickListener(v -> saveAddress());
    }

    private void loadAddress() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Address address = AppDatabase.getDatabase(requireContext()).addressDao().getAddressById(addressId);
            if (address == null || !isAdded()) return;
            requireActivity().runOnUiThread(() -> populateAddress(address));
        });
    }

    private void populateAddress(Address address) {
        existingAddress = address;
        etLabel.setText(address.label);
        etRecipientName.setText(address.recipientName);
        etPhone.setText(address.phone);
        etHouse.setText(address.houseBuilding);
        etStreet.setText(address.streetArea);
        etLandmark.setText(address.landmark);
        etCity.setText(address.city);
        etPin.setText(address.postalCode);
        cbDefault.setChecked(address.isDefault);
    }

    private void saveAddress() {
        String label = etLabel.getText().toString().trim();
        String recipient = etRecipientName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String house = etHouse.getText().toString().trim();
        String street = etStreet.getText().toString().trim();
        String landmark = etLandmark.getText().toString().trim();
        String city = etCity.getText().toString().trim();
        String pin = etPin.getText().toString().trim();
        boolean isDefault = cbDefault.isChecked();

        if (TextUtils.isEmpty(label)) label = "Home";
        if (TextUtils.isEmpty(recipient)) {
            etRecipientName.setError("Name is required");
            return;
        }
        if (TextUtils.isEmpty(phone)) {
            etPhone.setError("Phone is required");
            return;
        }
        if (TextUtils.isEmpty(house)) {
            etHouse.setError("House / Flat is required");
            return;
        }
        if (TextUtils.isEmpty(city)) {
            etCity.setError("City is required");
            return;
        }

        final String finalLabel = label;
        AppDatabase db = AppDatabase.getDatabase(requireContext());
        AppDatabase.databaseWriteExecutor.execute(() -> {
            if (isDefault) {
                db.addressDao().resetDefaultAddress();
            }
            if (existingAddress == null) {
                db.addressDao().insert(new Address(finalLabel, recipient, phone, house, street, landmark, city, "Karnataka", pin, isDefault));
            } else {
                existingAddress.label = finalLabel;
                existingAddress.recipientName = recipient;
                existingAddress.phone = phone;
                existingAddress.houseBuilding = house;
                existingAddress.streetArea = street;
                existingAddress.landmark = landmark;
                existingAddress.city = city;
                existingAddress.postalCode = pin;
                existingAddress.isDefault = isDefault;
                db.addressDao().update(existingAddress);
            }

            requireActivity().runOnUiThread(() -> {
                Toast.makeText(requireContext(), existingAddress == null ? "Address saved successfully!" : "Address updated successfully!", Toast.LENGTH_SHORT).show();
                Navigation.findNavController(requireView()).popBackStack();
            });
        });
    }
}
