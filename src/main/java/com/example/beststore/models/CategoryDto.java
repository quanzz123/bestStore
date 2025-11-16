package com.example.beststore.models;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public class CategoryDto
{
    @NotEmpty(message = "The Name is required")
    private String categoryName;
    @Size(min = 0, max = 1000)
    private String categoryDescription;

    public @NotEmpty(message = "The Name is required") String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(@NotEmpty(message = "The Name is required") String categoryName) {
        this.categoryName = categoryName;
    }

    public @Size(min = 0, max = 1000) String getCategoryDescription() {
        return categoryDescription;
    }

    public void setCategoryDescription(@Size(min = 0, max = 1000) String categoryDescription) {
        this.categoryDescription = categoryDescription;
    }
}
