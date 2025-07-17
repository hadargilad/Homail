package com.example.myapplication.ui.inbox;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.SearchView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiService;
import com.example.myapplication.models.Email;
import com.example.myapplication.viewmodels.InboxViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InboxFragment extends Fragment implements EmailAdapter.OnEmailClickListener {

    private InboxViewModel viewModel;
    private RecyclerView recyclerView;
    private EmailAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_inbox, container, false);

        SearchView searchView = root.findViewById(R.id.searchView);

        recyclerView = root.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new EmailAdapter(this);
        recyclerView.setAdapter(adapter);

        DividerItemDecoration divider = new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL);
        Drawable customDivider = ContextCompat.getDrawable(requireContext(), R.drawable.divider);
        if (customDivider != null) {
            divider.setDrawable(customDivider);
            recyclerView.addItemDecoration(divider);
        }

        FloatingActionButton fab = root.findViewById(R.id.fab);
        fab.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(requireView());
            navController.navigate(R.id.action_inbox_to_compose);
        });

        FloatingActionButton settingsBtn = root.findViewById(R.id.settingsButton);
        settingsBtn.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(requireView());
            navController.navigate(R.id.settingsFragment);
        });

        viewModel = new ViewModelProvider(this).get(InboxViewModel.class);

        SharedPreferences prefs = requireActivity().getSharedPreferences("auth", Context.MODE_PRIVATE);
        String token = prefs.getString("jwt_token", null);

        ApiService apiService = ApiClient.getApiService();

        if (token != null) {
            viewModel.fetchEmails(token);
        }

        viewModel.getEmails().observe(getViewLifecycleOwner(), emails -> {
            if (emails != null) {
                adapter.setEmails(emails);
            }
        });

        // מאזין לחיפוש חי בתיבת החיפוש
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                performSearch(query, token, apiService);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText.length() >= 3) {
                    performSearch(newText, token, apiService);
                } else if (newText.length() == 0) {
                    // טען את כל המיילים אם אין חיפוש
                    viewModel.fetchEmails(token);
                }
                return true;
            }
        });

        return root;
    }

    private void performSearch(String query, String token, ApiService apiService) {
        if (token == null || query == null || query.trim().isEmpty()) {
            return;
        }

        String authHeader = "Bearer " + token;

        apiService.searchMessages(authHeader, query.trim()).enqueue(new Callback<List<Email>>() {
            @Override
            public void onResponse(Call<List<Email>> call, Response<List<Email>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setEmails(response.body());
                } else {
                    // אפשר להוסיף טיפול בשגיאה פה במידת הצורך
                }
            }

            @Override
            public void onFailure(Call<List<Email>> call, Throwable t) {
            }
        });
    }

    @Override
    public void onEmailClick(Email email) {
        Bundle bundle = new Bundle();
        bundle.putString("senderName", email.getSenderName());
        bundle.putString("senderEmail", email.getSenderEmail());
        bundle.putString("subject", email.getSubject());
        bundle.putString("body", email.getBody());

        NavController navController = Navigation.findNavController(requireView());
        navController.navigate(R.id.action_inbox_to_emailDetail, bundle);
    }
}
