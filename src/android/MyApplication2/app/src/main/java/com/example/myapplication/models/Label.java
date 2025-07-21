package com.example.myapplication.models;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Data model representing an email label, mapping MongoDB's `_id` field.
 */
public class Label {
    /** Maps MongoDB's `_id` hex string */
    @SerializedName("_id")
    @NonNull
    private String id;

    /** Display name of the label */
    @SerializedName("name")
    private String name;

    /** Number of unread items in this label */
    @SerializedName("unreadCount")
    private int unreadCount;

    /** Local icon resource; not persisted remotely */
    private @DrawableRes int iconRes;

    /** No‑arg constructor for Retrofit/Gson */
    public Label() { }

    /**
     * @param id           unique identifier for this label (Mongo `_id`)
     * @param name         display name
     * @param unreadCount  number of unread items
     * @param iconRes      drawable resource ID for the icon
     */
    public Label(@NonNull String id,
                 @NonNull String name,
                 int unreadCount,
                 @DrawableRes int iconRes) {
        this.id = id;
        this.name = name;
        this.unreadCount = unreadCount;
        this.iconRes = iconRes;
    }

    @NonNull
    public String getId() {
        return id;
    }

    public void setId(@NonNull String id) {
        this.id = id;
    }

    @NonNull
    public String getName() {
        return name;
    }

    public void setName(@NonNull String name) {
        this.name = name;
    }

    public int getUnreadCount() {
        return unreadCount;
    }

    public void setUnreadCount(int unreadCount) {
        this.unreadCount = unreadCount;
    }

    @DrawableRes
    public int getIconRes() {
        return iconRes;
    }

    public void setIconRes(@DrawableRes int iconRes) {
        this.iconRes = iconRes;
    }

    /**
     * Alias for adapter binding for the unread count.
     */
    public int getCount() {
        return unreadCount;
    }

    /**
     * Alias for adapter binding for the icon resource ID.
     */
    @DrawableRes
    public int getIconResId() {
        return iconRes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Label)) return false;
        Label other = (Label) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;

    }

    @Override
    public String toString() {
        return "Label{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", unreadCount=" + unreadCount +
                '}';
    }

    public static String getLabelIdByNameForUser(List<Label> labels, String name) {
        if (labels == null || name == null) return null;
        for (Label label : labels) {
            if (name.equalsIgnoreCase(label.getName())) {
                return label.getId();
            }
        }
        return null;
    }

}
