package org.bookstore.security;

import org.springframework.stereotype.Component;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class UserActionLocker {

    // מילון ששומר אילו משתמשים כרגע באמצע פעולה
    // ה-Value לא באמת משנה לנו, אנחנו רק צריכים את ה-Key (ה-userId)
    private final ConcurrentHashMap<String, Boolean> activeUsers = new ConcurrentHashMap<>();

    /**
     * נועל את המשתמש.
     * @return true אם המשתמש ננעל בהצלחה (לא היה נעול קודם). false אם הוא כבר באמצע פעולה.
     */
    public boolean lockUser(String userId) {
        // putIfAbsent מחזיר null אם הערך הוכנס בהצלחה (כלומר ה-Key לא היה קיים קודם)
        // אם הוא מחזיר משהו, סימן שהמשתמש כבר קיים במילון והוא נעול.
        return activeUsers.putIfAbsent(userId, Boolean.TRUE) == null;
    }

    /**
     * משחרר את נעילת המשתמש.
     */
    public void unlockUser(String userId) {
        activeUsers.remove(userId);
    }
}