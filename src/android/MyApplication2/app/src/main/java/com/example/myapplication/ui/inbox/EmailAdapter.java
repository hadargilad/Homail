package com.example.myapplication.ui.inbox;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiService;
import com.example.myapplication.models.Email;
import com.example.myapplication.models.Label;
import com.example.myapplication.models.LabelRequest;
import com.example.myapplication.models.User;
import com.example.myapplication.utils.JwtUtils;

import java.text.SimpleDateFormat;
import java.util.*;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.example.myapplication.utils.JwtUtils;
import android.util.Log;
public class EmailAdapter extends RecyclerView.Adapter<EmailAdapter.EmailViewHolder> {

    private List<Email> emails = new ArrayList<>();
    private OnEmailClickListener listener;
    private String authToken;
    private String starredLabelId;
    private final ApiService apiService = ApiClient.getApiService();

    private String draftLabelId;


    private static final String BASE_URL = "http://10.0.2.2:3000";

    public interface OnEmailClickListener {
        void onEmailClick(Email email);
        void onEditDraftClick(Email draftEmail);
    }

    public EmailAdapter(OnEmailClickListener listener, String authToken) {
        this.listener = listener;
        this.authToken = authToken;
        fetchStarredLabelId();
    }

    public void setEmails(List<Email> emails) {
        this.emails = emails;
        notifyDataSetChanged();
    }


    public void setDraftLabelId(String draftLabelId) {
        this.draftLabelId = draftLabelId;
    }


    private void fetchStarredLabelId() {
        String authHeader = "Bearer " + authToken;
        apiService.getAllLabels(authHeader).enqueue(new Callback<List<Label>>() {
            @Override
            public void onResponse(Call<List<Label>> call, Response<List<Label>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (Label label : response.body()) {
                        if ("starred".equalsIgnoreCase(label.getName())) {
                            starredLabelId = label.getId();
                            break;
                        }
                    }
                    notifyDataSetChanged();  // רענון אחרי קבלת starredLabelId
                }
            }

            @Override
            public void onFailure(Call<List<Label>> call, Throwable t) {
            }
        });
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

        holder.senderText.setText(trimText(email.getSenderName(), 50));
        holder.subjectText.setText(trimText(email.getSubject(), 50));
        holder.bodyText.setText(trimText(cleanBody(email.getBody()), 45));
        holder.dateText.setText(formatEmailDate(email.getCreatedAt()));


