package com.agenda.service;

import com.agenda.auth.RoleManager;
import com.agenda.model.Agenda;
import com.agenda.model.Notification;
import com.agenda.model.User;
import com.agenda.persistence.JsonStorage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service centralisé pour le partage d'événements et la création
 * des notifications associées.
 */
public class SharingService {

    /**
     * Met à jour l'événement (partageAvec) et crée les notifications
     * pour chaque utilisateur sélectionné.
     *
     * @param evt         événement à partager (déjà présent dans la liste d'événements)
     * @param userNames   noms complets sélectionnés dans la boîte de dialogue
     */
    public static void partagerEvenement(Agenda evt, List<String> userNames) {
        if (evt == null || userNames == null || userNames.isEmpty()) {
            return;
        }

        List<User> allUsers = JsonStorage.loadUsers();
        List<Integer> destinataires = new ArrayList<>();

        for (String name : userNames) {
            for (User u : allUsers) {
                if (name.equalsIgnoreCase(u.getNom())) {
                    destinataires.add(u.getId());
                    break;
                }
            }
        }

        if (destinataires.isEmpty()) {
            return;
        }

        // Mettre à jour la liste partageAvec de l'événement
        List<Integer> partageAvec = evt.getPartageAvec();
        if (partageAvec == null) {
            partageAvec = new ArrayList<>();
            evt.setPartageAvec(partageAvec);
        }
        for (Integer id : destinataires) {
            if (!partageAvec.contains(id)) {
                partageAvec.add(id);
            }
        }

        // Créer les notifications
        List<Notification> notifList = JsonStorage.loadNotifications();
        int nextId = notifList.stream()
                .map(Notification::getNotifId)
                .max(Comparator.naturalOrder())
                .orElse(0) + 1;

        String auteur = RoleManager.getCurrentUserName();
        String titre = evt.getTitre() != null ? evt.getTitre() : "(sans titre)";

        for (Integer userId : destinataires) {
            Notification n = new Notification();
            n.setNotifId(nextId++);
            n.setUserId(userId);
            n.setLu(false);
            n.setMessage(auteur + " a partagé l'événement '" + titre + "' avec vous");
            notifList.add(n);
        }

        JsonStorage.saveNotifications(notifList);
        JsonStorage.saveEvents(JsonStorage.loadEvents()); // assurer la persistance globale
    }

    /**
     * Renvoie une description compacte des noms sélectionnés (pour affichage).
     */
    public static String joinNames(List<String> names) {
        if (names == null || names.isEmpty()) {
            return "(aucun)";
        }
        return names.stream().collect(Collectors.joining(", "));
    }
}





