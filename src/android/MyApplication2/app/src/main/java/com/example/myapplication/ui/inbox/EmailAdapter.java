package com.example.myapplication.ui.inbox;

import com.example.myapplication.R;
import com.example.myapplication.models.Email;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class EmailAdapter extends RecyclerView.Adapter<EmailAdapter.EmailViewHolder> {
    private List<Email> emails = new ArrayList<>();

    // Listener ללחיצה
    public interface OnEmailClickListener {
        void onEmailClick(Email email);
    }

    private OnEmailClickListener listener;

    public EmailAdapter(OnEmailClickListener listener) {
        this.listener = listener;
    }

    public void setEmails(List<Email> emails) {
        this.emails = emails;
        notifyDataSetChanged();
    }

    @Override
    public EmailViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_email, parent, false);
        return new EmailViewHolder(v);
    }

    @Override
    public void onBindViewHolder(EmailViewHolder holder, int position) {
        Email email = emails.get(position);
        holder.subjectText.setText(email.getSubject());
        holder.senderText.setText(email.getSenderName());

        // מאזין ללחיצה
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEmailClick(email);
            }
        });
    }

    @Override
    public int getItemCount() {
        return emails.size();
    }

    static class EmailViewHolder extends RecyclerView.ViewHolder {
        TextView subjectText, senderText;

        EmailViewHolder(View itemView) {
            super(itemView);
            subjectText = itemView.findViewById(R.id.subjectText);
            senderText = itemView.findViewById(R.id.senderText);
        }
    }
}
