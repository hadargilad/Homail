package com.example.myapplication.ui.inbox;

import okhttp3.ResponseBody;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.myapplication.R;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiService;
import com.example.myapplication.models.CreateEmailRequest;

import java.util.Collections;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ComposeFragment extends Fragment {

    private EditText recipientsEditText;
    private EditText subjectEditText;
    private EditText bodyEditText;
    private TextView statusTextView;
    private ApiService apiService;
    private String token;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.activity_compose, container, false);

        recipientsEditText = root.findViewById(R.id.recipientsEditText);
        subjectEditText = root.findViewById(R.id.subjectEditText);
        bodyEditText = root.findViewById(R.id.bodyEditText);
        statusTextView = root.findViewById(R.id.statusTextView);
        Button sendButton = root.findViewById(R.id.sendButton);
        Button saveDraftButton = root.findViewById(R.id.saveDraftButton);

        apiService = ApiClient.getApiService();

        Context context = getActivity();
        if (context != null) {
            SharedPreferences prefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE);
            token = prefs.getString("jwt_token", null);
        }

        // קבלת הפרמטרים מה־Bundle
        Bundle args = getArguments();
        if (args != null) {
            String mode = args.getString("mode"); // "reply" / "forward" / null
            String from = args.getString("from");
            String subject = args.getString("subject");
            String body = args.getString("body");

            if ("reply".equals(mode)) {
                recipientsEditText.setText(from != null ? from : "");
                subjectEditText.setText(subject != null ? "Re: " + subject : "");
                bodyEditText.setText(body != null ? "\n\n--- Original Message ---\n" + body : "");
            } else if ("forward".equals(mode)) {
                recipientsEditText.setText("");
                subjectEditText.setText(subject != null ? "FW: " + subject : "");
                bodyEditText.setText(body != null
                        ? "\n\n---------- Forwarded message ----------\nFrom: " + from + "\nSubject: " + subject + "\n\n" + body
                        : "");
            } else {
                // מצב חדש - ריק
                recipientsEditText.setText("");
                subjectEditText.setText("");
                bodyEditText.setText("");
            }
        }

        sendButton.setOnClickListener(v -> sendEmail(false));
        saveDraftButton.setOnClickListener(v -> sendEmail(true));

        return root;
    }

    private void sendEmail(boolean saveAsDraft) {
        String recipients = recipientsEditText.getText().toString().trim();
        String subject = subjectEditText.getText().toString().trim();
        String body = bodyEditText.getText().toString().trim();

        if (recipients.isEmpty() || subject.isEmpty() || body.isEmpty()) {
            statusTextView.setText("All fields are required");
            return;
        }

        CreateEmailRequest request = new CreateEmailRequest(recipients, subject, body, saveAsDraft);

        statusTextView.setText("Sending...");
        Log.d("ComposeFragment", "JWT Token: " + token);
        Call<ResponseBody> call = apiService.createMessage("Bearer " + token, request);
        Log.d("ComposeFragment", "Sending email to: " + recipients);
        Log.d("ComposeFragment", "Subject: " + subject);
        Log.d("ComposeFragment", "Body: " + body);
        Log.d("ComposeFragment", "Save as draft? " + saveAsDraft);
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    statusTextView.setText(saveAsDraft ? "Saved as draft" : "Email sent!");
                    Toast.makeText(getActivity(), saveAsDraft ? "Saved as draft" : "Email sent!", Toast.LENGTH_LONG).show();
                    if (!saveAsDraft && getActivity() != null) {
                        getActivity().getSupportFragmentManager().popBackStack();
                    }
                } else {
                    String errorBody = "";
                    try {
                        if (response.errorBody() != null)
                            errorBody = response.errorBody().string();
                    } catch (Exception e) {
                        errorBody = "Error reading error body";
                    }

                    statusTextView.setText("Failed: " + response.code());
                    Toast.makeText(getActivity(), "Error " + response.code() + ": " + errorBody, Toast.LENGTH_LONG).show();
                    Log.e("ComposeFragment", "Failed response code: " + response.code() + ", error body: " + errorBody);
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                statusTextView.setText("Network error");
                Toast.makeText(getActivity(), "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                Log.e("ComposeFragment", "Network error", t);
            }
        });
    }
}