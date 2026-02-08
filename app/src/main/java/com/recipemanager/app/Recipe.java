package com.recipemanager.app;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

/**
 * Recipe model class for storing recipe data in Firestore.
 * All fields use public access for Firestore automatic serialization.
 */
public class Recipe {
    
    @DocumentId
    private String id;
    
    private String title;
    private String ingredients;
    private String instructions;
    private String category;
    private int prepTime;  // in minutes
    private int cookTime;  // in minutes
    private int servings;
    
    @ServerTimestamp
    private Date timestamp;

    // Required empty constructor for Firestore deserialization
    public Recipe() {
    }

    // Constructor for creating new recipes
    public Recipe(String title, String ingredients, String instructions, 
                  String category, int prepTime, int cookTime, int servings) {
        this.title = title;
        this.ingredients = ingredients;
        this.instructions = instructions;
        this.category = category;
        this.prepTime = prepTime;
        this.cookTime = cookTime;
        this.servings = servings;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getIngredients() {
        return ingredients;
    }

    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getPrepTime() {
        return prepTime;
    }

    public void setPrepTime(int prepTime) {
        this.prepTime = prepTime;
    }

    public int getCookTime() {
        return cookTime;
    }

    public void setCookTime(int cookTime) {
        this.cookTime = cookTime;
    }

    public int getServings() {
        return servings;
    }

    public void setServings(int servings) {
        this.servings = servings;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }

    // Helper method to get total time
    public int getTotalTime() {
        return prepTime + cookTime;
    }
}
