package org.bookstore.filter;

import org.bookstore.monitor.ConnectionMonitor;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class RateLimitFilter implements Filter {

    private final ConnectionMonitor monitor; // המוניטור שלך!

    public RateLimitFilter(ConnectionMonitor monitor) {
        this.monitor = monitor;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        // שימוש במוניטור שכתבת כדי להגן על השרת
        if (monitor.tryAcquire()) {
            try {
                chain.doFilter(request, response); // הכל תקין, מעביר לקונטרולר
            } finally {
                monitor.release(); // חובה לשחרר תמיד
            }
        } else {
            // השרת עמוס מדי, דוחה את הבקשה מיד
            HttpServletResponse httpResponse = (HttpServletResponse) response;
            httpResponse.setStatus(429);
            httpResponse.getWriter().write("Server is too busy. Try again later.");
        }
    }
}