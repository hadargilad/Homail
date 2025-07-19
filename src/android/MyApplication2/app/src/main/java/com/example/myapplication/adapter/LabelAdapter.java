package com.example.myapplication.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.models.Label;
import com.example.myapplication.models.LabelAction;

import java.util.function.Consumer;

public class LabelAdapter extends ListAdapter<Label, LabelAdapter.LabelViewHolder> {
    private final Consumer<Label> onClick;
    private final Consumer<LabelAction> onLongAction;

    public LabelAdapter(Consumer<Label> onClick,
                        Consumer<LabelAction> onLongAction) {
        super(DIFF_CALLBACK);
        this.onClick = onClick;
        this.onLongAction = onLongAction;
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
        holder.bind(getItem(position));
    }

    private boolean isDefaultLabel(String name) {
        switch (name) {
            case "Inbox":
            case "Starred":
            case "For further treatment":
            case "Important":
            case "Sent":
            case "Drafts":
            case "Trash":
            case "Spam":
                return true;
            default:
                return false;
        }
    }

    class LabelViewHolder extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView name;
        TextView count;

        LabelViewHolder(@NonNull View itemView) {
            super(itemView);
            icon  = itemView.findViewById(R.id.iv_icon);
            name  = itemView.findViewById(R.id.tv_name);
            count = itemView.findViewById(R.id.tv_count);

            itemView.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    onClick.accept(getItem(pos));
                }
            });

            itemView.setOnLongClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos == RecyclerView.NO_POSITION) return false;
                Label label = getItem(pos);
                // only allow edit/delete on user-created labels
                if (isDefaultLabel(label.getName())) {
                    return false;
                }
                PopupMenu popup = new PopupMenu(v.getContext(), v);
                popup.inflate(R.menu.label_context_menu);
                popup.setOnMenuItemClickListener(item -> {
                    if (item.getItemId() == R.id.action_edit) {
                        onLongAction.accept(new LabelAction(label, LabelAction.Type.EDIT));
                        return true;
                    } else if (item.getItemId() == R.id.action_delete) {
                        onLongAction.accept(new LabelAction(label, LabelAction.Type.DELETE));
                        return true;
                    }
                    return false;
                });
                popup.show();
                return true;
            });

            itemView.setOnHoverListener((v, event) -> false);
        }

        void bind(Label label) {
            name.setText(label.getName());
            int unread = label.getUnreadCount();
            if (unread > 0) {
                count.setVisibility(View.VISIBLE);
                count.setText(String.valueOf(unread));
            } else {
                count.setVisibility(View.GONE);
            }

            int iconRes;
            switch (label.getName()) {
                case "Inbox": iconRes = R.drawable.ic_inbox; break;
                case "Starred": iconRes = R.drawable.ic_starred; break;
                case "For further treatment": iconRes = R.drawable.ic_label_further; break;
                case "Important": iconRes = R.drawable.ic_label_important; break;
                case "Sent": iconRes = R.drawable.ic_sent; break;
                case "Drafts": iconRes = R.drawable.ic_drafts; break;
                case "Trash": iconRes = R.drawable.ic_trash; break;
                case "Spam": iconRes = R.drawable.ic_spam; break;
                case "Add Label": iconRes = R.drawable.ic_add_label; break;
                default: iconRes = R.drawable.ic_label;
            }
            icon.setImageResource(iconRes);
        }
    }

    private static final DiffUtil.ItemCallback<Label> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Label>() {
                @Override
                public boolean areItemsTheSame(@NonNull Label oldItem, @NonNull Label newItem) {
                    // Items are the same if they share the same unique ID
                    return oldItem.getId().equals(newItem.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Label oldItem, @NonNull Label newItem) {
                    // Compare displayed fields to catch name changes, unread count changes, etc.
                    return oldItem.getName().equals(newItem.getName())
                            && oldItem.getUnreadCount() == newItem.getUnreadCount()
                            && oldItem.getIconResId() == newItem.getIconResId();
                }
            };
}
