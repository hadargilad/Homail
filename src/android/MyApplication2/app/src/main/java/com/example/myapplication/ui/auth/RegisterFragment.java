package com.example.myapplication.ui.auth;
import com.example.myapplication.R;

import com.example.myapplication.models.SignupRequest;
import com.example.myapplication.models.SignupResponse;

import android.app.DatePickerDialog;

import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiService;

import java.util.Calendar;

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

        // הכנת email כמו בריאקט
        String email = username + "@homail.com";

        // כאן תבנה את ה-FormData לשליחה לשרת - שימוש ב-MultipartBody או דומה ב-Retrofit (לא מפורט כאן, אפשר לעזור לך בזה בנפרד)
        // אבל פה תראה דוגמה פשוטה לשליחה בלי תמונה

        ApiService apiService = ApiClient.getApiService();

        // דוגמה לשליחה בלי תמונה:
        SignupRequest signupRequest = new SignupRequest(
                firstName, lastName, email, password, dateOfBirth, gender, phoneNumber
        );

        Call<SignupResponse> call = apiService.registerUser(signupRequest);
        call.enqueue(new Callback<SignupResponse>() {
            @Override
            public void onResponse(Call<SignupResponse> call, Response<SignupResponse> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Registration successful!", Toast.LENGTH_SHORT).show();
                    // כאן אפשר לנווט למסך כניסה או לאינבוקס
                } else {
                    Toast.makeText(getContext(), "Registration failed!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<SignupResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
