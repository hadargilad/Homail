package com.example.myapplication.ui.inbox;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import java.util.Date;
import java.util.TimeZone;
import java.util.Locale;
import java.text.SimpleDateFormat;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiService;
import com.example.myapplication.models.Email;
import com.example.myapplication.models.User;
import com.example.myapplication.utils.JwtUtils;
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

    private ImageView profileCircle;
    private TextView profileInitialText;

    private static final String BASE_URL = "http://10.0.2.2:3000";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_inbox, container, false);

        SearchView searchView = root.findViewById(R.id.searchView);
        profileCircle = root.findViewById(R.id.profileCircle);
        profileInitialText = root.findViewById(R.id.profileInitialText);

        recyclerView = root.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        SharedPreferences prefs = requireActivity().getSharedPreferences("auth", Context.MODE_PRIVATE);
        String token = prefs.getString("jwt_token", null);

        adapter = new EmailAdapter(this,token);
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

        profileCircle.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(requireView());
            navController.navigate(R.id.settingsFragment);
        });

        profileInitialText.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(requireView());
            navController.navigate(R.id.settingsFragment);
        });

        viewModel = new ViewModelProvider(this).get(InboxViewModel.class);

        ApiService apiService = ApiClient.getApiService();

        if (token != null) {
            viewModel.fetchEmails(token);
            loadUserProfile(token);
        }

        viewModel.getEmails().observe(getViewLifecycleOwner(), emails -> {
            if (emails != null) {
                adapter.setEmails(emails);
            }
        });

        // חיפוש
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
                    viewModel.fetchEmails(token);
                }
                return true;
            }
        });

        return root;
    }

    private void loadUserProfile(String token) {
        String userId = JwtUtils.getUserIdFromToken(token);
        if (userId == null) return;

        ApiService apiService = ApiClient.getApiService();
        String authHeader = "Bearer " + token;

        apiService.getUser(authHeader, Integer.parseInt(userId)).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();

                    if (user.getProfilePicUrl() != null && !user.getProfilePicUrl().isEmpty()) {
                        profileInitialText.setVisibility(View.GONE);
                        profileCircle.setVisibility(View.VISIBLE);

                        Glide.with(requireContext())
                                .load(BASE_URL + user.getProfilePicUrl())
                                .placeholder(R.drawable.circle_gray_bg)
                                .error(R.drawable.circle_gray_bg)
                                .circleCrop()
                                .into(profileCircle);
                    } else {
                        // אין תמונה - מציגים את האות הראשונה
                        profileCircle.setVisibility(View.GONE);
                        profileInitialText.setVisibility(View.VISIBLE);

                        String firstName = user.getFirstName();
                        if (firstName != null && !firstName.isEmpty()) {
                            profileInitialText.setText(firstName.substring(0, 1).toUpperCase());
                        } else {
                            profileInitialText.setText("?");
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                profileCircle.setVisibility(View.GONE);
                profileInitialText.setVisibility(View.VISIBLE);
                profileInitialText.setText("?");
            }
        });
    }

    private void performSearch(String query, String token, ApiService apiService) {
        if (token == null || query == null || query.trim().isEmpty()) return;

        String authHeader = "Bearer " + token;

        apiService.searchMessages(authHeader, query.trim()).enqueue(new Callback<List<Email>>() {
            @Override
            public void onResponse(Call<List<Email>> call, Response<List<Email>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setEmails(response.body());
                }
            }

            @Override
            public void onFailure(Call<List<Email>> call, Throwable t) {}
        });
    }

    @Override
    public void onEmailClick(Email email) {
        Bundle bundle = new Bundle();
        bundle.putString("senderName", email.getSenderName());
        bundle.putString("senderEmail", email.getSenderEmail());
        bundle.putString("subject", email.getSubject());
        bundle.putString("body", email.getBody());
        bundle.putInt("senderId", email.getSender());

        Date date = email.getDate();
        String dateString = "";
        if (date != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault());
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
            dateString = sdf.format(date);
        }
        bundle.putString("date", dateString);

        NavController navController = Navigation.findNavController(requireView());
        navController.navigate(R.id.action_inbox_to_emailDetail, bundle);
    }
}
