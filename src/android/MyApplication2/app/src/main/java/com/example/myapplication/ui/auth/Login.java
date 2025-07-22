package com.example.myapplication.ui.auth;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.example.myapplication.R;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiService;
import com.example.myapplication.models.LoginRequest;
import com.example.myapplication.models.LoginResponse;
import com.example.myapplication.utils.JwtUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Login extends Fragment {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mParam1;
    private String mParam2;
    private final Fragment fragment = this;

    public Login() {
        // Required empty public constructor
    }

    public static Login newInstance(String param1, String param2) {
        Login fragment = new Login();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_login, container, false);

        EditText emailEditText    = root.findViewById(R.id.emailEditText);
        EditText passwordEditText = root.findViewById(R.id.passwordEditText);
        Button loginButton        = root.findViewById(R.id.loginButton);
        Button registerButton     = root.findViewById(R.id.registerButton);

        ApiService apiService = ApiClient.getApiService();

        loginButton.setOnClickListener(v -> {
            String email    = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();

            LoginRequest loginRequest = new LoginRequest(email, password);
            Call<LoginResponse> call = apiService.loginUser(loginRequest);

            call.enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        String token = response.body().getToken();
                        if (token == null || token.isEmpty()) {
                            showErrorDialog(
                                    "Login Error",
                                    "Failed to retrieve authentication token. Please try again."
                            );
                            return;
                        }

                        String userId = JwtUtils.getUserIdFromToken(token);
                        SharedPreferences themePrefs = requireActivity()
                                .getSharedPreferences("theme_prefs", Context.MODE_PRIVATE);
                        boolean darkMode = themePrefs.getBoolean("dark_mode", false);


                        AppCompatDelegate.setDefaultNightMode(
                                darkMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
                        );
                        SharedPreferences prefs = requireActivity()
                                .getSharedPreferences("auth", Context.MODE_PRIVATE);
                        prefs.edit()
                                .putString("jwt_token", token)
                                .putString("userId", userId)
                                .apply();

                        NavOptions navOptions = new NavOptions.Builder()
                                .setPopUpTo(R.id.nav_register, true)
                                .setPopUpTo(R.id.nav_login, true)
                                .build();

                        NavHostFragment.findNavController(fragment)
                                .navigate(R.id.nav_inbox, null, navOptions);

                    } else {
                        String userMessage;
                        if (response.code() == 401) {
                            userMessage = "Invalid email or password.";
                        } else {
                            userMessage = "Login failed. Please try again.";
                        }

                        showErrorDialog(
                                "Login Failed",
                                userMessage
                        );
                    }
                }

                @Override
                public void onFailure(Call<LoginResponse> call, Throwable t) {
                    showErrorDialog(
                            "Network Error",
                            "Could not connect to server:\n" + t.getMessage()
                    );
                    t.printStackTrace();
                }
            });
        });

        registerButton.setOnClickListener(v -> {
            NavHostFragment.findNavController(Login.this)
                    .navigate(R.id.action_login_to_register);
        });

        return root;
    }

    /** Helper to show a modal pop‑up with your custom theme. */
    private void showErrorDialog(String title, String message) {
        Context ctx = requireContext();
        View view = LayoutInflater.from(ctx)
                .inflate(R.layout.dialog_custom_alert, null, false);

        ((TextView) view.findViewById(R.id.tvAlertTitle)).setText(title);
        ((TextView) view.findViewById(R.id.tvAlertMessage)).setText(message);

        AlertDialog dialog = new MaterialAlertDialogBuilder(ctx)
                .setView(view)
                .create();

        View ok = view.findViewById(R.id.btnAlertOk);
        if (ok != null) ok.setOnClickListener(v -> dialog.dismiss());

        dialog.setOnShowListener(d -> {
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                dialog.getWindow().setLayout(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                dialog.getWindow().setGravity(Gravity.CENTER);
            }
        });

        dialog.show();
    }

}
