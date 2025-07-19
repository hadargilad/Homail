package com.example.myapplication.ui.auth;

import androidx.navigation.fragment.NavHostFragment;
import android.content.SharedPreferences;
import android.app.DatePickerDialog;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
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

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Calendar;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterFragment extends Fragment {

    private EditText firstNameEditText, lastNameEditText, usernameEditText,
            passwordEditText, confirmPasswordEditText, dateOfBirthEditText, phoneNumberEditText;
    private Spinner genderSpinner;
    private Button selectProfilePicButton, signupButton;
    private Uri selectedImageUri = null;

    private ActivityResultLauncher<String> pickImageLauncher;

    public RegisterFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_register, container, false);

        firstNameEditText = root.findViewById(R.id.firstNameEditText);
        lastNameEditText = root.findViewById(R.id.lastNameEditText);
        usernameEditText = root.findViewById(R.id.usernameEditText);
        passwordEditText = root.findViewById(R.id.passwordEditText);
        confirmPasswordEditText = root.findViewById(R.id.confirmPasswordEditText);
        dateOfBirthEditText = root.findViewById(R.id.dateOfBirthEditText);
        phoneNumberEditText = root.findViewById(R.id.phoneNumberEditText);
        genderSpinner = root.findViewById(R.id.genderSpinner);
        selectProfilePicButton = root.findViewById(R.id.selectProfilePicButton);
        signupButton = root.findViewById(R.id.signupButton);

        // הגדרת Spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(requireContext(),
                R.array.gender_options, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        genderSpinner.setAdapter(adapter);

        // בחר תאריך לידה עם DatePicker
        dateOfBirthEditText.setOnClickListener(v -> showDatePickerDialog());

        // בחר תמונת פרופיל מהגלריה
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;
                        Toast.makeText(getContext(), "Profile picture selected", Toast.LENGTH_SHORT).show();
                    }
                });

        selectProfilePicButton.setOnClickListener(v -> {
            pickImageLauncher.launch("image/*");
        });

        signupButton.setOnClickListener(v -> {
            handleSignup();
        });

        return root;
    }

    private void showDatePickerDialog() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(requireContext(),
                (view, year1, month1, dayOfMonth) -> {
                    String dateStr = String.format("%04d-%02d-%02d", year1, month1 + 1, dayOfMonth);
                    dateOfBirthEditText.setText(dateStr);
                }, year, month, day);

        datePickerDialog.show();
    }

    private void handleSignup() {
        String firstName = firstNameEditText.getText().toString().trim();
        String lastName = lastNameEditText.getText().toString().trim();
        String username = usernameEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString();
        String confirmPassword = confirmPasswordEditText.getText().toString();
        String dateOfBirth = dateOfBirthEditText.getText().toString();
        String gender = genderSpinner.getSelectedItem().toString();
        String phoneNumber = phoneNumberEditText.getText().toString().trim();

        if (firstName.isEmpty() || username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()
                || dateOfBirth.isEmpty() || gender.equals("Select Gender")) {
            Toast.makeText(getContext(), "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(getContext(), "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        if (username.contains("@")) {
            Toast.makeText(getContext(), "Username should not contain '@'", Toast.LENGTH_SHORT).show();
            return;
        }

        String email = username + "@homail.com";

        ApiService apiService = ApiClient.getApiService();

        // בניית ה-RequestBody לשדות הטקסט
        RequestBody firstNamePart = RequestBody.create(firstName, MultipartBody.FORM);
        RequestBody lastNamePart = RequestBody.create(lastName, MultipartBody.FORM);
        RequestBody emailPart = RequestBody.create(email, MultipartBody.FORM);
        RequestBody passwordPart = RequestBody.create(password, MultipartBody.FORM);
        RequestBody dateOfBirthPart = RequestBody.create(dateOfBirth, MultipartBody.FORM);
        RequestBody genderPart = RequestBody.create(gender, MultipartBody.FORM);
        RequestBody phoneNumberPart = RequestBody.create(phoneNumber, MultipartBody.FORM);

        MultipartBody.Part imagePart = null;
        if (selectedImageUri != null) {
            try {
                InputStream inputStream = requireContext().getContentResolver().openInputStream(selectedImageUri);
                ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();

                int bufferSize = 1024;
                byte[] buffer = new byte[bufferSize];

                int len;
                while ((len = inputStream.read(buffer)) != -1) {
                    byteBuffer.write(buffer, 0, len);
                }
                inputStream.close();

                byte[] imageBytes = byteBuffer.toByteArray();

                RequestBody requestFile = RequestBody.create(imageBytes, MediaType.parse(requireContext().getContentResolver().getType(selectedImageUri)));
                imagePart = MultipartBody.Part.createFormData("profilePic", "profile.jpg", requestFile);
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(getContext(), "Failed to read selected image", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        Call<SignupResponse> call = apiService.signupUser(
                firstNamePart,
                lastNamePart,
                emailPart,
                passwordPart,
                dateOfBirthPart,
                genderPart,
                phoneNumberPart,
                imagePart
        );

        call.enqueue(new Callback<SignupResponse>() {
            @Override
            public void onResponse(Call<SignupResponse> call, Response<SignupResponse> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Registration successful!", Toast.LENGTH_SHORT).show();
                    String token = response.body().getToken();
                    String userId = JwtUtils.getUserIdFromToken(token);
                    SharedPreferences prefs = requireActivity().getSharedPreferences("auth", Context.MODE_PRIVATE);
                    prefs.edit()
                            .putString("jwt_token", token)
                            .putString("userId", userId)
                            .apply();

                    // 2. ניווט ל-Inbox
                    NavController navController = NavHostFragment.findNavController(RegisterFragment.this);

                    NavOptions navOptions = new NavOptions.Builder()
                            .setPopUpTo(R.id.nav_register, true)
                            .setPopUpTo(R.id.nav_login, true)// מוחק את הפרגמנט של הרשמה מה-BackStack
                            .build();

                    navController.navigate(R.id.nav_inbox, null, navOptions);
                } else {
                    try {
                        String errorBody = response.errorBody() != null ? response.errorBody().string() : "No error body";
                        Log.e("RegisterFragment", "Registration failed: " + response.code() + " " + errorBody);
                        Toast.makeText(getContext(), "Registration failed: " + response.code(), Toast.LENGTH_LONG).show();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(Call<SignupResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
