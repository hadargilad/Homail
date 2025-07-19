package com.example.myapplication.ui.auth;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiService;
import com.example.myapplication.models.ProfilePicBase64Request;
import com.example.myapplication.models.UpdateUserRequest;
import com.example.myapplication.models.User;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.google.android.material.switchmaterial.SwitchMaterial;
import androidx.appcompat.app.AppCompatDelegate;

public class SettingsFragment extends Fragment {

    private EditText firstNameInput, lastNameInput, passwordInput, confirmPasswordInput, phoneInput;
    private Button saveBtn, cancelBtn, selectProfilePicButton;
    private ImageView profileImageView;
    private TextView profileInitialText;

    private ApiService apiService;
    private String token;
    private String userId;

    private Uri selectedImageUri = null;

    private ActivityResultLauncher<String> pickImageLauncher;

    private SwitchMaterial themeSwitch;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        profileImageView = view.findViewById(R.id.profileImageView);
        // כאן נוסיף TextView קטן שיציג את האות הראשונית על תמונת הפרופיל (צריך להוסיף ב-XML)
        // אפשר להוסיף אותו אם אין כרגע - אבל אם אין אפשר לעשות עם overlay או נפרד
        // נניח שקיים TextView עם id profileInitialText:
        profileInitialText = view.findViewById(R.id.profileInitialText);

        firstNameInput = view.findViewById(R.id.firstNameInput);
        lastNameInput = view.findViewById(R.id.lastNameInput);
        passwordInput = view.findViewById(R.id.passwordInput);
        confirmPasswordInput = view.findViewById(R.id.confirmPasswordInput);
        phoneInput = view.findViewById(R.id.phoneInput);

        saveBtn = view.findViewById(R.id.saveBtn);
        cancelBtn = view.findViewById(R.id.cancelBtn);
        themeSwitch = view.findViewById(R.id.themeSwitch);


        SharedPreferences themeprefs = requireContext().getSharedPreferences("theme_prefs", Context.MODE_PRIVATE);
        boolean darkModeOn = themeprefs.getBoolean("dark_mode", false);
        themeSwitch.setChecked(darkModeOn);
        AppCompatDelegate.setDefaultNightMode(darkModeOn ?
                AppCompatDelegate.MODE_NIGHT_YES :
                AppCompatDelegate.MODE_NIGHT_NO);


        themeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = themeprefs.edit();
            editor.putBoolean("dark_mode", isChecked);
            editor.apply();

