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

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 1) Toolbar
        setSupportActionBar(binding.appBarMain.toolbar);

        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;

        // 2) Top‑level destinations
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home,
                R.id.nav_gallery,
                R.id.nav_slideshow,
                R.id.nav_inbox
        )
        .setOpenableLayout(drawer)
        .build();

        // 3) NavController
        NavHostFragment navHostFragment =
            (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_content_main);
        NavController navController = navHostFragment.getNavController();

        // 4) Hook up ActionBar and NavigationView
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);

        // 5) Set up header RecyclerView
        View header = navigationView.getHeaderView(0);
        RecyclerView rvLabels = header.findViewById(R.id.rv_labels);
        rvLabels.setLayoutManager(new LinearLayoutManager(this));
        LabelAdapter adapter = new LabelAdapter(label -> {
            Bundle args = new Bundle();
            args.putInt("labelId", label.getId());
            navController.navigate(R.id.nav_inbox, args);
            drawer.close();
        });
        rvLabels.setAdapter(adapter);

        // 6) Prepare ViewModel / Repository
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

        // 7) Observe labels
        labelViewModel.getLabels().observe(this, adapter::submitList);

        // 8) Handle bottom‑anchored Logout menu item
        navigationView.setNavigationItemSelectedListener(item -> {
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
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavHostFragment navHostFragment =
            (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_content_main);
        NavController navController = navHostFragment.getNavController();
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
               || super.onSupportNavigateUp();
    }
}
