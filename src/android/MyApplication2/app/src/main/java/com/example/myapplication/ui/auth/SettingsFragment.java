package com.example.myapplication.ui.auth;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.navigation.Navigation;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.myapplication.models.UpdateUserRequest;
import com.example.myapplication.R;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiService;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SettingsFragment extends Fragment {

    private EditText firstNameInput, lastNameInput, passwordInput, confirmPasswordInput, phoneInput;
    private Button saveBtn, cancelBtn;

    private ApiService apiService;
    private String token;
    private String userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        firstNameInput = view.findViewById(R.id.firstNameInput);
        lastNameInput = view.findViewById(R.id.lastNameInput);
        passwordInput = view.findViewById(R.id.passwordInput);
        confirmPasswordInput = view.findViewById(R.id.confirmPasswordInput);
        phoneInput = view.findViewById(R.id.phoneInput);

        saveBtn = view.findViewById(R.id.saveBtn);
        cancelBtn = view.findViewById(R.id.cancelBtn);

        // API service instance
        apiService = ApiClient.getApiService();

        // קבלת token ו userId מ SharedPreferences (שם auth, כמו ב ComposeFragment)
        Context context = getContext();
        if (context != null) {
            SharedPreferences prefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE);
            token = prefs.getString("jwt_token", null);
            userId = prefs.getString("userId", null);
        }

        if (userId == null || token == null) {
            Toast.makeText(getContext(), "User not logged in properly.", Toast.LENGTH_SHORT).show();
            // אפשר לטפל פה בניווט חזרה למסך התחברות, או סיום פרגמנט
            return view;
        }

        saveBtn.setOnClickListener(v -> {
            String firstName = firstNameInput.getText().toString().trim();
            String lastName = lastNameInput.getText().toString().trim();
            String password = passwordInput.getText().toString();
            String confirmPassword = confirmPasswordInput.getText().toString();
            String phone = phoneInput.getText().toString().trim();

            if (!TextUtils.isEmpty(password) && !password.equals(confirmPassword)) {
                Toast.makeText(getContext(), "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            UpdateUserRequest updateRequest = new UpdateUserRequest(
                    firstName.isEmpty() ? null : firstName,
                    lastName.isEmpty() ? null : lastName,
                    password.isEmpty() ? null : password,
                    phone.isEmpty() ? null : phone
            );

            String authHeader = "Bearer " + token;

            apiService.updateUser(authHeader, userId, updateRequest).enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(getContext(), "Settings updated successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getContext(), "Failed to update: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                    Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        cancelBtn.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());
        Button logoutBtn = view.findViewById(R.id.logoutBtn);

        logoutBtn.setOnClickListener(v -> {
            // מחיקת token ו userId מה SharedPreferences
            if (getContext() != null) {
                SharedPreferences prefs = getContext().getSharedPreferences("auth", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.remove("jwt_token");
                editor.remove("userId");
                editor.apply();
            }

            // ניווט לפרגמנט ה-Login וניקוי ה-back stack כדי למנוע חזרה
            if (getActivity() != null) {
                // אם אתה משתמש ב-Navigation Component:
                Navigation.findNavController(v).navigate(
                        R.id.nav_login,
                        null,
                        new androidx.navigation.NavOptions.Builder()
                                .setPopUpTo(R.id.mobile_navigation, true) // מנקה את כל ה-back stack עד ל-root (תתאם לפי ה-id שלך)
                                .build()
                );
            }
        });
        return view;
    }
}
