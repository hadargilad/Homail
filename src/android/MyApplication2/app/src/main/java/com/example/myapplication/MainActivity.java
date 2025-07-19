package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;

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
import com.example.myapplication.databinding.ActivityMainBinding;
import com.example.myapplication.repository.LabelRepository;
import com.example.myapplication.viewmodels.LabelViewModel;
import com.example.myapplication.viewmodels.LabelViewModelFactory;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 0) ViewBinding
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 1) Toolbar
        setSupportActionBar(binding.appBarMain.toolbar);

        // 2) DrawerLayout & NavigationView
        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navView = binding.navView;

        // 3) NavController from NavHostFragment
        NavHostFragment navHost =
                (NavHostFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.nav_host_fragment_content_main);
        NavController navController = navHost.getNavController();

        // 4) AppBarConfiguration: only top‑level destinations get the hamburger
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_inbox,
                R.id.settingsFragment
        )
                .setOpenableLayout(drawer)
                .build();

        // 5) Hook up the toolbar & navView
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navView, navController);

        // 6) Lock/hide drawer & toolbar on auth screens
        navController.addOnDestinationChangedListener((controller, destination, args) -> {
            boolean isAuthDest =
                    destination.getId() == R.id.nav_splash ||
                            destination.getId() == R.id.nav_login ||
                            destination.getId() == R.id.nav_register;

            if (isAuthDest) {
                drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
                binding.appBarMain.toolbar.setVisibility(View.GONE);
            } else {
                drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
                binding.appBarMain.toolbar.setVisibility(View.VISIBLE);
            }
        });

        // 7) Prepare your ViewModel & Repository
        SharedPreferences prefs = getSharedPreferences("auth", Context.MODE_PRIVATE);
        String token = prefs.getString("jwt_token", "");
        LabelRepository repo = new LabelRepository(
                ApiClient.getApiService(),
                "Bearer " + token
        );
        LabelViewModel labelViewModel = new ViewModelProvider(
                this,
                new LabelViewModelFactory(repo)
        ).get(LabelViewModel.class);

        // 8) Wire up header RecyclerView (labels list)
        View header = navView.getHeaderView(0);
        RecyclerView rvLabels = header.findViewById(R.id.rv_labels);
        rvLabels.setLayoutManager(new LinearLayoutManager(this));
        LabelAdapter adapter = new LabelAdapter(label -> {
            // navigate to that label’s inbox
            Bundle args = new Bundle();
            args.putString("labelId", label.getId());
            navController.navigate(R.id.nav_inbox, args);
            drawer.close();
        });
        rvLabels.setAdapter(adapter);

        // 9) Observe LiveData of labels
        labelViewModel.getLabels().observe(this, adapter::submitList);

        // 10) Handle “Logout” bottom‑anchor menu item
        navView.setNavigationItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_logout) {
                labelViewModel.logout();
                navController.navigate(R.id.nav_login);
                drawer.close();
                return true;
            }
            return NavigationUI.onNavDestinationSelected(item, navController);
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // inflate any action‑bar items here
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
        // handle Up‑button
        NavHostFragment navHost =
                (NavHostFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.nav_host_fragment_content_main);
        NavController navController = navHost.getNavController();
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }
}
