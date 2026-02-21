package org.bookstore.monitor;

import org.springframework.stereotype.Component;
import java.util.concurrent.Semaphore;

@Component
public class ConnectionMonitor {

    private final Semaphore semaphore;

    // בנאי ברירת מחדל ש-Spring יפעיל
    public ConnectionMonitor() {
        this(100); // נניח 100 חיבורים מקסימליים כברירת מחדל
    }

    public ConnectionMonitor(int maxConnections) {
        this.semaphore = new Semaphore(maxConnections);
    }

    /**
     * מנסה לתפוס חיבור פנוי באופן לא חוסם (Non-blocking).
     */
    public boolean tryAcquire() {
        // הפונקציה המובנית שעושה הכל בצורה אטומית ובטוחה
        return semaphore.tryAcquire();
    }

    /**
     * משחרר את החיבור.
     */
    public void release() {
        semaphore.release();
    }
}