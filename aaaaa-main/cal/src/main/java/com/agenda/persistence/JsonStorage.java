package com.agenda.persistence;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.agenda.model.User;
import com.agenda.model.Agenda;
import com.agenda.model.Notification;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Utilitaire simple pour lire / écrire les fichiers JSON :
 * - users.json
 * - events.json
 * - notifications.json
 *
 * Les fichiers sont créés automatiquement s'ils n'existent pas encore.
 */
public class JsonStorage {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static final String USERS_FILE = "users.json";
    private static final String EVENTS_FILE = "events.json";
    private static final String NOTIFS_FILE = "notifications.json";

    private static File resolve(String fileName) {
        // Fichiers au niveau du module "cal" (là où est lancé le jar)
        return new File(fileName);
    }

    // ---------- USERS ----------

    public static List<User> loadUsers() {
        File f = resolve(USERS_FILE);
        List<User> users = new ArrayList<>();
        if (f.exists()) {
            try {
                users = MAPPER.readValue(f, new TypeReference<List<User>>() {});
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        // S'assurer qu'il existe un compte admin fixe dans le fichier
        String adminEmail = "yacineadilk@gmail.com";
        boolean hasAdmin = users.stream().anyMatch(u -> adminEmail.equalsIgnoreCase(u.getEmail()));
        if (!hasAdmin) {
            User admin = new User();
            admin.setId(1);
            admin.setNom("Administrateur");
            admin.setEmail(adminEmail);
            admin.setPassword("yacine77");
            admin.setRole("admin");
            users.add(admin);
            saveUsers(users);
        }

        return users;
    }

    public static void saveUsers(List<User> users) {
        File f = resolve(USERS_FILE);
        try {
            MAPPER.writerWithDefaultPrettyPrinter().writeValue(f, users);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ---------- EVENTS ----------

    public static List<Agenda> loadEvents() {
        File f = resolve(EVENTS_FILE);
        if (!f.exists()) {
            return new ArrayList<>();
        }
        try {
            return MAPPER.readValue(f, new TypeReference<List<Agenda>>() {});
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public static void saveEvents(List<Agenda> events) {
        File f = resolve(EVENTS_FILE);
        try {
            MAPPER.writerWithDefaultPrettyPrinter().writeValue(f, events);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ---------- NOTIFICATIONS ----------

    public static List<Notification> loadNotifications() {
        File f = resolve(NOTIFS_FILE);
        if (!f.exists()) {
            return new ArrayList<>();
        }
        try {
            return MAPPER.readValue(f, new TypeReference<List<Notification>>() {});
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public static void saveNotifications(List<Notification> notifications) {
        File f = resolve(NOTIFS_FILE);
        try {
            MAPPER.writerWithDefaultPrettyPrinter().writeValue(f, notifications);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}


