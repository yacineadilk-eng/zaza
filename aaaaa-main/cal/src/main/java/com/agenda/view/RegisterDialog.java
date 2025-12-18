package com.agenda.view;

import com.agenda.model.User;
import com.agenda.persistence.JsonStorage;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Comparator;
import java.util.List;

/**
 * Fenêtre d'inscription : nom, email, mot de passe, rôle (admin / user).
 */
public class RegisterDialog extends JDialog {

    private JTextField nomField;
    private JTextField emailField;
    private JPasswordField passwordField;

    public RegisterDialog(JFrame parent) {
        super(parent, "Inscription", true);
        setSize(450, 300);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(new Color(0xF5F2E8));
        main.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("🧾 Créer un compte");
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

        // Nom
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        JLabel lblNom = new JLabel("Nom complet :");
        lblNom.setFont(new Font("Segoe UI", Font.BOLD, 13));
        form.add(lblNom, gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        nomField = new JTextField();
        nomField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        form.add(nomField, gbc);

        // Email
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel lblEmail = new JLabel("Email :");
        lblEmail.setFont(new Font("Segoe UI", Font.BOLD, 13));
        form.add(lblEmail, gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        emailField = new JTextField();
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        form.add(emailField, gbc);

        // Mot de passe
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        JLabel lblPass = new JLabel("Mot de passe :");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 13));
        form.add(lblPass, gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        form.add(passwordField, gbc);

        main.add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        buttons.setBackground(new Color(0xF5F2E8));

        JButton cancelBtn = new JButton("Annuler");
        JButton saveBtn = new JButton("Créer");

        styleSecondaryButton(cancelBtn);
        stylePrimaryButton(saveBtn);

        cancelBtn.addActionListener(e -> dispose());
        saveBtn.addActionListener(e -> doRegister());

        buttons.add(cancelBtn);
        buttons.add(saveBtn);

        main.add(buttons, BorderLayout.SOUTH);
        setContentPane(main);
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

    private void doRegister() {
        String nom = nomField.getText().trim();
        String email = emailField.getText().trim();
        String pass = new String(passwordField.getPassword());

        if (nom.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Nom, email et mot de passe sont obligatoires.",
                    "Champs manquants",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<User> users = JsonStorage.loadUsers();

        // Empêcher d'utiliser l'email réservé à l'admin
        String adminEmail = "yacineadilk@gmail.com";
        if (email.equalsIgnoreCase(adminEmail)) {
            JOptionPane.showMessageDialog(this,
                    "Cet email est réservé au compte administrateur.",
                    "Inscription",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean emailExiste = users.stream().anyMatch(u -> email.equalsIgnoreCase(u.getEmail()));
        if (emailExiste) {
            JOptionPane.showMessageDialog(this,
                    "Cet email est déjà utilisé.",
                    "Inscription",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int nextId = users.stream().map(User::getId).max(Comparator.naturalOrder()).orElse(0) + 1;
        User u = new User();
        u.setId(nextId);
        u.setNom(nom);
        u.setEmail(email);
        u.setPassword(pass);
        // Tous les comptes créés ici sont des utilisateurs simples
        u.setRole("user");

        users.add(u);
        JsonStorage.saveUsers(users);

        JOptionPane.showMessageDialog(this,
                "Compte créé avec succès.",
                "Inscription",
                JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }
}


