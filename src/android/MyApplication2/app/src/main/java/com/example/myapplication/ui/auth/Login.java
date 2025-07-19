package com.example.myapplication.ui.auth;
import com.example.myapplication.R;
import com.example.myapplication.utils.JwtUtils;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.navigation.NavOptions;

import androidx.fragment.app.Fragment;

import com.example.myapplication.models.LoginRequest;
import com.example.myapplication.models.LoginResponse;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;
import androidx.navigation.fragment.NavHostFragment;

import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Login extends Fragment {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mParam1;
    private String mParam2;
    Fragment fragment = this;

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

        EditText emailEditText = root.findViewById(R.id.emailEditText);
        EditText passwordEditText = root.findViewById(R.id.passwordEditText);
        Button loginButton = root.findViewById(R.id.loginButton);
        Button registerButton = root.findViewById(R.id.registerButton); // ← הוספנו את זה

        ApiService apiService = ApiClient.getApiService();

        loginButton.setOnClickListener(v -> {
            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();

            LoginRequest loginRequest = new LoginRequest(email, password);

            Call<LoginResponse> call = apiService.loginUser(loginRequest);

            call.enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        String token = response.body().getToken();
                        if (token == null || token.isEmpty()) {
                            Toast.makeText(getContext(), "Failed to get token from response", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String userId = JwtUtils.getUserIdFromToken(token);

                        SharedPreferences prefs = requireActivity().getSharedPreferences("auth", Context.MODE_PRIVATE);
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
                        int code = response.code();
                        String errorMsg = "Unknown error";

                        try {
                            if (response.errorBody() != null) {
                                errorMsg = response.errorBody().string();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        Toast.makeText(getContext(), "Login failed: HTTP " + code + "\n" + errorMsg, Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<LoginResponse> call, Throwable t) {
                    Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    t.printStackTrace();
                }
            });
        });

        registerButton.setOnClickListener(v -> {
            NavHostFragment.findNavController(Login.this)
                    .navigate(R.id.action_login_to_register); // ← ודא שזה מוגדר ב-nav_graph.xml
        });

        return root;
    }
}
