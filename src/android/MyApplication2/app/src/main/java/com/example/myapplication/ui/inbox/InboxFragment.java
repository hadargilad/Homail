package com.example.myapplication.ui.inbox;
import com.example.myapplication.R;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.viewmodels.InboxViewModel;

public class InboxFragment extends Fragment {
    private InboxViewModel viewModel;
    private RecyclerView recyclerView;
    private EmailAdapter adapter;

    @SuppressLint("MissingInflatedId")
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_inbox, container, false);

        recyclerView = root.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new EmailAdapter();
        recyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(InboxViewModel.class);

        SharedPreferences prefs = requireActivity().getSharedPreferences("auth", Context.MODE_PRIVATE);
        String token = prefs.getString("jwt_token", null);
        if (token != null) {
            viewModel.fetchEmails(token);
        }

        viewModel.getEmails().observe(getViewLifecycleOwner(), emails -> {
            if (emails != null) {
                adapter.setEmails(emails);
            }
        });

        return root;
    }
}
