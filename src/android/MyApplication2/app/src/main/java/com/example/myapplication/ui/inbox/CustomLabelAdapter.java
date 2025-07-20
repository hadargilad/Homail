package com.example.myapplication.ui.inbox;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.models.Label;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CustomLabelAdapter extends RecyclerView.Adapter<CustomLabelAdapter.LabelViewHolder> {

    private List<Label> labels = new ArrayList<>();

    // השתמשנו ב-Set כדי לשפר ביצועים בעת בדיקת קיום
    private final Set<String> existingLabelIds = new HashSet<>();

    public interface OnLabelClickListener {
        void onAddLabel(String labelId);
        void onRemoveLabel(String labelId);
    }

    private final OnLabelClickListener listener;

    public CustomLabelAdapter(OnLabelClickListener listener) {
        this.listener = listener;
    }

    public void setLabels(List<Label> labelList) {
        this.labels = labelList;
        notifyDataSetChanged();
    }

    public void setExistingLabelIds(List<String> labelIds) {
        existingLabelIds.clear();
        existingLabelIds.addAll(labelIds);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LabelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_label, parent, false);
        return new LabelViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull LabelViewHolder holder, int position) {
        Label label = labels.get(position);
        holder.labelName.setText(label.getName());

        boolean labelExists = existingLabelIds.contains(label.getId());
        holder.addButton.setText(labelExists ? "Remove" : "Add");

        holder.addButton.setOnClickListener(v -> {
            if (existingLabelIds.contains(label.getId())) {
                listener.onRemoveLabel(label.getId());
                existingLabelIds.remove(label.getId());
                holder.addButton.setText("Add");
            } else {
                listener.onAddLabel(label.getId());
                existingLabelIds.add(label.getId());
                holder.addButton.setText("Remove");
            }
        });
    }

    @Override
    public int getItemCount() {
        return labels.size();
    }

    static class LabelViewHolder extends RecyclerView.ViewHolder {
        TextView labelName;
        Button addButton;

        LabelViewHolder(@NonNull View itemView) {
            super(itemView);
            labelName = itemView.findViewById(R.id.labelName);
            addButton = itemView.findViewById(R.id.selectButton);
        }
    }
}
