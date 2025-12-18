package com.agenda.view;

import com.agenda.auth.RoleManager;
import com.agenda.model.User;
import com.agenda.persistence.JsonStorage;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Fenêtre de connexion simple (email + mot de passe)
 * avec lien vers l'inscription.
 */
public class LoginDialog extends JDialog {

    private boolean authenticated = false;

    private JTextField emailField;
    private JPasswordField passwordField;

    public LoginDialog(JFrame parent) {
        super(parent, "Connexion", true);
        setSize(420, 260);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(new Color(0xF5F2E8));
        main.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("🔐 Connexion à PlannerPro");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(0x654321));
        main.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 210, 210)),
                new EmptyBorder(15, 15, 15, 15)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Email
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        JLabel lblEmail = new JLabel("Email :");
        lblEmail.setFont(new Font("Segoe UI", Font.BOLD, 13));
        form.add(lblEmail, gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        emailField = new JTextField();
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        form.add(emailField, gbc);

        // Mot de passe
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel lblPass = new JLabel("Mot de passe :");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 13));
        form.add(lblPass, gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        form.add(passwordField, gbc);

        main.add(form, BorderLayout.CENTER);

        // Boutons
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        buttons.setBackground(new Color(0xF5F2E8));

        JButton registerBtn = new JButton("Inscription");
        JButton loginBtn = new JButton("Connexion");

        stylePrimaryButton(loginBtn);
        styleSecondaryButton(registerBtn);

        registerBtn.addActionListener(e -> openRegister());
        loginBtn.addActionListener(e -> doLogin());

        buttons.add(registerBtn);
        buttons.add(loginBtn);

        main.add(buttons, BorderLayout.SOUTH);
        setContentPane(main);
            registerBtn.setEnabled(true); // S'assurer qu'il est activé
            registerBtn.setVisible(true); // S'assurer qu'il est visible
            registerBtn.requestFocusInWindow(); // Forcer le focus sur le bouton
    }

    private void stylePrimaryButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(new Color(0x8B5E34));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void styleSecondaryButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setBackground(Color.WHITE);
        btn.setForeground(new Color(0x8B5E34));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(new Color(0x8B5E34)));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void openRegister() {
        RegisterDialog dlg = new RegisterDialog((JFrame) getParent());
        dlg.setVisible(true);
        // Pas de logique supplémentaire ici : l'inscription écrit déjà dans users.json
    }

    private void doLogin() {
        String email = emailField.getText().trim();
        String pass = new String(passwordField.getPassword());

        if (email.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Merci de saisir l'email et le mot de passe.",
                    "Champs obligatoires", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Admin unique (identifiants fixés)
        String adminEmail = "yacineadilk@gmail.com";
        String adminPass = "yacine77";
        if (email.equalsIgnoreCase(adminEmail) && pass.equals(adminPass)) {
            // Id fixe pour l'admin
            RoleManager.set(RoleManager.Role.ADMIN, 1, "Administrateur");
            authenticated = true;
            dispose();
            return;
        }

        // Sinon : recherche dans users.json -> utilisateur simple
        List<User> users = JsonStorage.loadUsers();
        for (User u : users) {
            if (email.equalsIgnoreCase(u.getEmail()) && pass.equals(u.getPassword())) {
                RoleManager.set(RoleManager.Role.USER, u.getId(), u.getNom());
                authenticated = true;
                dispose();
                return;
            }
        }

        JOptionPane.showMessageDialog(this,
                "Identifiants incorrects. Veuillez réessayer.",
                "Connexion échouée",
                JOptionPane.ERROR_MESSAGE);
    }

    public boolean isAuthenticated() {
        return authenticated;
    }
}


