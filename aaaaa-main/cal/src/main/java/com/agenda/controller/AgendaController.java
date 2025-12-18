package com.agenda.controller;

import com.agenda.auth.RoleManager;
import com.agenda.model.Agenda;
import com.agenda.persistence.JsonStorage;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class AgendaController {
    private final List<Agenda> evenements = new ArrayList<>();
    private final AtomicInteger idGenerator = new AtomicInteger(0);

    public AgendaController() {
        // Charger depuis events.json
        List<Agenda> loaded = JsonStorage.loadEvents();
        evenements.addAll(loaded);
        int maxId = evenements.stream()
                .map(Agenda::getEventId)
                .max(Comparator.naturalOrder())
                .orElse(0);
        idGenerator.set(maxId);
    }

    public void ajouterEvenement(Agenda evt) {
        if (evt == null) return;
        if (evt.getEventId() == 0) {
            evt.setEventId(idGenerator.incrementAndGet());
        }
        // Attribuer le créateur si non défini
        if (evt.getCreateurId() == 0) {
            evt.setCreateurId(RoleManager.getCurrentUserId());
        }
        evenements.add(evt);
        sauvegarder();
    }

    public void supprimerEvenement(LocalDate date, String titre) {
        evenements.removeIf(e -> e.getDate() != null
                && e.getDate().equals(date)
                && e.getTitre() != null
                && e.getTitre().equalsIgnoreCase(titre));
        sauvegarder();
    }

    /**
     * Retourne les événements visibles pour l'utilisateur connecté :
     * - Admin : tous les événements
     * - User  : ses événements + ceux partagés avec lui
     */
    public List<Agenda> getEvenements() {
        int currentId = RoleManager.getCurrentUserId();
        boolean isAdmin = RoleManager.isAdmin();
        List<Agenda> visibles = new ArrayList<>();
        for (Agenda e : evenements) {
            if (isAdmin) {
                visibles.add(e);
            } else {
                if (e.getCreateurId() == currentId) {
                    visibles.add(e);
                } else if (e.getPartageAvec() != null && e.getPartageAvec().contains(currentId)) {
                    visibles.add(e);
                }
            }
        }
        return visibles;
    }

    public List<Agenda> getEvenementsDuJour(LocalDate date) {
        List<Agenda> duJour = new ArrayList<>();
        for (Agenda evt : getEvenements()) {
            if (evt.getDate() != null && evt.getDate().equals(date)) {
                duJour.add(evt);
            }
        }
        duJour.sort((a, b) -> {
            String h1 = a.getHeure() != null ? a.getHeure() : "00:00";
            String h2 = b.getHeure() != null ? b.getHeure() : "00:00";
            return h1.compareTo(h2);
        });
        return duJour;
    }

    /**
     * Modifie un événement identifié par sa date et son titre.
     * Retourne true si un événement a été trouvé et modifié.
     */
    public boolean modifierEvenement(LocalDate ancienneDate, String ancienTitre, Agenda evenementMisAJour) {
        // 1) Cas nominal: retrouver par ancienne date+titre
        for (Agenda e : evenements) {
            if (e.getDate() != null && e.getDate().equals(ancienneDate)
                    && e.getTitre() != null && e.getTitre().equalsIgnoreCase(ancienTitre)) {
                e.setTitre(evenementMisAJour.getTitre());
                e.setDate(evenementMisAJour.getDate());
                e.setHeure(evenementMisAJour.getHeure());
                e.setResponsable(evenementMisAJour.getResponsable());
                e.setDescription(evenementMisAJour.getDescription());
                e.setParticipants(evenementMisAJour.getParticipants());
                e.setPartageAvec(evenementMisAJour.getPartageAvec());
                sauvegarder();
                return true;
            }
        }

        // 2) Fallback: si le formulaire a modifié l'objet original (même référence),
        // alors l'événement est déjà à jour; retourner true pour ne pas considérer l'opération échouée
        for (Agenda e : evenements) {
            if (e == evenementMisAJour) {
                sauvegarder();
                return true;
            }
        }

        // 3) Fallback supplémentaire: si l'événement mis à jour correspond exactement à
        // un élément de la liste par valeur (date+titre), considérer réussi
        for (Agenda e : evenements) {
            if (e.getDate() != null && e.getTitre() != null &&
                    evenementMisAJour.getDate() != null && evenementMisAJour.getTitre() != null &&
                    e.getDate().equals(evenementMisAJour.getDate()) &&
                    e.getTitre().equalsIgnoreCase(evenementMisAJour.getTitre())) {
                e.setHeure(evenementMisAJour.getHeure());
                e.setResponsable(evenementMisAJour.getResponsable());
                e.setDescription(evenementMisAJour.getDescription());
                e.setParticipants(evenementMisAJour.getParticipants());
                e.setPartageAvec(evenementMisAJour.getPartageAvec());
                sauvegarder();
                return true;
            }
        }

        return false;
    }

    public void sauvegarder() {
        JsonStorage.saveEvents(evenements);
    }
}