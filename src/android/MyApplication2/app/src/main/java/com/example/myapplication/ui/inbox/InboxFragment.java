package com.example.myapplication.ui.inbox;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Bundle;

import java.util.ArrayList;
import java.util.Date;
import java.util.TimeZone;
import java.util.Locale;
import java.text.SimpleDateFormat;
import android.util.Log;
import java.io.Serializable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.widget.ImageButton;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.core.view.GravityCompat;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.widget.SearchView;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiService;
import com.example.myapplication.models.Email;
import com.example.myapplication.models.LabelUtils;
import com.example.myapplication.models.User;
import com.example.myapplication.utils.JwtUtils;
import com.example.myapplication.viewmodels.InboxViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.shape.MaterialShapeDrawable;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.widget.ImageView;
import androidx.appcompat.widget.SearchView;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

/**
 * Fragment displaying emails, optionally filtered by label.
 */
public class InboxFragment extends Fragment implements EmailAdapter.OnEmailClickListener {

    private InboxViewModel viewModel;
    private RecyclerView recyclerView;
    private EmailAdapter adapter;

    private ImageView profileCircle;
    private TextView profileInitialText;

    private ImageButton btnRefresh;
    private static final String BASE_URL = "http://10.0.2.2:3000";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_inbox, container, false);

        // ─── UI ELEMENTS ─────────────────────────────────────────────────────────
        ImageButton btnMenu             = root.findViewById(R.id.btnMenu);
        SearchView searchView           = root.findViewById(R.id.searchView);
        profileCircle                   = root.findViewById(R.id.profileCircle);
        profileInitialText              = root.findViewById(R.id.profileInitialText);
        recyclerView                    = root.findViewById(R.id.recyclerView);
        TextView tvLabelTitle           = root.findViewById(R.id.tvLabelTitle);
        TextView emptyView              = root.findViewById(R.id.tv_empty);
        ExtendedFloatingActionButton fab = root.findViewById(R.id.fab);
        btnRefresh                      = root.findViewById(R.id.btnRefresh);


        // 2) Magnifier in SearchView always black:
        //    make sure the icon view exists by un‑iconifying it
        searchView.setIconifiedByDefault(false);
        searchView.setIconified(false);
        searchView.clearFocus();

        ImageView mag = searchView.findViewById(
                androidx.appcompat.R.id.search_mag_icon
        );
        mag.setImageTintList(ColorStateList.valueOf(Color.BLACK));


        // ─── HOOK UP THE HAMBURGER ────────────────────────────────────────────────
        btnMenu.setOnClickListener(v -> {
            DrawerLayout drawer = requireActivity().findViewById(R.id.drawer_layout);
            drawer.openDrawer(GravityCompat.START);
        });

        // ─── REST OF SETUP ────────────────────────────────────────────────────────
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new EmailAdapter(this, getJwtToken());
        LabelUtils.getLabelIdByUserAndName(getJwtToken(), "Drafts", new LabelUtils.LabelIdCallback() {
            @Override
            public void onResult(String labelId) {
                if (labelId != null) {
                    adapter.setDraftLabelId(labelId);
                    adapter.notifyDataSetChanged(); // optional, in case emails already loaded
                } else {
                    Log.d("InboxFragment", "Draft label not found.");
                }
            }
        });

        recyclerView.setAdapter(adapter);

        // ─── DIVIDER ─────────────────────────────────────────────────────────────
        DividerItemDecoration divider =
                new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL);
        Drawable customDivider =
                ContextCompat.getDrawable(requireContext(), R.drawable.divider);
        if (customDivider != null) {
            divider.setDrawable(customDivider);
            recyclerView.addItemDecoration(divider);
        }

        // ─── NAVIGATION ──────────────────────────────────────────────────────────
        fab.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(root);
            navController.navigate(R.id.action_inbox_to_compose);
        });
        profileCircle.setOnClickListener(v -> navigateToSettings());
        profileInitialText.setOnClickListener(v -> navigateToSettings());

        // ─── VIEWMODEL & ARGS ────────────────────────────────────────────────────
        viewModel = new ViewModelProvider(this).get(InboxViewModel.class);
        final String labelName = (getArguments() != null)
                ? getArguments().getString("labelName", "")
                : "";

        // set initial banner text
        String displayLabel = labelName.isEmpty() ? "Inbox" : labelName;
        tvLabelTitle.setText(displayLabel);

        // ─── REFRESH BUTTONS ───────────────────────────────────────────────────────
        btnRefresh.setOnClickListener(v -> {
            btnRefresh.setEnabled(false);
            String token = getJwtToken();
            if (token != null) {
                if (!labelName.isEmpty()) {
                    viewModel.fetchEmailsByLabel(token, labelName);
                } else {
                    viewModel.fetchEmails(token);
                }
            }
        });

        // ─── FETCH EMAILS ───────────────────────────────────────────────────────
        String token = getJwtToken();
        if (token != null) {
            if (!labelName.isEmpty()) {
                viewModel.fetchEmailsByLabel(token, labelName);
            } else {
                viewModel.fetchEmails(token);
            }
            loadUserProfile(token);
        }

        // ─── OBSERVE EMAIL LIST ─────────────────────────────────────────────────
        viewModel.getEmails().observe(getViewLifecycleOwner(), emails -> {
            btnRefresh.setEnabled(true);
            if (emails != null && !emails.isEmpty()) {
                adapter.setEmails(emails);
                recyclerView.setVisibility(View.VISIBLE);
                emptyView.setVisibility(View.GONE);
            } else {
                emptyView.setText(displayLabel + " is empty");
                recyclerView.setVisibility(View.GONE);
                emptyView.setVisibility(View.VISIBLE);
            }
        });


        // ─── SEARCH ─────────────────────────────────────────────────────────────
        ApiService apiService = ApiClient.getApiService();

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
                } else if (newText.isEmpty()) {
                    if (!labelName.isEmpty()) {
                        viewModel.fetchEmailsByLabel(token, labelName);
                    } else {
                        viewModel.fetchEmails(token);
                    }
                }
                return true;
            }
        });

        return root;
    }

    @Override
    public void onEditDraftClick(Email draftEmail) {
        Log.d("InboxFragment", "Editing draft with ID: " + draftEmail.getId());
        Bundle bundle = new Bundle();
        bundle.putString("subject", draftEmail.getSubject());
        bundle.putString("body", draftEmail.getBody());
        bundle.putString("emailId", draftEmail.getId()); // אם תצטרכי לשמור
        bundle.putStringArrayList("recipientIds", new ArrayList<>(draftEmail.getRecipients())); // מעביר כרשימת מחרוזת

        NavController navController = Navigation.findNavController(requireView());
        navController.navigate(R.id.action_inbox_to_composeDraft, bundle);
    }


    private String getJwtToken() {
        SharedPreferences prefs =
                requireActivity().getSharedPreferences("auth", Context.MODE_PRIVATE);
        return prefs.getString("jwt_token", null);
    }

    private void navigateToSettings() {
        NavController navController = Navigation.findNavController(requireView());
        navController.navigate(R.id.settingsFragment);
    }

    private void loadUserProfile(String token) {
        String userId = JwtUtils.getUserIdFromToken(token);
        if (userId == null) return;

        String authHeader = "Bearer " + token;
        ApiClient.getApiService().getUser(authHeader, userId)
                .enqueue(new Callback<>() {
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
                                profileCircle.setVisibility(View.GONE);
                                profileInitialText.setVisibility(View.VISIBLE);
                                String firstName = user.getFirstName();
                                profileInitialText.setText(
                                        (firstName != null && !firstName.isEmpty())
                                                ? firstName.substring(0, 1).toUpperCase(Locale.getDefault())
                                                : "?"
                                );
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
        apiService.searchMessages(authHeader, query.trim())
                .enqueue(new Callback<List<Email>>() {
                    @Override public void onResponse(Call<List<Email>> call, Response<List<Email>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            adapter.setEmails(response.body());
                        }
                    }
                    @Override public void onFailure(Call<List<Email>> call, Throwable t) {}
                });
    }

    @Override
    public void onEmailClick(Email email) {
        Bundle bundle = new Bundle();
        bundle.putString("emailId", email.getId());
        bundle.putString("senderName", email.getSenderName());
        bundle.putString("senderEmail", email.getSenderEmail());
        bundle.putString("subject", email.getSubject());
        bundle.putString("body", email.getBody());
        bundle.putString("senderId", email.getSender());
        bundle.putString("mailId", email.getId());
        bundle.putSerializable("labelsMap", (Serializable) email.getLabels());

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
