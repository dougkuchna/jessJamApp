package com.recipemanager.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.recipemanager.app.databinding.ActivityRecipeDetailBinding;

/**
 * Activity for displaying recipe details
 */
public class RecipeDetailActivity extends AppCompatActivity {

    private ActivityRecipeDetailBinding binding;
    private RecipeRepository repository;
    private String recipeId;
    private Recipe currentRecipe;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Handle edge-to-edge
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        binding = ActivityRecipeDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize repository
        repository = new RecipeRepository();

        // Setup toolbar
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Get recipe ID from intent
        recipeId = getIntent().getStringExtra("recipeId");
        if (recipeId == null) {
            finish();
            return;
        }

        // Load recipe
        loadRecipe();
    }

    private void loadRecipe() {
        repository.getRecipe(recipeId, new RecipeRepository.RecipeListCallback() {
            @Override
            public void onSuccess(java.util.List<Recipe> recipes) {
                if (!recipes.isEmpty()) {
                    currentRecipe = recipes.get(0);
                    displayRecipe(currentRecipe);
                }
            }

            @Override
            public void onError(String error) {
                Toast.makeText(RecipeDetailActivity.this, error, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void displayRecipe(Recipe recipe) {
        setTitle(recipe.getTitle());
        binding.titleTextView.setText(recipe.getTitle());
        binding.categoryTextView.setText(recipe.getCategory());
        binding.ingredientsTextView.setText(recipe.getIngredients());
        binding.instructionsTextView.setText(recipe.getInstructions());
        
        String prepTime = recipe.getPrepTime() + " mins";
        binding.prepTimeTextView.setText(prepTime);
        
        String cookTime = recipe.getCookTime() + " mins";
        binding.cookTimeTextView.setText(cookTime);
        
        String servings = String.valueOf(recipe.getServings());
        binding.servingsTextView.setText(servings);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_recipe_detail, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        
        if (id == android.R.id.home) {
            getOnBackPressedDispatcher().onBackPressed();
            return true;
        } else if (id == R.id.action_edit) {
            editRecipe();
            return true;
        } else if (id == R.id.action_delete) {
            showDeleteConfirmation();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }

    private void editRecipe() {
        Intent intent = new Intent(this, AddEditRecipeActivity.class);
        intent.putExtra("recipeId", recipeId);
        startActivity(intent);
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_recipe)
                .setMessage(R.string.delete_confirmation)
                .setPositiveButton(R.string.delete, (dialog, which) -> deleteRecipe())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void deleteRecipe() {
        repository.deleteRecipe(recipeId, new RecipeRepository.RecipeCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(RecipeDetailActivity.this, R.string.recipe_deleted, Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(RecipeDetailActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
