// File: app/src/main/java/com/example/myapplication/models/Label.java

package com.example.myapplication.models;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;

/**
 * Data model representing an email label.
 */
public class Label {
    private String id;
    private String name;
    private int unreadCount;
    private @DrawableRes int iconRes;

    /** No‑arg constructor for Retrofit/Gson */
    public Label() { }

    public Label(int id, String name, int unreadCount, @DrawableRes int iconRes) {
        this.id = id;
        this.name = name;
        this.unreadCount = unreadCount;
        this.iconRes = iconRes;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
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

    /** Returns the drawable resource ID for this label’s icon */
    public @DrawableRes int getIconRes() {
        return iconRes;
    }

    public void setIconRes(@DrawableRes int iconRes) {
        this.iconRes = iconRes;
    }

    /**
     * Adapter-friendly alias for the icon resource.
     */
    public @DrawableRes int getIconResId() {
        return iconRes;
    }


    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    /** Adapter-friendly alias for the unread count */
    public int getCount() {
        return unreadCount;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Label)) return false;
        Label other = (Label) o;
        return id == other.id
                && unreadCount == other.unreadCount
                && iconRes == other.iconRes
                && (name != null
                ? name.equals(other.name)
                : other.name == null);
    }

    @Override
    public int hashCode() {
        int result = id;
        result = 31 * result + (name != null ? name.hashCode() : 0);
        result = 31 * result + unreadCount;
        result = 31 * result + iconRes;
        return result;
    }
}
