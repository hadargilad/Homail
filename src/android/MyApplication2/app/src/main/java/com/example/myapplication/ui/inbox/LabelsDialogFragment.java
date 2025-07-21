package com.example.myapplication.ui.inbox;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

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
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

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
    private Map<String, List<String>> labelsMap;

    public static LabelsDialogFragment newInstance(String mailId, Map<String, List<String>> labelsMap) {
        LabelsDialogFragment fragment = new LabelsDialogFragment();
        Bundle args = new Bundle();
        args.putString("mailId", mailId);
        args.putSerializable("labelsMap", (java.io.Serializable) labelsMap);
        fragment.setArguments(args);
        return fragment;
    }

    // Custom alert dialog helper
    private void showAlert(String title, String message) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .show();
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
        }

        fetchLabelsFromServer();

        return view;
    }

    private void fetchLabelsFromServer() {
        SharedPreferences prefs = requireActivity()
                .getSharedPreferences("auth", Context.MODE_PRIVATE);
        String token = prefs.getString("jwt_token", null);
        if (token == null) {
            showAlert("Auth Error", "User not authenticated");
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
                        if (!"sent".equalsIgnoreCase(label.getName())) {
                            labels.add(label);
                        }
                    }
                    adapter.notifyDataSetChanged();
                } else {
                    Log.e("LabelsDialog", "Load failed: " + response.code());
                    showAlert("Load Error", "Failed to load labels");
                    dismiss();
                }
            }

            @Override
            public void onFailure(Call<List<Label>> call, Throwable t) {
                showAlert("Network Error", t.getMessage());
                dismiss();
            }
        });
    }

    private class LabelsAdapter extends RecyclerView.Adapter<LabelsAdapter.LabelViewHolder> {
        private List<Label> labels;
        LabelsAdapter(List<Label> labels) { this.labels = labels; }

        @NonNull
        @Override
        public LabelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View item = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_custom_label, parent, false);
            return new LabelViewHolder(item);
        }

        @Override
        public void onBindViewHolder(@NonNull LabelViewHolder holder, int pos) {
            Label lbl = labels.get(pos);
            holder.labelName.setText(lbl.getName());

            SharedPreferences prefs = requireActivity()
                    .getSharedPreferences("auth", Context.MODE_PRIVATE);
            String userId = prefs.getString("userId", null);

            boolean exists = false;
            if (labelsMap != null && userId != null) {
                List<String> userLabels = labelsMap.get(userId);
                if (userLabels != null) exists = userLabels.contains(lbl.getId());
            }
            holder.isLabelAdded = exists;
            holder.currentLabelId = lbl.getId();
            holder.addButton.setText(exists ? "Remove" : "Add");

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
        if (mailId == null) {
            showAlert("Error", "Mail ID not available");
            return;
        }
        SharedPreferences prefs = requireActivity()
                .getSharedPreferences("auth", Context.MODE_PRIVATE);
        String token = prefs.getString("jwt_token", null);
        if (token == null) {
            showAlert("Auth Error", "User not authenticated");
            return;
        }

        ApiService apiService = ApiClient.getApiService();
        String header = "Bearer " + token;
        LabelRequest req = new LabelRequest(labelId);
        apiService.addLabelToMail(header, mailId, req).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> resp) {
                if (resp.isSuccessful()) {
                    showAlert("Success", "Label added successfully");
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
                    showAlert("Add Failed", "Failed to add label");
                }
            }
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                showAlert("Network Error", t.getMessage());
            }
        });
    }

    private void removeLabelFromMail(String labelId, LabelsAdapter.LabelViewHolder holder, String userId) {
        if (mailId == null) {
            showAlert("Error", "Mail ID not available");
            return;
        }
        SharedPreferences prefs = requireActivity()
                .getSharedPreferences("auth", Context.MODE_PRIVATE);
        String token = prefs.getString("jwt_token", null);
        if (token == null) {
            showAlert("Auth Error", "User not authenticated");
            return;
        }

        ApiService apiService = ApiClient.getApiService();
        String header = "Bearer " + token;
        LabelRequest req = new LabelRequest(labelId);
        apiService.removeLabelFromMail(header, mailId, req).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> resp) {
                if (resp.isSuccessful()) {
                    showAlert("Success", "Label removed successfully");
                    if (labelsMap != null && userId != null) {
                        List<String> userLabels = labelsMap.get(userId);
                        if (userLabels != null) userLabels.remove(labelId);
                    }
                    holder.addButton.setText("Add");
                    holder.isLabelAdded = false;
                    adapter.notifyDataSetChanged();
                } else {
                    showAlert("Remove Failed", "Failed to remove label");
                }
            }
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                showAlert("Network Error", t.getMessage());
            }
        });
    }
}
