package com.example.myapplication.ui.auth;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.navigation.fragment.NavHostFragment;
import android.content.SharedPreferences;
import android.app.DatePickerDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.Spanned;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;

import android.content.Context;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;

import com.example.myapplication.R;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiService;
import com.example.myapplication.models.SignupResponse;
import com.example.myapplication.utils.JwtUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.shape.MaterialShapeDrawable;
import com.google.android.material.snackbar.Snackbar;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Calendar;
import java.util.regex.Pattern;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import androidx.core.text.HtmlCompat;

public class RegisterFragment extends Fragment {

    private EditText firstNameEditText, lastNameEditText, usernameEditText,
            passwordEditText, confirmPasswordEditText, dateOfBirthEditText, phoneNumberEditText;
    private Spinner genderSpinner;
    private Button selectProfilePicButton, signupButton;
    private Uri selectedImageUri = null;
    private ActivityResultLauncher<String> pickImageLauncher;

    // password must be at least 8 chars, include letter & number
    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,}");

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_register, container, false);

        firstNameEditText       = root.findViewById(R.id.firstNameEditText);
        lastNameEditText        = root.findViewById(R.id.lastNameEditText);
        usernameEditText        = root.findViewById(R.id.usernameEditText);
        passwordEditText        = root.findViewById(R.id.passwordEditText);
        confirmPasswordEditText = root.findViewById(R.id.confirmPasswordEditText);
        dateOfBirthEditText     = root.findViewById(R.id.dateOfBirthEditText);
        phoneNumberEditText     = root.findViewById(R.id.phoneNumberEditText);
        genderSpinner           = root.findViewById(R.id.genderSpinner);
        selectProfilePicButton  = root.findViewById(R.id.selectProfilePicButton);
        signupButton            = root.findViewById(R.id.signupButton);

        // Spinner setup
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                requireContext(),
                R.array.gender_options,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        genderSpinner.setAdapter(adapter);

        // DatePicker
        dateOfBirthEditText.setOnClickListener(v -> showDatePickerDialog());

        // Image picker
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;
                        showSuccessSnack("Profile picture selected successfully.");
                    }
                }
        );
        selectProfilePicButton.setOnClickListener(v ->
                pickImageLauncher.launch("image/*")
        );

        // Signup button
        signupButton.setOnClickListener(v -> handleSignup());

        return root;
    }

    private void showDatePickerDialog() {
        final Calendar calendar = Calendar.getInstance(); // היום

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    String dateStr = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    dateOfBirthEditText.setText(dateStr);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );


        datePickerDialog.getDatePicker().setMaxDate(calendar.getTimeInMillis());

        datePickerDialog.show();
    }


    private void handleSignup() {
        String firstName       = firstNameEditText.getText().toString().trim();
        String lastName        = lastNameEditText.getText().toString().trim();
        String username        = usernameEditText.getText().toString().trim();
        String password        = passwordEditText.getText().toString();
        String confirmPassword = confirmPasswordEditText.getText().toString();
        String dateOfBirth     = dateOfBirthEditText.getText().toString();
        String gender          = genderSpinner.getSelectedItem().toString();
        String phoneNumber     = phoneNumberEditText.getText().toString().trim();

        // Basic required fields
        if (firstName.isEmpty() || username.isEmpty()
                || password.isEmpty() || confirmPassword.isEmpty()
                || dateOfBirth.isEmpty() || gender.equals("Select Gender")) {
            showErrorDialog("Missing Fields", "Please fill all required fields.");
            return;
        }

        // Password >=8 chars, letter + number
        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            showErrorDialog(
                    "Weak Password",
                    "Password must be at least 8 characters and include at least one letter and one number."
            );
            return;
        }

        // No '@' in password
        if (password.contains("@")) {
            showErrorDialog(
                    "Invalid Password",
                    "Password cannot contain the '@' character."
            );
            return;
        }

        // Passwords match
        if (!password.equals(confirmPassword)) {
            showErrorDialog("Password Mismatch", "Passwords do not match.");
            return;
        }

        // Username no '@'
        if (username.contains("@")) {
            showErrorDialog("Invalid Username", "Username should not contain '@'.");
            return;
        }

        // Build email
        String email = username + "@homail.com";
        ApiService apiService = ApiClient.getApiService();

        // Build multipart form data
        RequestBody firstNamePart = RequestBody.create(firstName, MultipartBody.FORM);
        RequestBody lastNamePart  = RequestBody.create(lastName,  MultipartBody.FORM);
        RequestBody emailPart     = RequestBody.create(email,     MultipartBody.FORM);
        RequestBody passwordPart  = RequestBody.create(password,  MultipartBody.FORM);
        RequestBody dobPart       = RequestBody.create(dateOfBirth,MultipartBody.FORM);
        RequestBody genderPart    = RequestBody.create(gender,    MultipartBody.FORM);
        RequestBody phonePart     = RequestBody.create(phoneNumber,MultipartBody.FORM);

        MultipartBody.Part imagePart = null;
        if (selectedImageUri != null) {
            try {
                InputStream inputStream = requireContext()
                        .getContentResolver()
                        .openInputStream(selectedImageUri);
                ByteArrayOutputStream buf = new ByteArrayOutputStream();
                byte[] tmp = new byte[1024];
                int len;
                while ((len = inputStream.read(tmp)) != -1) {
                    buf.write(tmp, 0, len);
                }
                inputStream.close();
                byte[] imageBytes = buf.toByteArray();
                RequestBody reqFile = RequestBody.create(
                        imageBytes,
                        MediaType.parse(requireContext().getContentResolver().getType(selectedImageUri))
                );
                imagePart = MultipartBody.Part.createFormData(
                        "profilePic", "profile.jpg", reqFile
                );
            } catch (Exception e) {
                e.printStackTrace();
                showErrorDialog("Image Error", "Failed to read selected profile picture.");
                return;
            }
        }

        // Call API
        Call<SignupResponse> call = apiService.signupUser(
                firstNamePart, lastNamePart, emailPart,
                passwordPart, dobPart, genderPart,
                phonePart, imagePart
        );
        call.enqueue(new Callback<SignupResponse>() {
            @Override
            public void onResponse(Call<SignupResponse> call, Response<SignupResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String token = response.body().getToken();
                    String userId = JwtUtils.getUserIdFromToken(token);
                    SharedPreferences prefs = requireActivity()
                            .getSharedPreferences("auth", Context.MODE_PRIVATE);
                    prefs.edit()
                            .putString("jwt_token", token)
                            .putString("userId", userId)
                            .apply();

                    String email = username + "@homail.com";
                    String welcomeMsg = "Welcome to Homail!<br>Your new email is <b>" + email + "</b>";

                    showSuccessDialog("Registration Successful", welcomeMsg, () -> {
                        NavController navController = NavHostFragment
                                .findNavController(RegisterFragment.this);
                        NavOptions navOptions = new NavOptions.Builder()
                                .setPopUpTo(R.id.nav_register, true)
                                .setPopUpTo(R.id.nav_login, true)
                                .build();
                        navController.navigate(R.id.nav_inbox, null, navOptions);
                    });



                } else if (response.code() == 409) {
                    // username already exists
                    showErrorDialog(
                            "Username Taken",
                            "That username is already in use. Please choose another."
                    );

                } else {
                    // generic fallback
                    showErrorDialog(
                            "Registration Failed",
                            "Something went wrong. Please try again."
                    );
                }
            }

            @Override
            public void onFailure(Call<SignupResponse> call, Throwable t) {
                showErrorDialog("Network Error", "Could not connect to server:\n" + t.getMessage());
                t.printStackTrace();
            }
        });
    }

    // Helper for error pop‑ups
    private void showErrorDialog(String title, String message) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .show();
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

    //no Runnable
    private void showSuccessSnack(View anchor, String msg) {
        showSuccessSnack(anchor, msg, null);
    }

    //auto-anchor to fragment root
    private void showSuccessSnack(String msg) {
        // make sure fragment view is non-null
        View root = getView() != null ? getView() : requireActivity().findViewById(android.R.id.content);
        showSuccessSnack(root, msg, null);
    }

    private void showSuccessDialog(String title, String message, @Nullable Runnable onDismiss) {
        Context ctx = requireContext();
        View view = LayoutInflater.from(ctx)
                .inflate(R.layout.dialog_custom_alert, null, false);

        TextView titleView = view.findViewById(R.id.tvAlertTitle);
        TextView messageView = view.findViewById(R.id.tvAlertMessage);
        View okButton = view.findViewById(R.id.btnAlertOk);

        titleView.setText(title);


        Spanned styledMessage = HtmlCompat.fromHtml(message, HtmlCompat.FROM_HTML_MODE_LEGACY);
        messageView.setText(styledMessage);

        AlertDialog dialog = new MaterialAlertDialogBuilder(ctx)
                .setView(view)
                .create();

        if (okButton != null) {
            okButton.setOnClickListener(v -> {
                dialog.dismiss();
                if (onDismiss != null) onDismiss.run();
            });
        }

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
