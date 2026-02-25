package org.bookstore.model;

import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;

public class CirclePointsGenerator {

    public record Coordinate(double longitude, double latitude) {
        @Override
        public String toString() {
            return String.format("Lon: %.6f, Lat: %.6f", longitude, latitude);
        }
    }

    // פונקציה להוספת מטרים לקואורדינטות GPS (הקירוב עובד מעולה למרחקים קצרים)
    public static Coordinate addMetersToGPS(double lon, double lat, double dxMeters, double dyMeters) {
        // רדיוס כדור הארץ בקו המשווה בערך 6,378,137 מטרים
        double latOffset = dyMeters / 111320.0; // כל מעלת רוחב היא בערך 111.32 ק"מ
        double lonOffset = dxMeters / (111320.0 * Math.cos(Math.toRadians(lat)));

        return new Coordinate(lon + lonOffset, lat + latOffset);
    }

    public static List<Coordinate> generateAndFilterPoints(
            double centerLon,
            double centerLat,
            double radius,
            double bufferDistance,
            int numberOfPoints,
            Path2D.Double forbiddenArea) {

        List<Coordinate> validPoints = new ArrayList<>();
        double totalDistanceMeters = radius + bufferDistance;
        double angleIncrement = 360.0 / numberOfPoints;

        for (int i = 0; i < numberOfPoints; i++) {
            // נמיר לאזימוט אמיתי (אופציונלי, אבל יותר נכון גיאוגרפית)
            // באזימוט: צפון הוא 0, והזווית עולה עם כיוון השעון
            double azimuthDegrees = i * angleIncrement;

            // המרה מאזימוט לזווית מתמטית כדי ש-Sin/Cos יעבדו נכון
            double mathAngleDegrees = 90 - azimuthDegrees;
            double angleRadians = Math.toRadians(mathAngleDegrees);

            // חישוב התזוזה במטרים על ציר X וציר Y
            double dxMeters = totalDistanceMeters * Math.cos(angleRadians);
            double dyMeters = totalDistanceMeters * Math.sin(angleRadians);

            // יצירת הנקודה החדשה (הוספת המטרים ל-GPS)
            Coordinate newPoint = addMetersToGPS(centerLon, centerLat, dxMeters, dyMeters);

            // בדיקה האם הנקודה נמצאת *מחוץ* לאזור האסור (המרובע)
            if (!forbiddenArea.contains(newPoint.longitude(), newPoint.latitude())) {
                validPoints.add(newPoint);
            } else {
                System.out.println("Filtered out point at Azimuth " + azimuthDegrees + " (Inside polygon)");
            }
        }

        return validPoints;
    }

    public static void main(String[] args) {
        // דוגמה לשימוש
        double centerLon = 34.868625;
        double centerLat = 32.288926;
        double radius = 100.0;
        double offset = 10.0;
        int pointsCount = 12;

// הגדרת המרובע "האסור" (האזור שבו האדם נמצא)
        // כאן אתה מזין את הקואורדינטות (קודקודי המרובע) מהעולם האמיתי
        Path2D.Double forbiddenArea = new Path2D.Double();
        forbiddenArea.moveTo(34.8670, 32.2880); // נקודה שמאלית תחתונה
        forbiddenArea.lineTo(34.8690, 32.2880); // ימנית תחתונה
        forbiddenArea.lineTo(34.8690, 32.2895); // ימנית עליונה
        forbiddenArea.lineTo(34.8670, 32.2895); // שמאלית עליונה
        forbiddenArea.closePath(); // סגירת המרובע

        List<Coordinate> validGreenPoints = generateAndFilterPoints(
                centerLon, centerLat, radius, offset, pointsCount, forbiddenArea);

        System.out.println("\nValid Generated Points:");
        for (Coordinate point : validGreenPoints) {
            System.out.println(point);
        }
    }
}


