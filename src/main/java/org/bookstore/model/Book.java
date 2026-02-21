package org.bookstore.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Version;
import jakarta.validation.constraints.Min;
import lombok.Getter;

@Entity
public class Book {

    // Getters and Setters...
    @Getter
    @Id
    private String isbn;

    private String title;

    // ולידציית DB - מונע שמירה של מלאי שלילי ברמת מסד הנתונים
    @Min(value = 0, message = "Stock cannot be negative")
    private int stock;

    // Optimistic Locking - מונע Race Conditions מול ה-DB
    @Version
    private Long version;

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public String getTitle() {
        return title;
    }
}