            AppCompatDelegate.setDefaultNightMode(isChecked ?
                    AppCompatDelegate.MODE_NIGHT_YES :
                    AppCompatDelegate.MODE_NIGHT_NO);
        });

        selectProfilePicButton = view.findViewById(R.id.selectProfilePicButton);

        apiService = ApiClient.getApiService();

        Context context = getContext();
        if (context != null) {
            SharedPreferences prefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE);
            token = prefs.getString("jwt_token", null);
            userId = prefs.getString("userId", null);
        }
        Log.d("MY_DEBUG_TAG", "userId: " + userId);
        Log.d("MY_DEBUG_TAG", "token: " + token);

        if (userId == null || token == null) {
            Toast.makeText(
                    getContext(),
                    "userId: " + userId + "\ntoken: " + token,
                    Toast.LENGTH_LONG
            ).show();
            return view;
        }

        // טען את פרטי המשתמש כולל תמונת פרופיל
        loadUserData();

        // רישום לפעולה לבחירת תמונה מהגלריה
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;
                        // הצג את התמונה שבחר המשתמש במקום התמונה הקיימת
                        profileImageView.setVisibility(View.VISIBLE);
                        profileInitialText.setVisibility(View.GONE);
                        Glide.with(requireContext())
                                .load(uri)
                                .circleCrop()
                                .into(profileImageView);
                        Toast.makeText(getContext(), "Profile picture selected", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        selectProfilePicButton.setOnClickListener(v -> {
            pickImageLauncher.launch("image/*");
        });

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

            if (selectedImageUri != null) {
                uploadProfilePic(selectedImageUri, () -> updateUserDetails(firstName, lastName, password, phone));
            } else {
                updateUserDetails(firstName, lastName, password, phone);
            }
        });

        cancelBtn.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());

        Button logoutBtn = view.findViewById(R.id.logoutBtn);
        logoutBtn.setOnClickListener(v -> {
            if (getContext() != null) {
                SharedPreferences prefs = getContext().getSharedPreferences("auth", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.remove("jwt_token");
                editor.remove("userId");
                editor.apply();
            }
            if (getActivity() != null) {
                Navigation.findNavController(v).navigate(
                        R.id.nav_login,
                        null,
                        new androidx.navigation.NavOptions.Builder()
                                .setPopUpTo(R.id.mobile_navigation, true)
                                .build()
                );
            }
        });

        return view;
    }

    private void loadUserData() {
        String authHeader = "Bearer " + token;
        apiService.getUser(authHeader, userId).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();

                    // מלא שדות טקסט
                    if (user.getFirstName() != null) firstNameInput.setText(user.getFirstName());
                    if (user.getLastName() != null) lastNameInput.setText(user.getLastName());

                    // הצג תמונת פרופיל או אות ראשונה
                    if (user.getProfilePicUrl() != null && !user.getProfilePicUrl().isEmpty()) {
                        profileInitialText.setVisibility(View.GONE);
                        profileImageView.setVisibility(View.VISIBLE);

                        String fullImageUrl = ApiClient.getBaseUrl() + user.getProfilePicUrl();
                        Glide.with(requireContext())
                                .load(fullImageUrl)
                                .placeholder(R.drawable.circle_background)
                                .error(R.drawable.circle_background)
                                .circleCrop()
                                .into(profileImageView);
                    } else {
                        showInitialWithRandomBackground(user);
                    }
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Toast.makeText(getContext(), "Failed to load user data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showInitialWithRandomBackground(User user) {
        profileImageView.setVisibility(View.GONE);
        profileInitialText.setVisibility(View.VISIBLE);

        char initialChar = '?';
        if (user != null && user.getFirstName() != null && !user.getFirstName().isEmpty()) {
            initialChar = Character.toUpperCase(user.getFirstName().charAt(0));
            profileInitialText.setText(String.valueOf(initialChar));
        } else {
            profileInitialText.setText("?");
        }

        int backgroundRes;
        if (initialChar >= 'A' && initialChar <= 'F') {
            backgroundRes = R.drawable.circle_blue_bg;
        } else if (initialChar >= 'G' && initialChar <= 'L') {
            backgroundRes = R.drawable.circle_red_bg;
        } else if (initialChar >= 'M' && initialChar <= 'R') {
            backgroundRes = R.drawable.circle_green_bg;
        } else if (initialChar >= 'S' && initialChar <= 'Z') {
            backgroundRes = R.drawable.circle_gray_bg;
        } else {
            backgroundRes = R.drawable.circle_gray_bg;
        }

        profileInitialText.setBackgroundResource(backgroundRes);
    }

    // פונקציות updateUserDetails ו-uploadProfilePic נשארות כפי שהיו

    private void updateUserDetails(String firstName, String lastName, String password, String phone) {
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
    }

    private void uploadProfilePic(Uri imageUri, Runnable onSuccessCallback) {
        try {
            InputStream inputStream = requireContext().getContentResolver().openInputStream(imageUri);
            ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();

            int bufferSize = 1024;
            byte[] buffer = new byte[bufferSize];

            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                byteBuffer.write(buffer, 0, len);
            }
            inputStream.close();

            byte[] imageBytes = byteBuffer.toByteArray();

            String mimeType = requireContext().getContentResolver().getType(imageUri);
            String base64Image = android.util.Base64.encodeToString(imageBytes, android.util.Base64.NO_WRAP);

            String imageData = "data:" + mimeType + ";base64," + base64Image;

            String authHeader = "Bearer " + token;

            apiService.uploadProfileBase64(authHeader, userId, new ProfilePicBase64Request(imageData))
                    .enqueue(new Callback<ResponseBody>() {
                        @Override
                        public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                            if (response.isSuccessful()) {
                                Toast.makeText(getContext(), "Profile picture updated successfully", Toast.LENGTH_SHORT).show();
                                if (onSuccessCallback != null) onSuccessCallback.run();
                            } else {
                                Toast.makeText(getContext(), "Failed: " + response.code(), Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<ResponseBody> call, Throwable t) {
                            Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Failed to read selected image", Toast.LENGTH_SHORT).show();
        }
    }
}
