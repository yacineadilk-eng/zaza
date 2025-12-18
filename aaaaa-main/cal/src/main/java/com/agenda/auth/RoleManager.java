package com.agenda.auth;

import java.util.Arrays;
import java.util.List;

public class RoleManager {
    /**
     * Rôles possibles :
     * - USER  : utilisateur simple (peut créer/voir ses événements, voir ceux partagés avec lui)
     * - ADMIN : administrateur (droits étendus)
     * - VISITOR : alias historique utilisé dans l'ancien code, mappé sur USER
     */
    public enum Role { USER, ADMIN, VISITOR }

    private static Role currentRole = Role.USER;
    private static String currentUserName = "Invité";
    private static int currentUserId = -1;

    // Liste d'admins historiques, utilisée par l'ancienne interface RoleDialog / AgendaForm
    public static final List<String> ADMIN_LIST = Arrays.asList(
            "Ali Paychen",
            "Yacine Kadaoui",
            "Manel Ikene",
            "Zaza Khlifaoui"
    );

    public static void set(Role role, int userId, String userName) {
        currentRole = role != null ? role : Role.USER;
        currentUserId = userId;
        currentUserName = userName != null ? userName : "Invité";
    }

    /**
     * Surcharge pour compatibilité avec l'ancien code qui ne passait pas l'id utilisateur.
     * Utilise -1 comme id "inconnu".
     */
    public static void set(Role role, String userName) {
        set(role, -1, userName);
    }

    public static boolean isAdmin() {
        return currentRole == Role.ADMIN;
    }

    public static boolean isUser() {
        return currentRole == Role.USER || currentRole == Role.VISITOR;
    }

    // ----- Compatibilité avec l'ancien code -----

    /** Ancien nom : le "visiteur" est traité comme un simple utilisateur non-admin. */
    public static boolean isVisitor() {
        return !isAdmin();
    }

    /** Ancien nom utilisé dans plusieurs classes de vue. */
    public static String getCurrentUser() {
        return currentUserName;
    }

    // ----- Accès aux infos utilisateur courant -----

    public static int getCurrentUserId() {
        return currentUserId;
    }

    public static String getCurrentUserName() {
        return currentUserName;
    }
}
