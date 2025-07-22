package com.example.myapplication.ui.inbox;

import okhttp3.ResponseBody;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.myapplication.R;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiService;
import com.example.myapplication.models.CreateEmailRequest;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.shape.MaterialShapeDrawable;
import com.google.android.material.snackbar.Snackbar;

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

        // basic empty check
        if (recipients.isEmpty() || subject.isEmpty() || body.isEmpty()) {
            showErrorDialog("Missing Fields", "Please fill in recipients, subject, and body.");
            return;
        }

        // validate email format (single or comma-separated)
        String[] addrs = recipients.split(",");
        for (String addr : addrs) {
            String email = addr.trim();
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                showErrorDialog("Invalid Email", "Please enter a valid email address: " + email);
                return;
            }
        }

        CreateEmailRequest request = new CreateEmailRequest(recipients, subject, body, saveAsDraft);

        Log.d("ComposeFragment", "JWT Token: " + token);
        Call<ResponseBody> call = apiService.createMessage("Bearer " + token, request);
        Log.d("ComposeFragment", "Sending email to: " + recipients);
        Log.d("ComposeFragment", "Subject: " + subject);
        Log.d("ComposeFragment", "Body: " + body);
        Log.d("ComposeFragment", "Save as draft? " + saveAsDraft);
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    showSuccessSnack(
                            requireView(),
                            saveAsDraft ? "Draft has been saved." : "Email was sent successfully.",
                            () -> {
                                if (getActivity() != null) {
                                    getActivity().getSupportFragmentManager().popBackStack();
                                }
                            }
                    );
                } else {
                    statusTextView.setText("Error sending email");
                    showErrorDialog("Error", "Server returned error: " + response.code());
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

    //Helper for success message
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

    // Helper for info with optional Runnable
    private void showInfoDialog(String title, String message, Runnable onOk) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", (d, w) -> {
                    d.dismiss();
                    if (onOk != null) onOk.run();
                })
                .show();
    }

    // Overload for simple info dialog without action
    private void showInfoDialog(String title, String message) {
        showInfoDialog(title, message, null);
    }
}
