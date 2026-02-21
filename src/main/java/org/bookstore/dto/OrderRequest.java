package org.bookstore.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class OrderRequest {
    // ולידציה תחבירית
    @NotBlank(message = "User ID is required")
    private String userId;

    @NotBlank(message = "Book ISBN is required")
    private String isbn;

    @Min(value = 1, message = "Quantity must be at least 1")
    private int quantity;

    // Getters and Setters...
    public String getUserId() { return userId; }
    public String getIsbn() { return isbn; }
    public int getQuantity() { return quantity; }
}