package com.example.myapplication.ui.inbox;
import com.example.myapplication.R;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.models.Email;

import java.util.ArrayList;
import java.util.List;

public class EmailAdapter extends RecyclerView.Adapter<EmailAdapter.EmailViewHolder> {
    private List<Email> emails = new ArrayList<>();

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
