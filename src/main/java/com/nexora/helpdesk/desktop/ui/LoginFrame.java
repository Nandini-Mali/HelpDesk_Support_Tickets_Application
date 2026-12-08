package com.nexora.helpdesk.desktop.ui;

import java.awt.*;
import java.util.Arrays;

import javax.swing.*;

import com.nexora.helpdesk.desktop.api.ApiClient;
import com.nexora.helpdesk.desktop.model.UserSession;
import com.nexora.helpdesk.desktop.util.SessionManager;

public class LoginFrame extends JFrame {

    private final JTextField emailField = new JTextField(20);

    private final JPasswordField passwordField =
            new JPasswordField(20);

    private final ApiClient api = new ApiClient();

    private final JButton loginButton = new JButton("Login");

    public LoginFrame() {
        this("");
    }

    public LoginFrame(String initialEmail) {
    	 System.out.println("LoginFrame constructor called.");
        setTitle("HelpDesk Portal - Login");
        setSize(450, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        emailField.setText(initialEmail);

        JPanel panel = new JPanel(new GridBagLayout());

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                BorderFactory.createEmptyBorder(25, 35, 25, 35)
        );

        GridBagConstraints c = new GridBagConstraints();

        c.insets = new Insets(10, 8, 10, 8);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        JLabel heading = new JLabel(
                "HelpDesk Portal",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(new Color(40, 100, 200));

        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;

        panel.add(heading, c);

        JLabel subtitle = new JLabel(
                "Login to your account",
                SwingConstants.CENTER
        );

        c.gridy = 1;

        panel.add(subtitle, c);

        c.gridwidth = 1;
        c.gridy = 2;
        c.gridx = 0;

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(emailLabel, c);

        c.gridx = 1;

        panel.add(emailField, c);

        c.gridy = 3;
        c.gridx = 0;

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(passwordLabel, c);

        c.gridx = 1;

        panel.add(passwordField, c);

        styleButton(loginButton);

        c.gridx = 0;
        c.gridy = 4;
        c.gridwidth = 2;

        panel.add(loginButton, c);

        JButton registerButton =
                new JButton("Create New Account");

        styleButton(registerButton);

        c.gridy = 5;

        panel.add(registerButton, c);

        loginButton.addActionListener(
                e -> loginUser()
        );

        registerButton.addActionListener(e -> {

            new RegisterFrame().setVisible(true);

            dispose();
        });

        add(panel);

        getRootPane().setDefaultButton(loginButton);
    }

    // BUTTON STYLE
    private void styleButton(JButton button) {

        button.setBackground(Color.WHITE);
        button.setForeground(Color.BLACK);

        button.setFocusPainted(false);

        button.setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );
    }

    // LOGIN
    private void loginUser() {

        String email = emailField.getText().trim();

        char[] password = passwordField.getPassword();

        if (email.isEmpty() || password.length == 0) {

            showMessage(
                    "Please enter email and password.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );

            Arrays.fill(password, '\0');
            return;
        }

        if (!email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            showMessage(
                    "Please enter a valid email address.",
                    "Invalid Email",
                    JOptionPane.WARNING_MESSAGE
            );

            Arrays.fill(password, '\0');
            return;
        }

        loginButton.setEnabled(false);
        loginButton.setText("Logging in...");

        new SwingWorker<UserSession, Void>() {

            @Override
            protected UserSession doInBackground()
                    throws Exception {

                return api.login(email, password);
            }

            @Override
            protected void done() {

                loginButton.setEnabled(true);
                loginButton.setText("Login");

                try {

                    UserSession user = get();

                    if (user.getId() <= 0
                            || user.getRole() == null
                            || user.getRole().isBlank()) {

                        throw new IllegalStateException(
                                "Invalid login response from server."
                        );
                    }

                    SessionManager.start(
                            user,
                            email,
                            password
                    );

                    new DashboardFrame().setVisible(true);

                    dispose();

                } catch (Exception ex) {

                    showMessage(
                            getErrorMessage(ex),
                            "Login Failed",
                            JOptionPane.ERROR_MESSAGE
                    );

                } finally {

                    Arrays.fill(password, '\0');
                    passwordField.setText("");
                }
            }

        }.execute();
    }

    // EXTRACT ERROR
    private String getErrorMessage(Exception ex) {

        Throwable cause = ex;

        while (cause.getCause() != null) {
            cause = cause.getCause();
        }

        String message = cause.getMessage();

        if (message == null || message.isBlank()) {
            return "Login failed. Please try again.";
        }

        return message;
    }

    // SHOW MESSAGE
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
}