package org.bookstore.controller;

import org.bookstore.dto.OrderRequest;
import org.bookstore.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    // ה-@Valid מפעיל את הוולידציות התחביריות מה-DTO עוד לפני שהקוד רץ
    public ResponseEntity<String> createOrder(@Valid @RequestBody OrderRequest request) {
        try {
            orderService.processOrder(request);
            return ResponseEntity.ok("Order placed successfully for user: " + request.getUserId());
        } catch (IllegalStateException | IllegalArgumentException e) {
            // טיפול בשגיאות מהוולידציה העסקית או מהנעילות
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}