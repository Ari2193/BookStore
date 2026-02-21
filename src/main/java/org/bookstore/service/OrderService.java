package org.bookstore.service;

import org.bookstore.dto.OrderRequest;
import org.bookstore.model.Book;
import org.bookstore.repository.BookRepository;
import org.bookstore.security.UserActionLocker;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final BookRepository bookRepository;
    private final UserActionLocker userLocker; // המחלקה שלך!

    public OrderService(BookRepository bookRepository, UserActionLocker userLocker) {
        this.bookRepository = bookRepository;
        this.userLocker = userLocker;
    }

    @Transactional
    public void processOrder(OrderRequest request) {
        String userId = request.getUserId();

        // 1. שימוש במנעול שלך למניעת כפילויות בקשות מאותו משתמש
        if (!userLocker.lockUser(userId)) {
            throw new IllegalStateException("User " + userId + " is already processing an order.");
        }

        try {
            // 2. שליפת הספר
            Book book = bookRepository.findById(request.getIsbn())
                    .orElseThrow(() -> new IllegalArgumentException("Book not found"));

            // 3. ולידציה עסקית
            if (book.getStock() < request.getQuantity()) {
                throw new IllegalStateException("Not enough stock available for book: " + book.getTitle());
            }

            // 4. עדכון המלאי
            book.setStock(book.getStock() - request.getQuantity());

            // 5. שמירה (ה-@Version בודק שאף אחד לא שינה את השורה במקביל)
            bookRepository.save(book);

        } finally {
            // 6. חובה לשחרר את המשתמש בכל מצב (גם אם נזרקה שגיאה)
            userLocker.unlockUser(userId);
        }
    }
}