package com.example.myapplication.ui.auth;

import android.os.Bundle;
import com.example.myapplication.R;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.content.Context;
import androidx.navigation.fragment.NavHostFragment;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class SplashFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.fragment_splash, container, false);

        SharedPreferences prefs =
                requireContext().getSharedPreferences("auth", Context.MODE_PRIVATE);
        String token = prefs.getString("jwt_token", null);

        if (token != null && !token.isEmpty()) {
            // יש token, נווט ל-Inbox עם ארגומנט labelName = ""
            Bundle args = new Bundle();
            args.putString("labelName", "inbox");
            NavHostFragment.findNavController(this)
                    .navigate(R.id.nav_inbox, args);
        } else {
            // אין token, נווט ל-Login
            NavHostFragment.findNavController(this)
                    .navigate(R.id.nav_login);
        }

        return view;
    }
}
