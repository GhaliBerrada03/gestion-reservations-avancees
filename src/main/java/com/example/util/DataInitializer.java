package com.example.util;

import com.example.*;
import javax.persistence.EntityManager;
import java.time.LocalDateTime;

public class DataInitializer {

    public static void initializeTestData(EntityManager em) {
        em.getTransaction().begin();

        try {
            // Création des équipements
            Equipement projecteur = new Equipement("Projecteur", "Projecteur HD");
            Equipement ecran = new Equipement("Écran interactif", "Écran tactile 65 pouces");
            Equipement visioconference = new Equipement("Système de visioconférence", "Système complet avec caméra HD");

            em.persist(projecteur);
            em.persist(ecran);
            em.persist(visioconference);

            // Création des utilisateurs
            Utilisateur user1 = new Utilisateur("Dupont", "Jean", "jean.dupont@example.com");
            Utilisateur user2 = new Utilisateur("Martin", "Sophie", "sophie.martin@example.com");

            em.persist(user1);
            em.persist(user2);

            // Création des salles
            Salle salle1 = new Salle("Salle A101", 30);
            salle1.setDescription("Salle de réunion standard");
            salle1.setBatiment("Bâtiment A");
            salle1.setEtage(1);
            salle1.addEquipement(projecteur);

            Salle salle2 = new Salle("Salle B202", 15);
            salle2.setDescription("Petite salle de réunion");
            salle2.setBatiment("Bâtiment B");
            salle2.setEtage(2);
            salle2.addEquipement(ecran);

            Salle salle3 = new Salle("Salle C303", 50);
            salle3.setDescription("Grande salle de conférence");
            salle3.setBatiment("Bâtiment C");
            salle3.setEtage(3);
            salle3.addEquipement(projecteur);
            salle3.addEquipement(visioconference);

            Salle salle4 = new Salle("Salle A202", 20);
            salle4.setDescription("Salle de formation");
            salle4.setBatiment("Bâtiment A");
            salle4.setEtage(2);
            salle4.addEquipement(projecteur);
            salle4.addEquipement(ecran);

            Salle salle5 = new Salle("Salle B303", 40);
            salle5.setDescription("Salle polyvalente");
            salle5.setBatiment("Bâtiment B");
            salle5.setEtage(3);
            salle5.addEquipement(visioconference);

            em.persist(salle1);
            em.persist(salle2);
            em.persist(salle3);
            em.persist(salle4);
            em.persist(salle5);

            // Création des résevations
            LocalDateTime mainNow = LocalDateTime.now();

            // Réservation pour salle1
            Reservation res1 = new Reservation(
                    mainNow.plusDays(1).withHour(9).withMinute(0),
                    mainNow.plusDays(1).withHour(11).withMinute(0),
                    "Réunion d'équipe");
            res1.setUtilisateur(user1);
            res1.setSalle(salle1);

            // Réservation pour salle2
            Reservation res2 = new Reservation(
                    mainNow.plusDays(2).withHour(14).withMinute(0),
                    mainNow.plusDays(2).withHour(16).withMinute(0),
                    "Entretien");
            res2.setUtilisateur(user2);
            res2.setSalle(salle2);

            // Réservation pour salle3
            Reservation res3 = new Reservation(
                    mainNow.plusDays(3).withHour(10).withMinute(0),
                    mainNow.plusDays(3).withHour(12).withMinute(0),
                    "Présentation client");
            res3.setUtilisateur(user1);
            res3.setSalle(salle3);

            em.persist(res1);
            em.persist(res2);
            em.persist(res3);

            em.getTransaction().commit();
            System.out.println("Données de test initialisées avec succès !");
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }
}
