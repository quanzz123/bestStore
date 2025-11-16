package com.example.beststore.models;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;

public class ProductDto {
    @NotEmpty(message = "The Name is required")
    private String name;

    @NotEmpty(message = "The brand is required")
    private String brand;



    @Min(0)
    private Double price;

    @Size(min = 0, max = 1000)
    private String description;
//    private Date createAt;
    private MultipartFile imageFile;

    private Integer categoryId;

    public @NotEmpty(message = "The Name is required") String getName() {
        return name;
    }

    public void setName(@NotEmpty(message = "The Name is required") String name) {
        this.name = name;
    }

    public @NotEmpty(message = "The brand is required") String getBrand() {
        return brand;
    }

    public void setBrand(@NotEmpty(message = "The brand is required") String brand) {
        this.brand = brand;
    }



    public @Min(0) Double getPrice() {
        return price;
    }

    public void setPrice(@Min(0) Double price) {
        this.price = price;
    }

    public @Size(min = 0, max = 1000) String getDescription() {
        return description;
    }

    public void setDescription(@Size(min = 0, max = 1000) String description) {
        this.description = description;
    }

    public MultipartFile getImageFile() {
        return imageFile;
    }

    public void setImageFile(MultipartFile imageFile) {
        this.imageFile = imageFile;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }
}
