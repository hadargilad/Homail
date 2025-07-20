package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.navigation.Navigation;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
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
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private LabelViewModel labelViewModel;
    private ApiService apiService;
    private String token;
    private LabelAdapter adapter;
    private AppBarConfiguration appBarConfig;
    private NavController navController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 1) Set up the Activity toolbar as the ActionBar
        Toolbar toolbar = binding.toolbar;
        setSupportActionBar(toolbar);

        // 2) DrawerLayout & NavigationView
        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navView = binding.navView;

        // 3) Grab the NavHostFragment by ID, then its NavController
        NavHostFragment navHost = (NavHostFragment)
                getSupportFragmentManager()
                        .findFragmentById(R.id.nav_host_fragment_content_main);
        if (navHost == null) {
            throw new IllegalStateException("NavHostFragment not found. Check your activity_main.xml");
        }
        navController = navHost.getNavController();

        // 4) AppBarConfiguration: only Inbox is top‑level (no Up arrow)
        appBarConfig = new AppBarConfiguration.Builder(
                R.id.nav_inbox
        )
                .setOpenableLayout(drawer)
                .build();

        // 5) Hook up ActionBar <-> NavController
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfig);

        // 6) Wire drawer menu items
        NavigationUI.setupWithNavController(navView, navController);

        // 7) Show/hide toolbar on destination change
        navController.addOnDestinationChangedListener((controller, destination, args) -> {
            boolean isInbox = destination.getId() == R.id.nav_inbox;

            if (isInbox) {
                // Hide the toolbar entirely on Inbox
                toolbar.setVisibility(View.GONE);
            } else {
                // Show toolbar…
                toolbar.setVisibility(View.VISIBLE);

                // …and force a back‑arrow icon
                toolbar.setNavigationIcon(R.drawable.ic_arrow_back);   // your back arrow drawable
                toolbar.setNavigationOnClickListener(v -> {
                    if (!navController.navigateUp()) {
                        onBackPressed();
                    }
                });
            }

            // Lock drawer only on Inbox
            drawer.setDrawerLockMode(isInbox
                    ? DrawerLayout.LOCK_MODE_UNLOCKED
                    : DrawerLayout.LOCK_MODE_LOCKED_CLOSED
            );
        });


        // 7) Build labels list in the drawer header
        SharedPreferences prefs = getSharedPreferences("auth", Context.MODE_PRIVATE);
        token = prefs.getString("jwt_token", "");
        apiService = ApiClient.getApiService();
        LabelRepository repo = new LabelRepository(apiService, "Bearer " + token);
        labelViewModel = new ViewModelProvider(
                this,
                new LabelViewModelFactory(repo)
        ).get(LabelViewModel.class);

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

        labelViewModel.getLabels().observe(this, adapter::submitList);
    }

    @Override
    public boolean onSupportNavigateUp() {
        // Delegate Up (“back”) to NavController
        return NavigationUI.navigateUp(navController, appBarConfig)
                || super.onSupportNavigateUp();
    }

    private void showCreateLabelDialog() {
        // 1a) Inflate your custom layout
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_new_label, null);
        EditText etName = dialogView.findViewById(R.id.etLabelName);

        // 1b) Build the AlertDialog
        new AlertDialog.Builder(this)
                .setTitle(R.string.new_label)                        // uses string resource
                .setView(dialogView)                                 // pass inflated view
                .setPositiveButton(R.string.create, (d, which) -> {  // uses string resource
                    String name = etName.getText().toString().trim();
                    if (!name.isEmpty()) {
                        labelViewModel.createLabel(name);
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    // 2) Rename Label dialog
    private void showRenameDialog(Label label) {
        // 2a) Create an EditText and preload the name
        EditText input = new EditText(this);
        input.setText(label.getName());
        input.setSelection(label.getName().length());

        // 2b) Build the dialog
        new AlertDialog.Builder(this)
                .setTitle(R.string.rename_label)
                .setView(input)
                .setPositiveButton(R.string.save, (d, which) -> {
                    String newName = input.getText().toString().trim();
                    if (newName.isEmpty()) return;

                    Label toSend = new Label(
                            label.getId(),
                            newName,
                            label.getUnreadCount(),
                            label.getIconResId()
                    );
                    apiService.patchLabel("Bearer " + token, label.getId(), toSend)
                            .enqueue(new Callback<Label>() {
                                @Override
                                public void onResponse(Call<Label> call, Response<Label> resp) {
                                    if (resp.isSuccessful() && resp.body() != null) {
                                        Label updated = resp.body();
                                        List<Label> list = new ArrayList<>(adapter.getCurrentList());
                                        for (int i = 0; i < list.size(); i++) {
                                            if (list.get(i).getId().equals(updated.getId())) {
                                                list.set(i, updated);
                                                break;
                                            }
                                        }
                                        adapter.submitList(list);
                                    } else {
                                        Toast.makeText(
                                                MainActivity.this,
                                                R.string.rename_failed,
                                                Toast.LENGTH_SHORT
                                        ).show();
                                    }
                                }

                                @Override
                                public void onFailure(Call<Label> call, Throwable t) {
                                    Toast.makeText(
                                            MainActivity.this,
                                            R.string.network_error,
                                            Toast.LENGTH_SHORT
                                    ).show();
                                }
                            });
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    // 3) Confirm & Delete dialog
    private void confirmAndDelete(Label label) {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.delete_label, label.getName()))
                .setPositiveButton(R.string.delete, (d, which) -> {
                    apiService.deleteLabel("Bearer " + token, label.getId())
                            .enqueue(new Callback<Void>() {
                                @Override
                                public void onResponse(Call<Void> call, Response<Void> resp) {
                                    if (resp.isSuccessful()) {
                                        List<Label> list = new ArrayList<>(adapter.getCurrentList());
                                        list.remove(label);
                                        adapter.submitList(list);
                                    } else {
                                        Toast.makeText(
                                                MainActivity.this,
                                                R.string.delete_failed,
                                                Toast.LENGTH_SHORT
                                        ).show();
                                    }
                                }

                                @Override
                                public void onFailure(Call<Void> call, Throwable t) {
                                    Toast.makeText(
                                            MainActivity.this,
                                            R.string.network_error,
                                            Toast.LENGTH_SHORT
                                    ).show();
                                }
                            });
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}