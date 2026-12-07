package com.example.foodforlots.util;

import android.view.View;

import com.example.foodforlots.R;

/** Applies the user's selected app background to a fragment's root view. */
public final class BackgroundStyle {
    private BackgroundStyle() { }

    public static void apply(View root, SharedPrefManager preferences) {
        switch (preferences.getCardStyle()) {
            case "Pink":
                root.setBackgroundResource(R.drawable.bg_app_gradient_pink);
                break;
            case "Orange":
                root.setBackgroundResource(R.drawable.bg_app_gradient_orange);
                break;
            case "Green":
                root.setBackgroundResource(R.drawable.bg_app_gradient_green);
                break;
            default:
                root.setBackgroundResource(R.drawable.bg_app_gradient);
                break;
        }
    }
}
