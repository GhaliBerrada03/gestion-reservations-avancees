package com.example;

import com.example.repository.SalleRepositoryImpl;
import com.example.service.SalleService;
import com.example.service.SalleServiceImpl;
import com.example.util.PaginationResult;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class App {
    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("gestion-reservations");
        EntityManager em = emf.createEntityManager();

        try {
            SalleService service = new SalleServiceImpl(em, new SalleRepositoryImpl(em));


            runAvailabilityTests(service);
            runSearchTests(service);
            runPaginationTests(service);

        } finally {
            em.close();
            emf.close();
        }
    }

    private static void runAvailabilityTests(SalleService service) {
        System.out.println("\n--- [AVAILABILITY TESTS] ---");
        LocalDateTime now = LocalDateTime.now();

        // Slot 1: Reserved tomorrow (salle1)
        LocalDateTime start1 = now.plusDays(1).withHour(9).withMinute(0);
        LocalDateTime end1 = now.plusDays(1).withHour(11).withMinute(0);
        displayRooms("Reserved slot (tomorrow 9-11h):", service.findAvailableRooms(start1, end1));

        // Slot 2: Far future
        LocalDateTime start2 = now.plusDays(5).withHour(14).withMinute(0);
        LocalDateTime end2 = now.plusDays(5).withHour(16).withMinute(0);
        displayRooms("Future slot (5 days from now):", service.findAvailableRooms(start2, end2));
    }

    private static void runSearchTests(SalleService service) {
        System.out.println("\n--- [CRITERIA SEARCH TESTS] ---");

        Map<String, Object> c1 = new HashMap<>();
        c1.put("capaciteMin", 30);
        displayRooms("Capacity >= 30:", service.searchRooms(c1));

        Map<String, Object> c2 = new HashMap<>();
        c2.put("batiment", "Bâtiment A");
        displayRooms("Building A:", service.searchRooms(c2));

        Map<String, Object> c3 = new HashMap<>();
        c3.put("capaciteMin", 20);
        c3.put("capaciteMax", 40);
        c3.put("etage", 2);
        displayRooms("Between 20-40 capacity at Floor 2:", service.searchRooms(c3));
    }

    private static void runPaginationTests(SalleService service) {
        System.out.println("\n--- [PAGINATION TESTS] ---");
        int pageSize = 2;

        int totals = service.getTotalPages(pageSize);
        System.out.println("Total pages available: " + totals);

        for (int p = 1; p <= totals; p++) {
            System.out.println("\nDisplaying Page " + p + ":");
            for (Salle s : service.getPaginatedRooms(p, pageSize)) {
                System.out.println("  > " + s.getNom() + " [" + s.getBatiment() + "]");
            }
        }

        PaginationResult<Salle> result = new PaginationResult<>(
                service.getPaginatedRooms(1, pageSize), 1, pageSize, service.getAllRooms().size());
        System.out.println(
                "\nMetadata check: Total Items = " + result.getTotalItems() + ", Has Next = " + result.hasNext());
    }

    private static void displayRooms(String header, List<Salle> rooms) {
        System.out.println(header);
        if (rooms.isEmpty()) {
            System.out.println("  (None found)");
        } else {
            for (Salle r : rooms) {
                System.out.println("  - " + r.getNom() + " (Cap: " + r.getCapacite() + ")");
            }
        }
    }
}
