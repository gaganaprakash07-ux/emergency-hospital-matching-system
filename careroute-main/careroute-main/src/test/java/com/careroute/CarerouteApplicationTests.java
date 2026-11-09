package com.careroute;

import com.careroute.service.MatchingService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CareRouteApplicationTests {

    /**
     * Verifies that the Spring Boot application context, 
     * JPA entities, repositories, and controllers initialize without errors.
     */
    @Test
    @DisplayName("Spring Application Context loads successfully")
    void contextLoads() {
    }

    /**
     * Verifies that the Haversine geo-spatial formula correctly calculates 
     * distance between a patient GPS location and a hospital.
     */
    @Test
    @DisplayName("Haversine geo-spatial formula calculates realistic hospital distance")
    void testHaversineDistanceCalculation() {
        // Point 1: Silk Board (Sample Patient Location: 12.9172, 77.6228)
        // Point 2: CityCare Multispeciality Hospital (12.9719, 77.6011)
        double patientLat = 12.9172;
        double patientLng = 77.6228;
        double hospitalLat = 12.9719;
        double hospitalLng = 77.6011;

        double distance = MatchingService.calculateHaversineDistance(patientLat, patientLng, hospitalLat, hospitalLng);

        // Distance between Silk Board and Residency Road is approx 6.5 - 7.0 km
        assertTrue(distance >= 6.0 && distance <= 7.5, 
                "Distance between Silk Board and CityCare should be around 6.5 to 7.0 km");
    }

    /**
     * Verifies that identical coordinates return 0.0 km.
     */
    @Test
    @DisplayName("Zero distance for identical patient and hospital GPS coordinates")
    void testZeroDistanceIdenticalCoordinates() {
        double lat = 12.9719;
        double lon = 77.6011;

        double distance = MatchingService.calculateHaversineDistance(lat, lon, lat, lon);

        assertEquals(0.0, distance, 0.001, "Distance between identical points must be zero");
    }
}
