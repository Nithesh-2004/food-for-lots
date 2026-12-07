package com.example.foodforlots.ui.settings;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.bumptech.glide.Glide;
import com.example.foodforlots.R;
import com.example.foodforlots.data.local.AppDatabase;
import com.example.foodforlots.util.BackgroundStyle;
import com.example.foodforlots.util.SharedPrefManager;
import com.google.android.material.imageview.ShapeableImageView;

public class ProfileSettingsFragment extends Fragment {
    private SharedPrefManager pref;
    private ShapeableImageView profilePhoto;
    private TextView historyLimit;

    private final ActivityResultLauncher<String[]> profilePhotoPicker = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(), this::saveProfilePhoto);

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile_settings, container, false);
    }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        pref = new SharedPrefManager(requireContext());
        BackgroundStyle.apply(view, pref);
        profilePhoto = view.findViewById(R.id.iv_profile_photo);
        historyLimit = view.findViewById(R.id.tv_history_limit);
        SeekBar historySeekBar = view.findViewById(R.id.seek_history_limit);

        loadProfilePhoto();
        profilePhoto.setOnClickListener(v -> profilePhotoPicker.launch(new String[]{"image/*"}));
        view.findViewById(R.id.iv_back).setOnClickListener(v -> Navigation.findNavController(view).navigateUp());
        view.findViewById(R.id.btn_theme_light).setOnClickListener(v -> setDarkTheme(false));
        view.findViewById(R.id.btn_theme_dark).setOnClickListener(v -> setDarkTheme(true));

        int savedLimit = Math.max(10, Math.min(30, pref.getHistoryLimit()));
        historySeekBar.setProgress(savedLimit - 10);
        showHistoryLimit(savedLimit);
        historySeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int limit = progress + 10;
                pref.setHistoryLimit(limit);
                showHistoryLimit(limit);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        bindStyle(view, R.id.style_default, "Default");
        bindStyle(view, R.id.style_pink, "Pink");
        bindStyle(view, R.id.style_orange, "Orange");
        bindStyle(view, R.id.style_green, "Green");
        updateStyleSelection(view);
        view.findViewById(R.id.tv_manage_addresses).setOnClickListener(v -> Navigation.findNavController(view).navigate(R.id.nav_address_list));
        view.findViewById(R.id.tv_clear_order_history).setOnClickListener(v -> confirmClearHistory());
        view.findViewById(R.id.btn_logout).setOnClickListener(v -> confirmLogout(view));
        view.findViewById(R.id.btn_exit_app).setOnClickListener(v -> requireActivity().finish());
    }

    private void setDarkTheme(boolean dark) {
        pref.setDarkMode(dark);
        requireActivity().recreate();
    }

    private void bindStyle(View root, int viewId, String style) {
        root.findViewById(viewId).setOnClickListener(v -> {
            pref.setCardStyle(style);
            BackgroundStyle.apply(root, pref);
            updateStyleSelection(root);
            Toast.makeText(requireContext(), style + " background selected", Toast.LENGTH_SHORT).show();
        });
    }

    private void updateStyleSelection(View root) {
        String selectedStyle = pref.getCardStyle();
        root.findViewById(R.id.style_default).setBackgroundResource(
                "Default".equals(selectedStyle) ? R.drawable.bg_style_purple_selected : R.drawable.bg_style_purple);
        root.findViewById(R.id.style_pink).setBackgroundResource(
                "Pink".equals(selectedStyle) ? R.drawable.bg_style_pink_selected : R.drawable.bg_style_pink);
        root.findViewById(R.id.style_orange).setBackgroundResource(
                "Orange".equals(selectedStyle) ? R.drawable.bg_style_orange_selected : R.drawable.bg_style_orange);
        root.findViewById(R.id.style_green).setBackgroundResource(
                "Green".equals(selectedStyle) ? R.drawable.bg_style_green_selected : R.drawable.bg_style_green);
    }

    private void showHistoryLimit(int limit) { historyLimit.setText(String.valueOf(limit)); }

    private void saveProfilePhoto(Uri uri) {
        if (uri == null || !isAdded()) return;
        try { requireContext().getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION); }
        catch (SecurityException ignored) { }
        pref.setProfileImageUri(uri.toString());
        showProfileImage(uri);
    }

    private void loadProfilePhoto() {
        String uri = pref.getProfileImageUri();
        if (uri.isEmpty()) {
            profilePhoto.setImageResource(R.drawable.ic_profile);
            profilePhoto.setImageTintList(android.content.res.ColorStateList.valueOf(requireContext().getColor(R.color.primary_purple)));
        } else showProfileImage(Uri.parse(uri));
    }

    private void showProfileImage(Uri uri) {
        profilePhoto.setImageTintList(null);
        Glide.with(this).load(uri).centerCrop().into(profilePhoto);
    }

    private void confirmClearHistory() {
        new AlertDialog.Builder(requireContext()).setTitle("Clear history?")
                .setMessage("This removes all order history records.").setNegativeButton("Cancel", null)
                .setPositiveButton("Clear", (dialog, which) -> AppDatabase.databaseWriteExecutor.execute(() -> {
                    AppDatabase db = AppDatabase.getDatabase(requireContext());
                    db.orderDao().clearAllOrderItems(); db.orderDao().clearAllOrders();
                })).show();
    }

    private void confirmLogout(View view) {
        new AlertDialog.Builder(requireContext()).setTitle("Logout?")
                .setMessage("You will need to sign in again to place orders.").setNegativeButton("Cancel", null)
                .setPositiveButton("Logout", (dialog, which) -> { pref.logout(); Navigation.findNavController(view).navigate(R.id.nav_login); }).show();
    }
}
