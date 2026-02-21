package org.bookstore.repository;

import org.bookstore.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, String> {
    // Spring Data JPA מייצר את השאילתות אוטומטית.
    // ה-@Version ב-Entity דואג לנעילה האופטימית לבד!
}