package com.example.foodforlots.ui.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.PasswordTransformationMethod;
import android.text.method.HideReturnsTransformationMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.foodforlots.R;
import com.example.foodforlots.data.local.AppDatabase;
import com.example.foodforlots.data.local.User;
import com.example.foodforlots.util.SharedPrefManager;
import com.example.foodforlots.util.PasswordHasher;

public class LoginFragment extends Fragment {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegister, tvForgotPassword;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etEmail = view.findViewById(R.id.et_email);
        etPassword = view.findViewById(R.id.et_password);
        btnLogin = view.findViewById(R.id.btn_login);
        tvRegister = view.findViewById(R.id.tv_register);
        tvForgotPassword = view.findViewById(R.id.tv_forgot_password);

        btnLogin.setOnClickListener(v -> attemptLogin());

        tvRegister.setOnClickListener(v -> Navigation.findNavController(view).navigate(R.id.nav_register));

        tvForgotPassword.setOnClickListener(v -> 
            Toast.makeText(requireContext(), "Password reset link has been sent to your email.", Toast.LENGTH_SHORT).show()
        );

        ImageView passwordToggle = view.findViewById(R.id.iv_password_toggle);
        passwordToggle.setOnClickListener(v -> {
            int selection = etPassword.getSelectionStart();
            boolean hidden = etPassword.getTransformationMethod() instanceof PasswordTransformationMethod;
            etPassword.setTransformationMethod(hidden
                    ? HideReturnsTransformationMethod.getInstance()
                    : PasswordTransformationMethod.getInstance());
            etPassword.setSelection(Math.max(selection, 0));
        });
    }

    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            return;
        }

        AppDatabase db = AppDatabase.getDatabase(requireContext());
        AppDatabase.databaseWriteExecutor.execute(() -> {
            User user = db.userDao().getUserByEmail(email);
            boolean authenticated = user != null && PasswordHasher.verify(password, user.password);

            // Upgrade an account from the app's legacy plaintext format after a valid sign-in.
            if (!authenticated && user != null && !PasswordHasher.isHashed(user.password)
                    && password.equals(user.password)) {
                db.userDao().updatePassword(email, PasswordHasher.hash(password));
                authenticated = true;
            }
            final boolean isAuthenticated = authenticated;
            requireActivity().runOnUiThread(() -> {
                if (isAuthenticated) {
                    SharedPrefManager prefManager = new SharedPrefManager(requireContext());
                    prefManager.setLoggedIn(true, user.email, user.name);
                    Toast.makeText(requireContext(), "Welcome back, " + user.name + "!", Toast.LENGTH_SHORT).show();
                    Navigation.findNavController(requireView()).navigate(R.id.nav_home);
                } else {
                    Toast.makeText(requireContext(), "Invalid email or password", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}
