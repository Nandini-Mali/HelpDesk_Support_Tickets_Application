package com.nexora.helpdesk.desktop.ui;

import java.awt.*;
import java.util.Arrays;

import javax.swing.*;

import com.nexora.helpdesk.desktop.api.ApiClient;

public class RegisterFrame extends JFrame {

    private JTextField nameField;
    private JTextField emailField;

    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;

    private JButton registerButton;
    private JButton loginButton;

    private final ApiClient api = new ApiClient();

    public RegisterFrame() {

        setTitle("HelpDesk - User Registration");
        setSize(450, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel mainPanel =
                new JPanel(new GridBagLayout());

        mainPanel.setBackground(Color.WHITE);

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 25, 15, 25)
        );

        GridBagConstraints gbc =
                new GridBagConstraints();

        gbc.insets = new Insets(7, 12, 7, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        // Heading
        JLabel titleLabel =
                new JLabel("Create Account");

        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 25)
        );

        titleLabel.setForeground(
                new Color(40, 100, 200)
        );

        titleLabel.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        mainPanel.add(titleLabel, gbc);

        // Full Name
        addLabel(mainPanel, gbc, "Full Name:", 1);

        nameField = new JTextField(20);
        addField(mainPanel, gbc, nameField, 2);

        // Email
        addLabel(mainPanel, gbc, "Email:", 3);

        emailField = new JTextField(20);
        addField(mainPanel, gbc, emailField, 4);

        // Password
        addLabel(mainPanel, gbc, "Password:", 5);

        passwordField = new JPasswordField(20);
        addField(mainPanel, gbc, passwordField, 6);

        // Confirm Password
        addLabel(mainPanel, gbc, "Confirm Password:", 7);

        confirmPasswordField = new JPasswordField(20);
        addField(mainPanel, gbc, confirmPasswordField, 8);

        // Register Button
        registerButton = new JButton("Register");

        styleButton(registerButton);

        gbc.gridx = 0;
        gbc.gridy = 9;
        gbc.gridwidth = 2;

        gbc.insets = new Insets(25, 12, 7, 12);

        mainPanel.add(registerButton, gbc);

        // Login Button
        loginButton = new JButton(
                "Already have an account? Login"
        );

        styleButton(loginButton);

        gbc.gridy = 10;
        gbc.insets = new Insets(7, 12, 7, 12);

        mainPanel.add(loginButton, gbc);

        // Add Panel
        add(mainPanel);

        // Button Actions
        registerButton.addActionListener(
                e -> registerUser()
        );

        loginButton.addActionListener(e -> {

            new LoginFrame().setVisible(true);
            dispose();

        });
    }

    // =========================================
    // LABEL METHOD
    // =========================================

    private void addLabel(
            JPanel panel,
            GridBagConstraints gbc,
            String text,
            int row) {

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;

        JLabel label = new JLabel(text);

        label.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        panel.add(label, gbc);
    }

    // =========================================
    // TEXT FIELD METHOD
    // =========================================

    private void addField(
            JPanel panel,
            GridBagConstraints gbc,
            JComponent field,
            int row) {

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;

        panel.add(field, gbc);
    }

    // =========================================
    // BUTTON STYLING
    // =========================================

    private void styleButton(JButton button) {

        button.setBackground(Color.WHITE);
        button.setForeground(Color.BLACK);

        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);

        button.setRolloverEnabled(false);

        button.setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );
    }

    // =========================================
    // REGISTRATION METHOD
    // =========================================

    private void registerUser() {

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();

        char[] password = passwordField.getPassword();

        char[] confirmPassword =
                confirmPasswordField.getPassword();

        // Empty Field Validation
        if (name.isEmpty()
                || email.isEmpty()
                || password.length == 0
                || confirmPassword.length == 0) {

            showMessage(
                    "Please fill all fields.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );

            clearPasswords(password, confirmPassword);
            return;
        }

        // Email Validation
        if (!email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            showMessage(
                    "Please enter a valid email address.",
                    "Invalid Email",
                    JOptionPane.WARNING_MESSAGE
            );

            clearPasswords(password, confirmPassword);
            return;
        }

        // Password Match Validation
        if (!Arrays.equals(password, confirmPassword)) {

            showMessage(
                    "Passwords do not match.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );

            clearPasswords(password, confirmPassword);
            return;
        }

        // Password Length Validation
        if (password.length < 8) {

            showMessage(
                    "Password must contain at least 8 characters.",
                    "Weak Password",
                    JOptionPane.WARNING_MESSAGE
            );

            clearPasswords(password, confirmPassword);
            return;
        }

        // Clear Confirmation Password
        Arrays.fill(confirmPassword, '\0');

        // Disable Button
        registerButton.setEnabled(false);
        registerButton.setText("Registering...");

        // API Request
        new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground()
                    throws Exception {

                api.register(name, email, password);

                return null;
            }

            @Override
            protected void done() {

                registerButton.setEnabled(true);
                registerButton.setText("Register");

                clearPasswords(password);

                try {

                    // Registration Successful
                    get();

                    showMessage(
                            "Registration successful! Please login.",
                            "Registration Successful",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    new LoginFrame().setVisible(true);

                    dispose();

                } catch (Exception ex) {

                    String message = getFriendlyErrorMessage(ex);

                    showMessage(
                            message,
                            "Registration Error",
                            JOptionPane.WARNING_MESSAGE
                    );
                }
            }

        }.execute();
    }

    // =========================================
    // FRIENDLY ERROR MESSAGE
    // =========================================

    private String getFriendlyErrorMessage(Exception ex) {

        Throwable cause = ex;

        while (cause.getCause() != null) {
            cause = cause.getCause();
        }

        String message = cause.getMessage();

        if (message == null || message.isBlank()) {

            return "Registration failed. Please try again.";
        }

        // ApiClient already converts HTTP errors
        // into user-friendly messages.

        if (message.contains("Email already registered")) {

            return "Email already registered. Please use a different email address.";
        }

        if (message.contains("Unable to connect")
                || cause instanceof java.net.ConnectException) {

            return "Unable to connect to server. Please try again later.";
        }

        if (message.contains("Invalid input")) {
            return message;
        }

        if (message.contains("Server error")) {
            return message;
        }

        if (message.contains("Something went wrong")) {
            return message;
        }

        if (message.contains("already registered")) {
            return "Email already registered. Please use a different email address.";
        }

        return "Registration failed. Please check your details and try again.";
    }

    // =========================================
    // SHOW MESSAGE
    // =========================================

    private void showMessage(
            String message,
            String title,
            int type) {

        JOptionPane.showMessageDialog(
                this,
                message,
                title,
                type
        );
    }

    // =========================================
    // CLEAR PASSWORDS
    // =========================================

    private void clearPasswords(char[]... passwords) {

        for (char[] password : passwords) {

            Arrays.fill(password, '\0');
        }

        passwordField.setText("");
        confirmPasswordField.setText("");
    }
}