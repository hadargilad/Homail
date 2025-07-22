package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.adapter.LabelAdapter;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiService;
import com.example.myapplication.databinding.ActivityMainBinding;
import com.example.myapplication.models.Label;
import com.example.myapplication.models.LabelAction;
import com.example.myapplication.repository.LabelRepository;
import com.example.myapplication.viewmodels.LabelViewModel;
import com.example.myapplication.viewmodels.LabelViewModelFactory;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.navigation.NavigationView;

import android.graphics.Color;
import android.view.View;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.shape.MaterialShapeDrawable;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import androidx.appcompat.app.AppCompatDelegate;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private LabelViewModel labelViewModel;
    private ApiService apiService;
    private LabelAdapter adapter;
    private AppBarConfiguration appBarConfig;
    private NavController navController;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        SharedPreferences prefs = getSharedPreferences("theme_prefs", MODE_PRIVATE);
        boolean darkModeOn = prefs.getBoolean("dark_mode", false);


        AppCompatDelegate.setDefaultNightMode(
                darkModeOn ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // initialize SharedPreferences and API
        prefs = getSharedPreferences("auth", Context.MODE_PRIVATE);
        apiService = ApiClient.getApiService();

        // setup navigation drawer
        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navView = binding.navView;
        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_content_main);
        if (navHost == null) {
            throw new IllegalStateException("NavHostFragment not found. Check your activity_main.xml");
        }
        navController = navHost.getNavController();
        appBarConfig = new AppBarConfiguration.Builder(R.id.nav_inbox)
                .setOpenableLayout(drawer)
                .build();
        NavigationUI.setupWithNavController(navView, navController);

        // Listen to navigation changes to enable drawer and reload labels when entering inbox
        navController.addOnDestinationChangedListener((controller, destination, args) -> {
            boolean isInbox = destination.getId() == R.id.nav_inbox;
            drawer.setDrawerLockMode(isInbox
                    ? DrawerLayout.LOCK_MODE_UNLOCKED
                    : DrawerLayout.LOCK_MODE_LOCKED_CLOSED
            );
            if (isInbox && labelViewModel != null) {
                labelViewModel.reloadLabels();
            }
        });

        // Initialize repository and viewmodel
        LabelRepository repo = new LabelRepository(apiService, prefs);
        labelViewModel = new ViewModelProvider(
                this,
                new LabelViewModelFactory(repo)
        ).get(LabelViewModel.class);

        // Build labels list in the drawer header
        View header = navView.getHeaderView(0);
        RecyclerView rvLabels = header.findViewById(R.id.rv_labels);
        rvLabels.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LabelAdapter(
                label -> {
                    Bundle args = new Bundle();
                    args.putString("labelName", label.getName());
                    navController.navigate(R.id.nav_inbox, args);
                    drawer.close();
                },
                action -> {
                    if (action.getAction() == LabelAction.Type.EDIT) {
                        showRenameDialog(action.getLabel());
                    } else {
                        confirmAndDelete(action.getLabel());
                    }
                }
        );
        rvLabels.setAdapter(adapter);

        // “New label” footer
        View newLabelView = header.findViewById(R.id.view_new_label_footer);
        ImageView iv = newLabelView.findViewById(R.id.iv_icon);
        TextView tv = newLabelView.findViewById(R.id.tv_name);
        iv.setImageResource(R.drawable.ic_add_label);
        tv.setText(R.string.new_label);
        newLabelView.setOnClickListener(v -> {
            showCreateLabelDialog();
            drawer.close();
        });

        // Observe labels LiveData
        labelViewModel.getLabels().observe(this, adapter::submitList);
    }

    @Override
    public boolean onSupportNavigateUp() {
        return NavigationUI.navigateUp(navController, appBarConfig)
                || super.onSupportNavigateUp();
    }

    private void showCreateLabelDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_new_label, null);
        EditText etName = dialogView.findViewById(R.id.etLabelName);

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.new_label)
                .setView(dialogView)
                .setPositiveButton(R.string.create, (d, which) -> {
                    String name = etName.getText().toString().trim();
                    if (name.isEmpty()) {
                        showErrorDialog("Invalid Name", "Please enter a label name.");
                    } else {
                        labelViewModel.createLabel(name);
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showRenameDialog(Label label) {
        EditText input = new EditText(this);
        input.setText(label.getName());
        input.setSelection(label.getName().length());

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.rename_label)
                .setView(input)
                .setPositiveButton(R.string.save, (d, which) -> {
                    String newName = input.getText().toString().trim();
                    if (newName.isEmpty()) {
                        showErrorDialog("Invalid Name", "Label name cannot be empty.");
                        return;
                    }
                    String header = "Bearer " + prefs.getString("jwt_token", "");
                    apiService.patchLabel(header, label.getId(), label)
                            .enqueue(new Callback<Label>() {
                                @Override
                                public void onResponse(Call<Label> call, Response<Label> resp) {
                                    if (resp.isSuccessful() && resp.body() != null) {
                                        labelViewModel.reloadLabels();
                                    } else {
                                        showErrorDialog("Rename Failed", "Could not rename label.");
                                    }
                                }

                                @Override
                                public void onFailure(Call<Label> call, Throwable t) {
                                    showErrorDialog("Network Error", "Failed to rename label.");
                                }
                            });
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void confirmAndDelete(Label label) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.delete_label, label.getName()))
                .setPositiveButton(R.string.delete, (d, which) -> {
                    String header = "Bearer " + prefs.getString("jwt_token", "");
                    apiService.deleteLabel(header, label.getId())
                            .enqueue(new Callback<Void>() {
                                @Override
                                public void onResponse(Call<Void> call, Response<Void> resp) {
                                    if (resp.isSuccessful()) {
                                        labelViewModel.reloadLabels();
                                    } else {
                                        showErrorDialog("Delete Failed", "Could not delete label.");
                                    }
                                }

                                @Override
                                public void onFailure(Call<Void> call, Throwable t) {
                                    showErrorDialog("Network Error", "Failed to delete label.");
                                }
                            });
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showErrorDialog(String title, String message) {
        View view = LayoutInflater.from(this)
                .inflate(R.layout.dialog_custom_alert, null, false);

        ((TextView) view.findViewById(R.id.tvAlertTitle)).setText(title);
        ((TextView) view.findViewById(R.id.tvAlertMessage)).setText(message);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setView(view)
                .create();

        // if you kept an OK button inside the layout:
        View ok = view.findViewById(R.id.btnAlertOk);
        if (ok != null) ok.setOnClickListener(v -> dialog.dismiss());

        dialog.setOnShowListener(d -> {
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                dialog.getWindow().setLayout(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                dialog.getWindow().setGravity(Gravity.CENTER);
            }
        });

        dialog.show();
    }



}
