package com.agenda.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Représente un événement dans l'agenda.
 * En plus des champs existants, on ajoute :
 * - eventId      : identifiant unique de l'événement
 * - createurId   : id de l'utilisateur créateur
 * - partageAvec  : liste d'id des utilisateurs avec qui l'événement est partagé
 */
public class Agenda {
    private int eventId;
    private String titre;
    private LocalDate date;
    private String heure;
    private String responsable;
    private String description;
    private ArrayList<String> participants;

    private int createurId;
    private List<Integer> partageAvec = new ArrayList<>();

    public Agenda() {
        this.participants = new ArrayList<>();
    }

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getHeure() { return heure; }
    public void setHeure(String heure) { this.heure = heure; }

    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public ArrayList<String> getParticipants() { return participants; }
    public void setParticipants(ArrayList<String> participants) { this.participants = participants; }

    public int getCreateurId() {
        return createurId;
    }

    public void setCreateurId(int createurId) {
        this.createurId = createurId;
    }

    public List<Integer> getPartageAvec() {
        return partageAvec;
    }

    public void setPartageAvec(List<Integer> partageAvec) {
        this.partageAvec = partageAvec;
    }
}
