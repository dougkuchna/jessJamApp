package com.recipemanager.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.view.WindowCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.recipemanager.app.databinding.ActivityMainBinding;

import java.util.ArrayList;
import java.util.List;

/**
 * Main activity showing the list of recipes
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private RecipeAdapter adapter;
    private RecipeRepository repository;
    private List<Recipe> allRecipes = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Handle edge-to-edge
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize repository
        repository = new RecipeRepository();

        // Setup toolbar
        setSupportActionBar(binding.toolbar);

        // Setup RecyclerView
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecipeAdapter(new ArrayList<>(), this::onRecipeClick);
        binding.recyclerView.setAdapter(adapter);

        // Setup FAB
        binding.addFab.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditRecipeActivity.class);
            startActivity(intent);
        });

        // Setup SwipeRefresh
        binding.swipeRefreshLayout.setOnRefreshListener(this::loadRecipes);

        // Setup Search
        setupSearch();

        // Load data
        loadRecipes();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecipes();
    }

    private void loadRecipes() {
        binding.swipeRefreshLayout.setRefreshing(true);
        repository.getAllRecipes(new RecipeRepository.RecipeListCallback() {
            @Override
            public void onSuccess(List<Recipe> recipes) {
                binding.swipeRefreshLayout.setRefreshing(false);
                allRecipes = recipes;
                adapter.updateRecipes(recipes);
                
                if (recipes.isEmpty()) {
                    binding.emptyTextView.setVisibility(View.VISIBLE);
                } else {
                    binding.emptyTextView.setVisibility(View.GONE);
                }
            }

            @Override
            public void onError(String error) {
                binding.swipeRefreshLayout.setRefreshing(false);
                Toast.makeText(MainActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupSearch() {
        binding.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                performSearch(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                performSearch(newText);
                return true;
            }
        });
    }

    private void performSearch(String query) {
        if (query.isEmpty()) {
            adapter.updateRecipes(allRecipes);
            return;
        }

        repository.searchRecipes(query, new RecipeRepository.RecipeListCallback() {
            @Override
            public void onSuccess(@NonNull List<Recipe> recipes) {
                adapter.updateRecipes(recipes);
            }

            @Override
            public void onError(String error) {
                // Silently fail for search
            }
        });
    }

    private void onRecipeClick(Recipe recipe) {
        Intent intent = new Intent(this, RecipeDetailActivity.class);
        intent.putExtra("recipeId", recipe.getId());
        startActivity(intent);
    }
}
