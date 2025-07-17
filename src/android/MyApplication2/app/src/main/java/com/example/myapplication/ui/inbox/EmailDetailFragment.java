package com.example.myapplication.ui.inbox;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.myapplication.R;

public class EmailDetailFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_email_detail, container, false);

        TextView senderName = view.findViewById(R.id.senderName);
        TextView senderEmail = view.findViewById(R.id.senderEmail);
        TextView subject = view.findViewById(R.id.subject);
        TextView body = view.findViewById(R.id.body);

        if (getArguments() != null) {
            senderName.setText(getArguments().getString("senderName", "No Name"));
            senderEmail.setText(getArguments().getString("senderEmail", "No Email"));
            subject.setText(getArguments().getString("subject", "No Subject"));
            body.setText(getArguments().getString("body", "No Content"));
        }

        return view;
    }
}
