package com.example.myapplication.ui.auth;

import android.content.Context;
import com.bumptech.glide.Glide;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.myapplication.R;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiService;
import com.example.myapplication.models.ProfilePicBase64Request;
import com.example.myapplication.models.UpdateUserRequest;
import com.example.myapplication.models.User;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.shape.MaterialShapeDrawable;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.regex.Pattern;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SettingsFragment extends Fragment {

    private EditText firstNameInput, lastNameInput, passwordInput, confirmPasswordInput, phoneInput;
    private Button saveBtn, cancelBtn, selectProfilePicButton;
    private ImageView profileImageView;
    private TextView profileInitialText;
    private SwitchMaterial themeSwitch;

    private ApiService apiService;
    private String token, userId;
    private Uri selectedImageUri = null;
    private ActivityResultLauncher<String> pickImageLauncher;

    private TextView greetingText;

    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,}");

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        // bind views
        greetingText           = view.findViewById(R.id.greetingText);
        profileImageView       = view.findViewById(R.id.profileImageView);
        profileInitialText     = view.findViewById(R.id.profileInitialText);
        firstNameInput         = view.findViewById(R.id.firstNameInput);
        lastNameInput          = view.findViewById(R.id.lastNameInput);
        passwordInput          = view.findViewById(R.id.passwordInput);
        confirmPasswordInput   = view.findViewById(R.id.confirmPasswordInput);
        phoneInput             = view.findViewById(R.id.phoneInput);
        saveBtn                = view.findViewById(R.id.saveBtn);
        cancelBtn              = view.findViewById(R.id.cancelBtn);
        selectProfilePicButton = view.findViewById(R.id.selectProfilePicButton);
        themeSwitch            = view.findViewById(R.id.themeSwitch);

        // set default greeting
        greetingText.setText("Hi!");

        // theme toggle
        SharedPreferences themeprefs = requireContext()
                .getSharedPreferences("theme_prefs", Context.MODE_PRIVATE);
        boolean darkModeOn = themeprefs.getBoolean("dark_mode", false);
        themeSwitch.setChecked(darkModeOn);
        AppCompatDelegate.setDefaultNightMode(
                darkModeOn ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
        themeSwitch.setOnCheckedChangeListener((btn, isChecked) -> {
            themeprefs.edit().putBoolean("dark_mode", isChecked).apply();
            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
        });

        // API setup & auth
        apiService = ApiClient.getApiService();
        SharedPreferences prefs = requireContext()
                .getSharedPreferences("auth", Context.MODE_PRIVATE);
        token  = prefs.getString("jwt_token", null);
        userId = prefs.getString("userId", null);
        if (userId == null || token == null) {
            showErrorDialog("Authentication Error",
                    "Missing user credentials. Please log in again.");
            return view;
        }

        loadUserData();

        // image picker
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;
                        profileImageView.setVisibility(View.VISIBLE);
                        profileInitialText.setVisibility(View.GONE);
                        Glide.with(requireContext())
                                .load(uri)
                                .circleCrop()
                                .into(profileImageView);
                        showSuccessSnack("Profile picture selected");
                    }
                }
        );
        selectProfilePicButton.setOnClickListener(v ->
                pickImageLauncher.launch("image/*")
        );

        // save
        saveBtn.setOnClickListener(v -> {
            String firstName       = firstNameInput.getText().toString().trim();
            String lastName        = lastNameInput.getText().toString().trim();
            String password        = passwordInput.getText().toString();
            String confirmPassword = confirmPasswordInput.getText().toString();
            String phone           = phoneInput.getText().toString().trim();

            // enforce complexity
            if (!TextUtils.isEmpty(password)
                    && !PASSWORD_PATTERN.matcher(password).matches()) {
                showErrorDialog(
                        "Weak Password",
                        "Password must be at least 8 characters and include at least one letter and one number."
                );
                return;
            }

            if (!TextUtils.isEmpty(password) && !password.equals(confirmPassword)) {
                showErrorDialog("Password Mismatch", "Passwords do not match");
                return;
            }

            if (selectedImageUri != null) {
                uploadProfilePic(selectedImageUri, () ->
                        updateUserDetails(firstName, lastName, password, phone)
                );
            } else {
                updateUserDetails(firstName, lastName, password, phone);
            }
        });

        cancelBtn.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack()
        );

        // logout
        view.findViewById(R.id.logoutBtn).setOnClickListener(v -> {
            requireContext().getSharedPreferences("auth", Context.MODE_PRIVATE)
                    .edit()
                    .clear()
                    .apply();
            SharedPreferences themeprefsmode = requireContext()
                    .getSharedPreferences("theme_prefs", Context.MODE_PRIVATE);
            themeprefsmode.edit().putBoolean("dark_mode", false).apply();
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            Navigation.findNavController(v).navigate(
                    R.id.nav_login,
                    null,
                    new androidx.navigation.NavOptions.Builder()
                            .setPopUpTo(R.id.mobile_navigation, true)
                            .build()
            );
        });

        return view;
    }

    private void loadUserData() {
        apiService.getUser("Bearer " + token, userId)
                .enqueue(new Callback<User>() {
                    @Override
                    public void onResponse(Call<User> call, Response<User> resp) {
                        if (resp.isSuccessful() && resp.body() != null) {
                            User user = resp.body();
                            // set greeting with actual first name
                            if (user.getFirstName() != null) {
                                greetingText.setText("Hi, " + user.getFirstName() + "!");
                            }
                            if (user.getFirstName() != null)
                                firstNameInput.setText(user.getFirstName());
                            if (user.getLastName() != null)
                                lastNameInput.setText(user.getLastName());


                            if (user.getProfilePicUrl() != null && !user.getProfilePicUrl().isEmpty()) {
                                profileInitialText.setVisibility(View.GONE);
                                profileImageView.setVisibility(View.VISIBLE);
                                String url = ApiClient.getBaseUrl() + user.getProfilePicUrl();
                                Context context = getContext();
                                if (context != null && isAdded()) {
                                    Glide.with(context)
                                            .load(url)
                                            .placeholder(R.drawable.circle_background)
                                            .error(R.drawable.circle_background)
                                            .circleCrop()
                                            .into(profileImageView);
                                }
                            } else {
                                showInitialWithRandomBackground(user);
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<User> call, Throwable t) {
                        showErrorDialog("Load Error", "Failed to load user data");
                    }
                });
    }

    private void showInitialWithRandomBackground(User user) {
        profileImageView.setVisibility(View.GONE);
        profileInitialText.setVisibility(View.VISIBLE);
        char initial = '?';
        if (user != null && user.getFirstName() != null && !user.getFirstName().isEmpty()) {
            initial = Character.toUpperCase(user.getFirstName().charAt(0));
        }
        profileInitialText.setText(String.valueOf(initial));

        int bgRes;
        if (initial >= 'A' && initial <= 'F')      bgRes = R.drawable.circle_blue_bg;
        else if (initial <= 'L')                   bgRes = R.drawable.circle_red_bg;
        else if (initial <= 'R')                   bgRes = R.drawable.circle_green_bg;
        else                                        bgRes = R.drawable.circle_gray_bg;
        profileInitialText.setBackgroundResource(bgRes);
    }

    private void updateUserDetails(String firstName, String lastName, String password, String phone) {
        UpdateUserRequest req = new UpdateUserRequest(
                firstName.isEmpty() ? null : firstName,
                lastName .isEmpty() ? null : lastName,
                password.isEmpty() ? null : password,
                phone   .isEmpty() ? null : phone
        );
        apiService.updateUser("Bearer " + token, userId, req)
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(@NonNull Call<ResponseBody> call,
                                           @NonNull Response<ResponseBody> resp) {
                        if (resp.isSuccessful()) {
                            showSuccessSnack("Settings updated successfully");
                        } else {
                            showErrorDialog("Update Failed", "Error code: " + resp.code());
                        }
                    }
                    @Override
                    public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                        showErrorDialog("Error", t.getMessage());
                    }
                });
    }

    private void uploadProfilePic(Uri uri, Runnable onSuccess) {
        try {
            InputStream in = requireContext().getContentResolver().openInputStream(uri);
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            byte[] tmp = new byte[1024];
            int len;
            while ((len = in.read(tmp)) != -1) buf.write(tmp, 0, len);
            in.close();

            String mime = requireContext().getContentResolver().getType(uri);
            String base64 = android.util.Base64
                    .encodeToString(buf.toByteArray(), android.util.Base64.NO_WRAP);
            String data = "data:" + mime + ";base64," + base64;

            apiService.uploadProfileBase64(
                    "Bearer " + token,
                    userId,
                    new ProfilePicBase64Request(data)
            ).enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call,
                                       Response<ResponseBody> resp) {
                    if (resp.isSuccessful()) {
                        showSuccessSnack("Profile picture updated");
                        onSuccess.run();
                    } else {
                        showErrorDialog("Upload Failed", "Code: " + resp.code());
                    }
                }
                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    showErrorDialog("Error", t.getMessage());
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            showErrorDialog("Image Error", "Failed to read selected image");
        }
    }

    // DRY modal pop‑ups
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
    private void showInfoDialog(String title, String msg) {
        Context ctx = requireContext();
        View view = LayoutInflater.from(ctx)
                .inflate(R.layout.dialog_custom_alert, null, false);

        ((TextView) view.findViewById(R.id.tvAlertTitle)).setText(title);
        ((TextView) view.findViewById(R.id.tvAlertMessage)).setText(msg);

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

    private void showSuccessSnack(View anchor, String msg, @Nullable Runnable onDismiss) {
        Snackbar sb = Snackbar.make(anchor, msg, Snackbar.LENGTH_INDEFINITE);
        sb.setDuration(2000); // 2s

        // Style (optional)
        View v = sb.getView();
        if (v.getBackground() instanceof MaterialShapeDrawable) {
            MaterialShapeDrawable bg = (MaterialShapeDrawable) v.getBackground();
            bg.setShapeAppearanceModel(
                    bg.getShapeAppearanceModel().toBuilder()
                            .setAllCornerSizes(24f)
                            .build()
            );
            bg.setTint(ContextCompat.getColor(anchor.getContext(), R.color.blue_default));
        }

        TextView tv = v.findViewById(com.google.android.material.R.id.snackbar_text);
        tv.setTextColor(Color.WHITE);
        tv.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);

        sb.setAnimationMode(Snackbar.ANIMATION_MODE_FADE);

        sb.addCallback(new Snackbar.Callback() {
            @Override public void onDismissed(Snackbar transientBottomBar, int event) {
                if (onDismiss != null) onDismiss.run();
            }
        });

        sb.show();
    }

    //auto-anchor to fragment root
    private void showSuccessSnack(String msg) {
        // make sure fragment view is non-null
        View root = getView() != null ? getView() : requireActivity().findViewById(android.R.id.content);
        showSuccessSnack(root, msg, null);
    }
}
