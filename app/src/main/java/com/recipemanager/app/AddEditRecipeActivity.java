package com.recipemanager.app;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.recipemanager.app.databinding.ActivityAddEditRecipeBinding;

/**
 * Activity for adding new recipes or editing existing ones
 */
public class AddEditRecipeActivity extends AppCompatActivity {
    
    private ActivityAddEditRecipeBinding binding;
    private RecipeRepository repository;
    private String recipeId;
    private boolean isEditMode = false;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Handle edge-to-edge
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        binding = ActivityAddEditRecipeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        // Initialize repository
        repository = new RecipeRepository();
        
        // Setup toolbar
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        
        // Check if editing existing recipe
        recipeId = getIntent().getStringExtra("recipeId");
        isEditMode = recipeId != null;
        
        // Set title
        setTitle(isEditMode ? R.string.edit_recipe : R.string.add_recipe);
        
        // Load recipe if editing
        if (isEditMode) {
            loadRecipe();
        }
        
        // Setup save button
        binding.saveButton.setOnClickListener(v -> saveRecipe());
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
    
    /**
     * Load recipe data for editing
     */
    private void loadRecipe() {
        repository.getRecipe(recipeId, new RecipeRepository.RecipeListCallback() {
            @Override
            public void onSuccess(java.util.List<Recipe> recipes) {
                if (!recipes.isEmpty()) {
                    Recipe recipe = recipes.get(0);
                    populateFields(recipe);
                }
            }
            
            @Override
            public void onError(String error) {
                Toast.makeText(AddEditRecipeActivity.this, error,
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
    
    /**
     * Populate form fields with recipe data
     */
    private void populateFields(Recipe recipe) {
        binding.titleEditText.setText(recipe.getTitle());
        binding.categoryEditText.setText(recipe.getCategory());
        binding.ingredientsEditText.setText(recipe.getIngredients());
        binding.instructionsEditText.setText(recipe.getInstructions());
        
        // Display values only if they are greater than 0
        if (recipe.getPrepTime() > 0) {
            binding.prepTimeEditText.setText(String.valueOf(recipe.getPrepTime()));
        }
        if (recipe.getCookTime() > 0) {
            binding.cookTimeEditText.setText(String.valueOf(recipe.getCookTime()));
        }
        if (recipe.getServings() > 0) {
            binding.servingsEditText.setText(String.valueOf(recipe.getServings()));
        }
    }
    
    /**
     * Save recipe to Firestore
     */
    private void saveRecipe() {
        // Validate input
        if (!validateInput()) {
            return;
        }
        
        // Get values from form
        String title = binding.titleEditText.getText() != null ?
                binding.titleEditText.getText().toString().trim() : "";
        String category = binding.categoryEditText.getText() != null ?
                binding.categoryEditText.getText().toString().trim() : "";
        String ingredients = binding.ingredientsEditText.getText() != null ?
                binding.ingredientsEditText.getText().toString().trim() : "";
        String instructions = binding.instructionsEditText.getText() != null ?
                binding.instructionsEditText.getText().toString().trim() : "";
        
        int prepTime = 0;
        int cookTime = 0;
        int servings = 0;
        
        try {
            String prepStr = binding.prepTimeEditText.getText() != null ?
                    binding.prepTimeEditText.getText().toString().trim() : "";
            if (!TextUtils.isEmpty(prepStr)) {
                prepTime = Integer.parseInt(prepStr);
            }
            
            String cookStr = binding.cookTimeEditText.getText() != null ?
                    binding.cookTimeEditText.getText().toString().trim() : "";
            if (!TextUtils.isEmpty(cookStr)) {
                cookTime = Integer.parseInt(cookStr);
            }
            
            String servingsStr = binding.servingsEditText.getText() != null ?
                    binding.servingsEditText.getText().toString().trim() : "";
            if (!TextUtils.isEmpty(servingsStr)) {
                servings = Integer.parseInt(servingsStr);
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this,
                    "Please enter valid numbers for time and servings",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Create recipe object
        Recipe recipe = new Recipe(title, ingredients, instructions, category,
                prepTime, cookTime, servings);
        
        // Disable save button to prevent double submission
        binding.saveButton.setEnabled(false);
        
        if (isEditMode) {
            // Update existing recipe
            repository.updateRecipe(recipeId, recipe,
                    new RecipeRepository.RecipeCallback() {
                @Override
                public void onSuccess() {
                    Toast.makeText(AddEditRecipeActivity.this,
                            R.string.recipe_saved, Toast.LENGTH_SHORT).show();
                    finish();
                }
                
                @Override
                public void onError(String error) {
                    binding.saveButton.setEnabled(true);
                    Toast.makeText(AddEditRecipeActivity.this, error,
                            Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            // Add new recipe
            repository.addRecipe(recipe, new RecipeRepository.RecipeCallback() {
                @Override
                public void onSuccess() {
                    Toast.makeText(AddEditRecipeActivity.this,
                            R.string.recipe_saved, Toast.LENGTH_SHORT).show();
                    finish();
                }
                
                @Override
                public void onError(String error) {
                    binding.saveButton.setEnabled(true);
                    Toast.makeText(AddEditRecipeActivity.this, error,
                            Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
    
    /**
     * Validate form input
     */
    private boolean validateInput() {
        boolean isValid = true;
        
        // Validate title
        if (TextUtils.isEmpty(binding.titleEditText.getText())) {
            binding.titleEditText.setError(getString(R.string.field_required));
            isValid = false;
        }
        
        return isValid;
    }
}
