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

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.myapplication.R;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiService;
import com.example.myapplication.models.CreateEmailRequest;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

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
        subjectEditText    = root.findViewById(R.id.subjectEditText);
        bodyEditText       = root.findViewById(R.id.bodyEditText);
        statusTextView     = root.findViewById(R.id.statusTextView);
        Button sendButton      = root.findViewById(R.id.sendButton);
        Button saveDraftButton = root.findViewById(R.id.saveDraftButton);

        apiService = ApiClient.getApiService();

        SharedPreferences prefs = requireActivity()
                .getSharedPreferences("auth", Context.MODE_PRIVATE);
        token = prefs.getString("jwt_token", null);

        // initialize fields if reply/forward
        Bundle args = getArguments();
        if (args != null) {
            String mode    = args.getString("mode");
            String from    = args.getString("from");
            String subject = args.getString("subject");
            String body    = args.getString("body");

            if ("reply".equals(mode)) {
                recipientsEditText.setText(from != null ? from : "");
                subjectEditText.setText(subject != null ? "Re: " + subject : "");
                bodyEditText.setText(body != null
                        ? "\n\n--- Original Message ---\n" + body
                        : "");
            } else if ("forward".equals(mode)) {
                recipientsEditText.setText("");
                subjectEditText.setText(subject != null ? "FW: " + subject : "");
                bodyEditText.setText(body != null
                        ? "\n\n---------- Forwarded message ----------\nFrom: " + from
                        + "\nSubject: " + subject + "\n\n" + body
                        : "");
            } else {
                // new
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
        String subject    = subjectEditText.getText().toString().trim();
        String body       = bodyEditText.getText().toString().trim();

        if (recipients.isEmpty() || subject.isEmpty() || body.isEmpty()) {
            statusTextView.setText("All fields are required");
            showErrorDialog("Missing Fields", "Please fill in recipients, subject, and body.");
            return;
        }

        CreateEmailRequest request = new CreateEmailRequest(recipients, subject, body, saveAsDraft);
        statusTextView.setText("Sending...");

        apiService.createMessage("Bearer " + token, request)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        if (response.isSuccessful()) {
                            String successMsg = saveAsDraft ? "Saved as draft" : "Email sent!";
                            statusTextView.setText(successMsg);
                            showInfoDialog("Success", successMsg);
                            if (!saveAsDraft && getActivity() != null) {
                                getActivity().getSupportFragmentManager().popBackStack();
                            }
                        } else {
                            String errorBody = "Unable to read error details";
                            try {
                                if (response.errorBody() != null)
                                    errorBody = response.errorBody().string();
                            } catch (Exception e) {
                                Log.e("ComposeFragment", "Error reading errorBody", e);
                            }
                            String failMsg = "Error " + response.code();
                            statusTextView.setText(failMsg);
                            showErrorDialog("Send Failed (HTTP " + response.code() + ")", errorBody);
                            Log.e("ComposeFragment",
                                    "Failed code: " + response.code() + ", body: " + errorBody);
                        }
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        statusTextView.setText("Network error");
                        showErrorDialog("Network Error", t.getMessage());
                        Log.e("ComposeFragment", "Network error", t);
                    }
                });
    }

    // Helper for errors
    private void showErrorDialog(String title, String message) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", (d, w) -> d.dismiss())
                .show();
    }

    // Helper for info
    private void showInfoDialog(String title, String message) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", (d, w) -> d.dismiss())
                .show();
    }
}
