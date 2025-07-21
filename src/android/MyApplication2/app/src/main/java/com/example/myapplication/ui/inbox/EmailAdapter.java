package com.example.myapplication.ui.inbox;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;
import java.util.Locale;
import java.util.Calendar;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiService;
import com.example.myapplication.models.Email;
import com.example.myapplication.models.User;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.example.myapplication.utils.JwtUtils;
import android.util.Log;
public class EmailAdapter extends RecyclerView.Adapter<EmailAdapter.EmailViewHolder> {

    private List<Email> emails = new ArrayList<>();
    private OnEmailClickListener listener;
    private String authToken;

    private String draftLabelId;


    private static final String BASE_URL = "http://10.0.2.2:3000";

    public interface OnEmailClickListener {
        void onEmailClick(Email email);
        void onEditDraftClick(Email draftEmail);
    }

    public EmailAdapter(OnEmailClickListener listener, String authToken) {
        this.listener = listener;
        this.authToken = authToken;
    }

    public void setEmails(List<Email> emails) {
        this.emails = emails;
        notifyDataSetChanged();
    }

    public void setDraftLabelId(String draftLabelId) {
        this.draftLabelId = draftLabelId;
    }


    @Override
    public EmailViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_email, parent, false);
        return new EmailViewHolder(v);
    }

    @Override
    public void onBindViewHolder(EmailViewHolder holder, int position) {
        Email email = emails.get(position);




        String userId = JwtUtils.getUserIdFromToken(authToken);
        TextView editDraftText = holder.itemView.findViewById(R.id.editDraftText);
        ImageView editDraftIcon = holder.itemView.findViewById(R.id.editDraftIcon);

        boolean isDraft = email.getLabels() != null &&
                email.getLabels().containsKey(userId) &&
                email.getLabels().get(userId).contains(draftLabelId);

        if (isDraft) {
            editDraftIcon.setVisibility(View.VISIBLE);
            editDraftText.setVisibility(View.VISIBLE);
            Log.d("EmailAdapter", "מציג כפתור טיוטה עבור: " + email.getSubject());
        } else {
            editDraftIcon.setVisibility(View.GONE);
            editDraftText.setVisibility(View.GONE);
        }


        int maxLength = 50;
        int maxLengthBody = 45;

        String senderName = email.getSenderName();
        if (senderName != null && senderName.length() > maxLength) {
            senderName = senderName.substring(0, maxLength) + "...";
        }
        holder.senderText.setText(senderName);

        String subject = email.getSubject();
        if (subject != null && subject.length() > maxLength) {
            subject = subject.substring(0, maxLength) + "...";
        }
        holder.subjectText.setText(subject);

        String body = email.getBody();

        if (body != null) {
            body = body.replace("\r\n", " ").replace("\n", " "); // קודם מסירים ירידות שורה
            if (body.length() > maxLengthBody) {
                body = body.substring(0, maxLengthBody) + "...";
            }
        }
        holder.bodyText.setText(body);

        // תאריך בפורמט הרצוי
        String formattedDate = formatEmailDate(email.getCreatedAt());
        holder.dateText.setText(formattedDate);

        // טען פרטי משתמש עם תמונת פרופיל לפי senderId (כאן שולחים את ה-id)
        loadUserProfile(email.getSender(), holder);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEmailClick(email);
            }
        });

        editDraftIcon.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditDraftClick(email);
            }
        });

    }

    @Override
    public int getItemCount() {
        return emails.size();
    }

    private String formatEmailDate(Date date) {
        if (date == null) return "";

        Calendar emailCal = Calendar.getInstance();
        emailCal.setTime(date);

        Calendar now = Calendar.getInstance();

        boolean sameDay = emailCal.get(Calendar.YEAR) == now.get(Calendar.YEAR)
                && emailCal.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR);

        if (sameDay) {
            // רק שעה לדוגמה: 14:35
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
            return timeFormat.format(date);
        } else {
            // תאריך קצר: 13 jun, 5 jul
            SimpleDateFormat dateFormat = new SimpleDateFormat("d MMM", Locale.getDefault());
            return dateFormat.format(date);
        }
    }

    static class EmailViewHolder extends RecyclerView.ViewHolder {
        TextView senderText, subjectText, bodyText, senderInitialText, dateText;
        ImageView senderProfileImage;

        EmailViewHolder(View itemView) {
            super(itemView);
            senderText = itemView.findViewById(R.id.senderText);
            subjectText = itemView.findViewById(R.id.subjectText);
            bodyText = itemView.findViewById(R.id.bodyText);
            senderInitialText = itemView.findViewById(R.id.senderInitialText);
            senderProfileImage = itemView.findViewById(R.id.senderProfileImage);
            dateText = itemView.findViewById(R.id.dateText); // הוספת ה־dateText
        }
    }

    private void loadUserProfile(String userId, EmailViewHolder holder) {
        ApiService apiService = ApiClient.getApiService();
        String authHeader = "Bearer " + authToken;

        apiService.getUser(authHeader, userId).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();

                    if (user.getProfilePicUrl() != null && !user.getProfilePicUrl().isEmpty()) {
                        holder.senderInitialText.setVisibility(View.GONE);
                        holder.senderProfileImage.setVisibility(View.VISIBLE);

                        String fullImageUrl = BASE_URL + user.getProfilePicUrl();

                        Glide.with(holder.senderProfileImage.getContext())
                                .load(fullImageUrl)
                                .placeholder(R.drawable.circle_background)
                                .error(R.drawable.circle_background)
                                .circleCrop()
                                .into(holder.senderProfileImage);
                    } else {
                        showInitialWithRandomBackground(user, holder);
                    }
                } else {
                    showInitialWithRandomBackground(null, holder);
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                showInitialWithRandomBackground(null, holder);
            }
        });
    }

    private void showInitialWithRandomBackground(User user, EmailViewHolder holder) {
        holder.senderProfileImage.setVisibility(View.GONE);
        holder.senderInitialText.setVisibility(View.VISIBLE);

        char initialChar = '?';
        if (user != null && user.getFirstName() != null && !user.getFirstName().isEmpty()) {
            initialChar = Character.toUpperCase(user.getFirstName().charAt(0));
            holder.senderInitialText.setText(String.valueOf(initialChar));
        } else {
            holder.senderInitialText.setText("?");
        }

        int backgroundRes;
        if (initialChar >= 'A' && initialChar <= 'F') {
            backgroundRes = R.drawable.circle_blue_bg;
        } else if (initialChar >= 'G' && initialChar <= 'L') {
            backgroundRes = R.drawable.circle_red_bg;
        } else if (initialChar >= 'M' && initialChar <= 'R') {
            backgroundRes = R.drawable.circle_green_bg;
        } else if (initialChar >= 'S' && initialChar <= 'Z') {
            backgroundRes = R.drawable.circle_gray_bg;
        } else {
            // תו מיוחד או משהו לא מזוהה – ברירת מחדל
            backgroundRes = R.drawable.circle_gray_bg;
        }

        holder.senderInitialText.setBackgroundResource(backgroundRes);
    }
}