        loadUserProfile(email.getSender(), holder);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onEmailClick(email);
        });

        // בדיקת כוכב בזמן אמת מתוך המפה וה-userId
        boolean isStarred = false;
        Map<String, List<String>> labelsMap = email.getLabels();
        if (labelsMap != null && userId != null && starredLabelId != null) {
            List<String> userLabels = labelsMap.get(userId);
            if (userLabels != null) {
                isStarred = userLabels.contains(starredLabelId);
            }
        }

        holder.starIcon.setImageResource(isStarred ?
                R.drawable.star_filled_yellow : R.drawable.baseline_star_outline_24);

        holder.starIcon.setOnClickListener(v -> {
            // בעת לחיצה, בודקים שוב את המצב המעודכן ומבצעים toggle
            String uid = JwtUtils.getUserIdFromToken(authToken);
            boolean currentlyStarred = false;
            if (email.getLabels() != null && uid != null && starredLabelId != null) {
                List<String> labelsForUser = email.getLabels().get(uid);
                if (labelsForUser != null) {
                    currentlyStarred = labelsForUser.contains(starredLabelId);
                }
            }
            toggleStar(email, currentlyStarred);
        });

        editDraftIcon.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditDraftClick(email);
            }
        });
        editDraftText.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditDraftClick(email);
            }
        });

    }

    private void toggleStar(Email email, boolean isStarred) {
        String authHeader = "Bearer " + authToken;
        String emailId = email.getId();
        if (starredLabelId == null || emailId == null) return;

        if (authToken == null) return;
        String userId = JwtUtils.getUserIdFromToken(authToken);
        if (userId == null) return;

        if (isStarred) {
            LabelRequest starRequest = new LabelRequest(starredLabelId);
            apiService.removeLabelFromMail(authHeader, emailId, starRequest)
                    .enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            if (response.isSuccessful()) {
                                Map<String, List<String>> labelsMap = email.getLabels();
                                if (labelsMap != null) {
                                    List<String> userLabels = labelsMap.get(userId);
                                    if (userLabels != null) {
                                        userLabels.remove(starredLabelId);
                                        if (userLabels.isEmpty()) {
                                            labelsMap.remove(userId);
                                        } else {
                                            labelsMap.put(userId, userLabels);
                                        }
                                    }
                                }
                                notifyDataSetChanged();
                            }
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {}
                    });
        } else {
            LabelRequest starRequest = new LabelRequest(starredLabelId);
            apiService.addLabelToMail(authHeader, emailId, starRequest)
                    .enqueue(new Callback<>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            if (response.isSuccessful()) {
                                Map<String, List<String>> labelsMap = email.getLabels();
                                if (labelsMap != null) {
                                    List<String> userLabels = labelsMap.get(userId);
                                    if (userLabels == null) {
                                        userLabels = new ArrayList<>();
                                    }
                                    if (!userLabels.contains(starredLabelId)) {
                                        userLabels.add(starredLabelId);
                                    }
                                    labelsMap.put(userId, userLabels);
                                }
                                notifyDataSetChanged();
                            }
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {}
                    });
        }
    }

    @Override
    public int getItemCount() {
        return emails.size();
    }

    private String cleanBody(String body) {
        return (body == null) ? "" : body.replace("\r\n", " ").replace("\n", " ");
    }

    private String trimText(String text, int max) {
        return (text != null && text.length() > max) ? text.substring(0, max) + "..." : text;
    }

    private String formatEmailDate(Date date) {
        if (date == null) return "";
        Calendar emailCal = Calendar.getInstance();
        emailCal.setTime(date);
        Calendar now = Calendar.getInstance();

        boolean sameDay = emailCal.get(Calendar.YEAR) == now.get(Calendar.YEAR)
                && emailCal.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR);

        SimpleDateFormat sdf = sameDay ?
                new SimpleDateFormat("HH:mm", Locale.getDefault()) :
                new SimpleDateFormat("d MMM", Locale.getDefault());

        return sdf.format(date);
    }

    private void loadUserProfile(String userId, EmailViewHolder holder) {
        String authHeader = "Bearer " + authToken;
        apiService.getUser(authHeader, userId).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();
                    if (user.getProfilePicUrl() != null && !user.getProfilePicUrl().isEmpty()) {
                        holder.senderInitialText.setVisibility(View.GONE);
                        holder.senderProfileImage.setVisibility(View.VISIBLE);
                        Glide.with(holder.senderProfileImage.getContext())
                                .load(BASE_URL + user.getProfilePicUrl())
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
        }
        holder.senderInitialText.setText(String.valueOf(initialChar));

        int backgroundRes = R.drawable.circle_gray_bg;
        if (initialChar >= 'A' && initialChar <= 'F') backgroundRes = R.drawable.circle_blue_bg;
        else if (initialChar >= 'G' && initialChar <= 'L') backgroundRes = R.drawable.circle_red_bg;
        else if (initialChar >= 'M' && initialChar <= 'R') backgroundRes = R.drawable.circle_green_bg;
        else if (initialChar >= 'S' && initialChar <= 'Z') backgroundRes = R.drawable.circle_gray_bg;

        holder.senderInitialText.setBackgroundResource(backgroundRes);
    }

    static class EmailViewHolder extends RecyclerView.ViewHolder {
        TextView senderText, subjectText, bodyText, senderInitialText, dateText;
        ImageView senderProfileImage, starIcon;

        EmailViewHolder(View itemView) {
            super(itemView);
            senderText = itemView.findViewById(R.id.senderText);
            subjectText = itemView.findViewById(R.id.subjectText);
            bodyText = itemView.findViewById(R.id.bodyText);
            senderInitialText = itemView.findViewById(R.id.senderInitialText);
            senderProfileImage = itemView.findViewById(R.id.senderProfileImage);
            dateText = itemView.findViewById(R.id.dateText);
            starIcon = itemView.findViewById(R.id.starIcon);
        }
    }
}
