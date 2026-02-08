package com.recipemanager.app;

import android.util.Log;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository class for managing Recipe data in Firestore.
 * Handles all CRUD operations and data retrieval.
 */
public class RecipeRepository {
    
    private static final String TAG = "RecipeRepository";
    private static final String COLLECTION_NAME = "recipes";
    
    private final FirebaseFirestore db;
    
    public RecipeRepository() {
        this.db = FirebaseFirestore.getInstance();
        // Enable offline persistence
        db.getFirestoreSettings();
    }
    
    /**
     * Interface for handling recipe list callbacks
     */
    public interface RecipeListCallback {
        void onSuccess(List<Recipe> recipes);
        void onError(String error);
    }
    
    /**
     * Interface for handling single recipe callbacks
     */
    public interface RecipeCallback {
        void onSuccess();
        void onError(String error);
    }
    
    /**
     * Get all recipes from Firestore
     */
    public void getAllRecipes(RecipeListCallback callback) {
        db.collection(COLLECTION_NAME)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                List<Recipe> recipes = new ArrayList<>();
                for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                    Recipe recipe = document.toObject(Recipe.class);
                    recipe.setId(document.getId());
                    recipes.add(recipe);
                }
                callback.onSuccess(recipes);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error getting recipes", e);
                callback.onError("Failed to load recipes: " + e.getMessage());
            });
    }
    
    /**
     * Get a single recipe by ID
     */
    public void getRecipe(String recipeId, RecipeListCallback callback) {
        db.collection(COLLECTION_NAME)
            .document(recipeId)
            .get()
            .addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    Recipe recipe = documentSnapshot.toObject(Recipe.class);
                    if (recipe != null) {
                        recipe.setId(documentSnapshot.getId());
                        List<Recipe> recipes = new ArrayList<>();
                        recipes.add(recipe);
                        callback.onSuccess(recipes);
                    }
                } else {
                    callback.onError("Recipe not found");
                }
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error getting recipe", e);
                callback.onError("Failed to load recipe: " + e.getMessage());
            });
    }
    
    /**
     * Add a new recipe to Firestore
     */
    public void addRecipe(Recipe recipe, RecipeCallback callback) {
        db.collection(COLLECTION_NAME)
            .add(recipe)
            .addOnSuccessListener(documentReference -> {
                Log.d(TAG, "Recipe added with ID: " + documentReference.getId());
                callback.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error adding recipe", e);
                callback.onError("Failed to add recipe: " + e.getMessage());
            });
    }
    
    /**
     * Update an existing recipe in Firestore
     */
    public void updateRecipe(String recipeId, Recipe recipe, RecipeCallback callback) {
        db.collection(COLLECTION_NAME)
            .document(recipeId)
            .set(recipe)
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "Recipe updated: " + recipeId);
                callback.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error updating recipe", e);
                callback.onError("Failed to update recipe: " + e.getMessage());
            });
    }
    
    /**
     * Delete a recipe from Firestore
     */
    public void deleteRecipe(String recipeId, RecipeCallback callback) {
        db.collection(COLLECTION_NAME)
            .document(recipeId)
            .delete()
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "Recipe deleted: " + recipeId);
                callback.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error deleting recipe", e);
                callback.onError("Failed to delete recipe: " + e.getMessage());
            });
    }
    
    /**
     * Search recipes by title (case-insensitive partial match)
     */
    public void searchRecipes(String searchQuery, RecipeListCallback callback) {
        String lowerQuery = searchQuery.toLowerCase();
        
        db.collection(COLLECTION_NAME)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                List<Recipe> recipes = new ArrayList<>();
                for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                    Recipe recipe = document.toObject(Recipe.class);
                    recipe.setId(document.getId());
                    
                    // Filter by title or category
                    if (recipe.getTitle().toLowerCase().contains(lowerQuery) ||
                        recipe.getCategory().toLowerCase().contains(lowerQuery)) {
                        recipes.add(recipe);
                    }
                }
                callback.onSuccess(recipes);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error searching recipes", e);
                callback.onError("Failed to search recipes: " + e.getMessage());
            });
    }
}
