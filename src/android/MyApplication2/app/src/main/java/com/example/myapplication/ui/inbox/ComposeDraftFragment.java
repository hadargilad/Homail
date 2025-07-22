package com.example.myapplication.ui.inbox;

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
import org.json.JSONObject;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.myapplication.R;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiService;
import com.example.myapplication.models.Email;
import com.example.myapplication.models.LabelUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ComposeDraftFragment extends Fragment {
    private EditText recipientsEditText, subjectEditText, bodyEditText;
    private TextView statusTextView;
    private ApiService apiService;
    private String token;
    private String draftId = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d("ComposeDraftFragment", "Arguments = " + getArguments());
        View root = inflater.inflate(R.layout.fragment_compose_draft, container, false);

        recipientsEditText = root.findViewById(R.id.recipientsEditText);
        subjectEditText = root.findViewById(R.id.subjectEditText);
        bodyEditText = root.findViewById(R.id.bodyEditText);
        statusTextView = root.findViewById(R.id.statusTextView);
        Button updateButton = root.findViewById(R.id.saveDraftButton);
        Button sendButton = root.findViewById(R.id.sendButton);

        apiService = ApiClient.getApiService();
        SharedPreferences prefs = requireActivity().getSharedPreferences("auth", Context.MODE_PRIVATE);
        token = prefs.getString("jwt_token", null);

        Bundle args = getArguments();
        if (args != null && args.containsKey("emailId")) {
            draftId = args.getString("emailId");

            String subject = args.getString("subject", "");
            String body = args.getString("body", "");
            List<String> recipientIds = args.getStringArrayList("recipientIds");


            subjectEditText.setText(subject);
            bodyEditText.setText(body);

            if (recipientIds != null) {
                LabelUtils.fetchEmailsByUserIds(getContext(), recipientIds, emails -> {
                    recipientsEditText.setText(String.join(", ", emails));
                });
            }
        }

        updateButton.setOnClickListener(v -> updateDraft(true));
        sendButton.setOnClickListener(v -> updateDraft(false));

        return root;
    }

    private void updateDraft(boolean saveAsDraft) {

        Log.d("ComposeDraftFragment", "Draft ID = " + draftId);
        String recipientsStr = recipientsEditText.getText().toString().trim();
        String subject = subjectEditText.getText().toString().trim();
        String body = bodyEditText.getText().toString().trim();

        if (recipientsStr.isEmpty() || subject.isEmpty() || body.isEmpty()) {
            statusTextView.setText("All fields are required");
            return;
        }

        String recipients = recipientsStr.replace(",", " ").replaceAll("\\s+", " ").trim();  // מפריד ברווחים
        Map<String, Object> requestData = new HashMap<>();
        requestData.put("subject", subject);
        requestData.put("body", body);
        requestData.put("recipients", recipients);



        Log.d("ComposeDraftFragment", "Updating draft:");
        Log.d("ComposeDraftFragment", "Recipients = " + recipients);
        Log.d("ComposeDraftFragment", "Subject = " + subject);
        Log.d("ComposeDraftFragment", "Body = " + body);
        Log.d("ComposeDraftFragment", "SaveAsDraft = " + saveAsDraft);
        Log.d("ComposeDraftFragment", "Draft ID = " + draftId);

        Callback<Void> callback = new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    String title = saveAsDraft ? "Draft Saved" : "Sent";
                    String message = saveAsDraft ? "Your draft has been saved." : "Your email was sent successfully.";

                    new MaterialAlertDialogBuilder(requireContext())
                            .setTitle(title)
                            .setMessage(message)
                            .setPositiveButton("OK", (dialog, which) -> {
                                dialog.dismiss();
                                requireActivity().getSupportFragmentManager().popBackStack();
                            })
                            .show();
                }
                else {
                    String errorMsg = "Update failed: " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            errorMsg += "\n" + response.errorBody().string();
                        }
                    } catch (IOException e) {
                        errorMsg += "\nFailed to read error body";
                    }
                    statusTextView.setText(errorMsg);
                    Log.e("ComposeDraftFragment", errorMsg);
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                statusTextView.setText("Network error: " + t.getMessage());
            }
        };
        Log.d("ComposeDraftFragment", "JSON request = " + new JSONObject(requestData).toString());
        if (saveAsDraft) {
            apiService.updateDraftRaw("Bearer " + token, draftId, requestData).enqueue(callback);
        } else {
            apiService.sendDraft("Bearer " + token, draftId, requestData).enqueue(callback);
        }


    }
}

