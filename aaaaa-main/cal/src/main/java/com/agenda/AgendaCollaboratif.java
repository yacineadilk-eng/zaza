package com.agenda;

import com.agenda.view.AgendaView;
import com.agenda.view.LoginDialog;
import javax.swing.SwingUtilities;

public class AgendaCollaboratif {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginDialog login = new LoginDialog(null);
            login.setVisible(true);
            if (login.isAuthenticated()) {
                new AgendaView();
            } else {
                // Fermeture si l'utilisateur annule sans se connecter
                System.exit(0);
            }
        });
    }
}