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

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import okhttp3.ResponseBody;

public class ComposeFragment extends Fragment {

    private EditText recipientsEditText;
    private EditText subjectEditText;
    private EditText bodyEditText;
    private TextView statusTextView;
    private Button sendButton, saveDraftButton;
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
        sendButton = root.findViewById(R.id.sendButton);
        saveDraftButton = root.findViewById(R.id.saveDraftButton);

        apiService = ApiClient.getApiService();

        Context context = getActivity();
        if (context != null) {
            SharedPreferences prefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE);
            token = prefs.getString("jwt_token", null);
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

        Call<ResponseBody> call = apiService.createMessage("Bearer " + token, request);
        call.enqueue(new Callback<ResponseBody>() {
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
