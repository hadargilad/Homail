package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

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
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityMainBinding binding;
    private LabelViewModel labelViewModel;

    private ApiService apiService;
    private String token;
    // <-- keep a single field adapter
    private LabelAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ViewBinding
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Toolbar
        setSupportActionBar(binding.appBarMain.toolbar);

        // Drawer & Nav setup
        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navView = binding.navView;
        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_content_main);
        NavController navController = navHost.getNavController();
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_inbox,
                R.id.settingsFragment
        )
                .setOpenableLayout(drawer)
                .build();
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navView, navController);

        // Hide toolbar/drawer on auth screens
        navController.addOnDestinationChangedListener((c, dest, args) -> {
            boolean isAuth = dest.getId() == R.id.nav_splash
                    || dest.getId() == R.id.nav_login
                    || dest.getId() == R.id.nav_register;
            if (isAuth) {
                drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
                binding.appBarMain.toolbar.setVisibility(View.GONE);
            } else {
                drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
                binding.appBarMain.toolbar.setVisibility(View.VISIBLE);
            }
        });

        // ViewModel & Repository
        SharedPreferences prefs = getSharedPreferences("auth", Context.MODE_PRIVATE);
        token = prefs.getString("jwt_token", "");
        apiService = ApiClient.getApiService();
        LabelRepository repo = new LabelRepository(apiService, "Bearer " + token);
        labelViewModel = new ViewModelProvider(
                this,
                new LabelViewModelFactory(repo)
        ).get(LabelViewModel.class);

        // —— HERE: initialize the field adapter ——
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
                    switch (action.getAction()) {
                        case EDIT:
                            showRenameDialog(action.getLabel());
                            break;
                        case DELETE:
                            confirmAndDelete(action.getLabel());
                            break;
                    }
                }
        );
        rvLabels.setAdapter(adapter);

        View newLabelView = header.findViewById(R.id.view_new_label_footer);
        ImageView iv = newLabelView.findViewById(R.id.iv_icon);
        TextView tv = newLabelView.findViewById(R.id.tv_name);
        iv.setImageResource(R.drawable.ic_add_label);
        tv.setText(R.string.new_label);
        newLabelView.setOnClickListener(v -> {
            showCreateLabelDialog();
            drawer.close();
        });

        // Observe LiveData
        labelViewModel.getLabels().observe(this, adapter::submitList);

        // Nav menu clicks
        navView.setNavigationItemSelectedListener(item ->
                NavigationUI.onNavDestinationSelected(item, navController)
        );
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_content_main);
        NavController navController = navHost.getNavController();
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }

    private void showCreateLabelDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_new_label, null);
        EditText etName = view.findViewById(R.id.etLabelName);

        builder.setTitle("New label")
                .setView(view)
                .setPositiveButton("Create", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    if (!name.isEmpty()) {
                        labelViewModel.createLabel(name);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showRenameDialog(Label label) {
        EditText input = new EditText(this);
        input.setText(label.getName());

        new AlertDialog.Builder(this)
                .setTitle("Rename label")
                .setView(input)
                .setPositiveButton("Save", (d, w) -> {
                    String newName = input.getText().toString().trim();
                    if (newName.isEmpty()) return;

                    // 1) Build a copy with the new name:
                    Label toSend = new Label(
                            label.getId(),
                            newName,
                            label.getUnreadCount(),
                            label.getIconResId()
                    );

                    // 2) Send that copy; DO NOT mutate `label` itself yet
                    apiService.patchLabel("Bearer " + token, label.getId(), toSend)
                            .enqueue(new Callback<Label>() {
                                @Override
                                public void onResponse(Call<Label> call, Response<Label> resp) {
                                    if (resp.isSuccessful() && resp.body() != null) {
                                        Label updated = resp.body();
                                        // 3) Build a brand‑new list and swap in the updated item
                                        List<Label> current = new ArrayList<>(adapter.getCurrentList());
                                        for (int i = 0; i < current.size(); i++) {
                                            if (current.get(i).getId().equals(updated.getId())) {
                                                current.set(i, updated);
                                                break;
                                            }
                                        }
                                        adapter.submitList(current);
                                    } else {
                                        Toast.makeText(MainActivity.this,
                                                "Rename failed", Toast.LENGTH_SHORT).show();
                                    }
                                }
                                @Override
                                public void onFailure(Call<Label> call, Throwable t) {
                                    Toast.makeText(MainActivity.this,
                                            "Network error", Toast.LENGTH_SHORT).show();
                                }
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmAndDelete(Label label) {
        new AlertDialog.Builder(this)
                .setTitle("Delete “" + label.getName() + "”?")
                .setPositiveButton("Delete", (d, w) -> {
                    apiService.deleteLabel("Bearer " + token, label.getId())
                            .enqueue(new Callback<Void>() {
                                @Override
                                public void onResponse(Call<Void> call, Response<Void> resp) {
                                    if (resp.isSuccessful()) {
                                        List<Label> current = new ArrayList<>(adapter.getCurrentList());
                                        current.remove(label);
                                        adapter.submitList(current);
                                    } else {
                                        Toast.makeText(MainActivity.this,
                                                "Delete failed", Toast.LENGTH_SHORT).show();
                                    }
                                }
                                @Override
                                public void onFailure(Call<Void> call, Throwable t) {
                                    Toast.makeText(MainActivity.this,
                                            "Network error", Toast.LENGTH_SHORT).show();
                                }
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
