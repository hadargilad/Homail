package com.example.myapplication.ui.inbox;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiService;
import com.example.myapplication.models.Label;
import com.example.myapplication.models.LabelRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LabelsDialogFragment extends DialogFragment {

    private RecyclerView recyclerView;
    private LabelsAdapter adapter;
    private List<Label> labels = new ArrayList<>();

    private String mailId;

    // מפת התוויות של המייל, key = userId, value = רשימת label IDs
    private Map<String, List<String>> labelsMap;

    public static LabelsDialogFragment newInstance(String mailId, Map<String, List<String>> labelsMap) {
        LabelsDialogFragment fragment = new LabelsDialogFragment();
        Bundle args = new Bundle();
        args.putString("mailId", mailId);
        args.putSerializable("labelsMap", (java.io.Serializable) labelsMap);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_label_list, container, false);

        recyclerView = view.findViewById(R.id.labelsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new LabelsAdapter(labels);
        recyclerView.setAdapter(adapter);

        if (getArguments() != null) {
            mailId = getArguments().getString("mailId");
            labelsMap = (Map<String, List<String>>) getArguments().getSerializable("labelsMap");

            SharedPreferences prefs = requireActivity().getSharedPreferences("auth", Context.MODE_PRIVATE);
            String userId = prefs.getString("userId", null);

            if (userId == null) Log.e("LabelsDialogFragment", "userId is null");
            if (labelsMap == null) Log.e("LabelsDialogFragment", "labelsMap is null");
        }

        fetchLabelsFromServer();

        return view;
    }

    private void fetchLabelsFromServer() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("auth", Context.MODE_PRIVATE);
        String token = prefs.getString("jwt_token", null);
        if (token == null) {
            Toast.makeText(getContext(), "User not authenticated", Toast.LENGTH_SHORT).show();
            dismiss();
            return;
        }

        ApiService apiService = ApiClient.getApiService();
        String authHeader = "Bearer " + token;

        apiService.getAllLabels(authHeader).enqueue(new Callback<List<Label>>() {
            @Override
            public void onResponse(Call<List<Label>> call, Response<List<Label>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    labels.clear();

                    for (Label label : response.body()) {
                        String name = label.getName().toLowerCase();
                        if (!name.equals("spam") && !name.equals("trash") && !name.equals("sent")) {
                            labels.add(label);
                        }
                    }

                    adapter.notifyDataSetChanged();
                } else {

                    Log.e("LabelsDialogFragment", "Failed to add label. Code: " + response.code() + ", message: " + response.message());
                    Toast.makeText(getContext(), "Failed to load labels", Toast.LENGTH_SHORT).show();
                    dismiss();
                }
            }

            @Override
            public void onFailure(Call<List<Label>> call, Throwable t) {
                Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                dismiss();
            }
        });
    }

    private class LabelsAdapter extends RecyclerView.Adapter<LabelsAdapter.LabelViewHolder> {

        private List<Label> labels;

        LabelsAdapter(List<Label> labels) {
            this.labels = labels;
        }

        @NonNull
        @Override
        public LabelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_custom_label, parent, false);
            return new LabelViewHolder(itemView);
        }

        @Override
        public void onBindViewHolder(@NonNull LabelViewHolder holder, int position) {
            Label label = labels.get(position);
            holder.labelName.setText(label.getName());

            SharedPreferences prefs = requireActivity().getSharedPreferences("auth", Context.MODE_PRIVATE);
            String userId = prefs.getString("userId", null);

            boolean labelExists = false;
            if (labelsMap != null && userId != null) {
                List<String> userLabelIds = labelsMap.get(userId);
                if (userLabelIds != null) {
                    labelExists = userLabelIds.contains(label.getId());
                }
            }

            holder.isLabelAdded = labelExists;
            holder.currentLabelId = label.getId();

            holder.addButton.setText(labelExists ? "Remove" : "Add");

            holder.addButton.setOnClickListener(v -> {
                if (holder.isLabelAdded) {
                    removeLabelFromMail(holder.currentLabelId, holder, userId);
                } else {

                    addLabelToMail(holder.currentLabelId, holder, userId);
                }
            });
        }

        @Override
        public int getItemCount() {
            return labels.size();
        }

        class LabelViewHolder extends RecyclerView.ViewHolder {
            TextView labelName;
            Button addButton;
            boolean isLabelAdded;
            String currentLabelId;

            LabelViewHolder(@NonNull View itemView) {
                super(itemView);
                labelName = itemView.findViewById(R.id.labelName);
                addButton = itemView.findViewById(R.id.selectButton);
            }
        }
    }

    private void addLabelToMail(String labelId, LabelsAdapter.LabelViewHolder holder, String userId) {
        Log.d("LabelsDialogFragment", "Adding label with ID: " + labelId);
        if (mailId == null || mailId.isEmpty()) {
            Toast.makeText(getContext(), "Mail ID not available", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences prefs = requireActivity().getSharedPreferences("auth", Context.MODE_PRIVATE);
        String token = prefs.getString("jwt_token", null);
        if (token == null) {
            Toast.makeText(getContext(), "User not authenticated", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiService apiService = ApiClient.getApiService();
        String authHeader = "Bearer " + token;

        LabelRequest request = new LabelRequest(labelId);
        apiService.addLabelToMail(authHeader, mailId, request).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Label added successfully", Toast.LENGTH_SHORT).show();

                    if (labelsMap != null && userId != null) {
                        List<String> userLabels = labelsMap.get(userId);
                        if (userLabels != null && !userLabels.contains(labelId)) {
                            userLabels.add(labelId);
                        }
                    }

                    holder.addButton.setText("Remove");
                    holder.isLabelAdded = true;
                    adapter.notifyDataSetChanged();
                } else {
                    try {
                        String errorBody = response.errorBody() != null ? response.errorBody().string() : "No error body";
                        Log.e("LabelsDialogFragment", "Failed to add label. Code: " + response.code() + ", error: " + errorBody);
                    } catch (Exception e) {
                        Log.e("LabelsDialogFragment", "Error reading errorBody", e);
                    }
                    Toast.makeText(getContext(), "Failed to add label", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Log.e("LabelsDialogFragment", "Network error adding label", t);
                Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void removeLabelFromMail(String labelId, LabelsAdapter.LabelViewHolder holder, String userId) {

        Log.d("LabelsDialogFragment", "Removing label with ID: " + labelId);
        if (mailId == null || mailId.isEmpty()) {
            Toast.makeText(getContext(), "Mail ID not available", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences prefs = requireActivity().getSharedPreferences("auth", Context.MODE_PRIVATE);
        String token = prefs.getString("jwt_token", null);
        if (token == null) {
            Toast.makeText(getContext(), "User not authenticated", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiService apiService = ApiClient.getApiService();
        String authHeader = "Bearer " + token;

        LabelRequest request = new LabelRequest(labelId);
        apiService.removeLabelFromMail(authHeader, mailId, request).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Label removed successfully", Toast.LENGTH_SHORT).show();

                    // עדכון המפה המקומית
                    if (labelsMap != null && userId != null) {
                        List<String> userLabels = labelsMap.get(userId);
                        if (userLabels != null) {
                            userLabels.remove(labelId);
                        }
                    }

                    holder.addButton.setText("Add");
                    holder.isLabelAdded = false;

                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(getContext(), "Failed to remove label", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
