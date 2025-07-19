// File: app/src/main/java/com/example/myapplication/adapter/LabelAdapter.java
package com.example.myapplication.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.models.Label;

import java.util.function.Consumer;

public class LabelAdapter extends ListAdapter<Label, LabelAdapter.LabelViewHolder> {
    private final Consumer<Label> onClick;

    public LabelAdapter(Consumer<Label> onClick) {
        super(DIFF_CALLBACK);
        this.onClick = onClick;
    }

    @NonNull
    @Override
    public LabelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_label, parent, false);
        return new LabelViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull LabelViewHolder holder, int position) {
        Label label = getItem(position);
        holder.bind(label, onClick);
    }

    static class LabelViewHolder extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView name;
        TextView count;

        LabelViewHolder(@NonNull View itemView) {
            super(itemView);
            icon  = itemView.findViewById(R.id.iv_icon);
            name  = itemView.findViewById(R.id.tv_name);
            count = itemView.findViewById(R.id.tv_count);
        }

        void bind(Label label, Consumer<Label> onClick) {
            name.setText(label.getName());
            int unread = label.getUnreadCount();
            if (unread > 0) {
                count.setVisibility(View.VISIBLE);
                count.setText(String.valueOf(unread));
            } else {
                count.setVisibility(View.GONE);
            }

            // pick the right drawable based on the label name:
            int iconRes;
            switch (label.getName()) {
                case "Inbox":
                    iconRes = R.drawable.ic_inbox;
                    break;
                case "Starred":
                    iconRes = R.drawable.ic_starred;
                    break;
                case "For further treatment":
                    iconRes = R.drawable.ic_label_further;
                    break;
                case "Important":
                    iconRes = R.drawable.ic_label_important;
                    break;
                case "Sent":
                    iconRes = R.drawable.ic_sent;
                    break;
                case "Drafts":
                    iconRes = R.drawable.ic_drafts;
                    break;
                case "Trash":
                    iconRes = R.drawable.ic_trash;
                    break;
                case "Spam":
                    iconRes = R.drawable.ic_spam;
                    break;
                case "Add Label":
                    iconRes = R.drawable.ic_add_label;
                    break;
                default:
                    iconRes = R.drawable.ic_label;
            }
            icon.setImageResource(iconRes);

            itemView.setOnClickListener(v -> onClick.accept(label));
        }
    }

    private static final DiffUtil.ItemCallback<Label> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Label>() {
                @Override
                public boolean areItemsTheSame(@NonNull Label oldItem, @NonNull Label newItem) {
                    return oldItem.getId().equals(newItem.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Label oldItem, @NonNull Label newItem) {
                    // Leverage Label.equals()
                    return oldItem.equals(newItem);
                }
            };
}
