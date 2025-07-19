package com.example.myapplication.ui.inbox;

import android.content.SharedPreferences;
import android.os.Bundle;
import java.text.SimpleDateFormat;
import androidx.navigation.Navigation;

import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import android.widget.Button;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiService;
import com.example.myapplication.models.User;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EmailDetailFragment extends Fragment {

    private TextView senderName;
    private TextView senderEmail;
    private TextView subject;
    private TextView emailDate;
    private TextView body;
    private ImageView senderProfilePic;
    private TextView senderInitialText;

    // כתובת הבסיס של השרת שלך (שנה לפי הכתובת שלך)
    private static final String BASE_URL = "http://10.0.2.2:3000";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_email_detail, container, false);

        senderName = view.findViewById(R.id.senderName);
        senderEmail = view.findViewById(R.id.senderEmail);
        subject = view.findViewById(R.id.subject);
        body = view.findViewById(R.id.body);
        emailDate = view.findViewById(R.id.emailDate);
        senderProfilePic = view.findViewById(R.id.senderProfilePic);
        senderInitialText = view.findViewById(R.id.senderInitialText);

        Button replyButton = view.findViewById(R.id.replyButton);
        Button forwardButton = view.findViewById(R.id.forwardButton);


        replyButton.setOnClickListener(v -> {
            Bundle bundle = buildBundle("reply");
            Navigation.findNavController(requireView()).navigate(R.id.action_emailDetail_to_compose, bundle);
        });

        forwardButton.setOnClickListener(v -> {
            Bundle bundle = buildBundle("forward");
            Navigation.findNavController(requireView()).navigate(R.id.action_emailDetail_to_compose, bundle);
        });


        if (getArguments() != null) {
            subject.setText(getArguments().getString("subject", "No Subject"));
            body.setText(getArguments().getString("body", "No Content"));

            String dateStr = getArguments().getString("date", null);
            if (dateStr != null) {
                emailDate.setText(formatDate(dateStr));
            }

            String senderId = getArguments().getString("senderId", null);
            if (senderId != null) {
                fetchSenderDetails(senderId);
            } else {
                senderName.setText(getArguments().getString("senderName", "No Name"));
                senderEmail.setText(getArguments().getString("senderEmail", "No Email"));
            }
        }

        return view;
    }

    private String formatDate(String isoDateString) {
        try {
            SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault());
            isoFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

            Date date = isoFormat.parse(isoDateString);
            if (date == null) return "";

            SimpleDateFormat displayFormat = new SimpleDateFormat("dd/MM/yyyy, HH:mm", Locale.getDefault());
            displayFormat.setTimeZone(TimeZone.getDefault());

            return displayFormat.format(date);
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    private void fetchSenderDetails(String senderId) {
        SharedPreferences prefs = requireActivity().getSharedPreferences("auth", getContext().MODE_PRIVATE);
        String token = prefs.getString("jwt_token", null);
        if (token == null) {
            return;
        }

        ApiService apiService = ApiClient.getApiService();
        String authHeader = "Bearer " + token;

        apiService.getUser(authHeader, senderId).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();


                    senderName.setText(user.getFirstName() + " " + user.getLastName());
                    senderEmail.setText(user.getEmail());

                    if (user.getProfilePicUrl() != null && !user.getProfilePicUrl().isEmpty()) {
                        senderInitialText.setVisibility(View.GONE);
                        senderProfilePic.setVisibility(View.VISIBLE);

                        // בונים URL מלא לטעינת התמונה
                        String fullImageUrl = BASE_URL + user.getProfilePicUrl();

                        Glide.with(requireContext())
                                .load(fullImageUrl)
                                .placeholder(R.drawable.circle_gray_bg)
                                .error(R.drawable.circle_gray_bg)
                                .circleCrop()
                                .into(senderProfilePic);
                    } else {
                        // אין תמונה - מציגים את האות הראשונה
                        senderProfilePic.setVisibility(View.GONE);
                        senderInitialText.setVisibility(View.VISIBLE);

                        String firstName = user.getFirstName();
                        if (firstName != null && !firstName.isEmpty()) {
                            senderInitialText.setText(firstName.substring(0, 1).toUpperCase());
                        } else {
                            senderInitialText.setText("?");
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                senderName.setText("Unknown Sender");
                senderEmail.setText("");
                senderProfilePic.setVisibility(View.GONE);
                senderInitialText.setVisibility(View.VISIBLE);
                senderInitialText.setText("?");
            }
        });
    }

    private Bundle buildBundle(String mode) {
        Bundle bundle = new Bundle();

        String sender = senderEmail.getText().toString();
        String subjectText = subject.getText().toString();
        String bodyText = body.getText().toString();

        bundle.putString("mode", mode);
        bundle.putString("from", sender);
        bundle.putString("subject", subjectText);
        bundle.putString("body", bodyText);

        return bundle;
    }

}
