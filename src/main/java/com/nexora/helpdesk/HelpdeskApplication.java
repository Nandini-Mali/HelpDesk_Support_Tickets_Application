package com.nexora.helpdesk;

import javax.swing.SwingUtilities;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.nexora.helpdesk.desktop.ui.LoginFrame;

@SpringBootApplication
public class HelpdeskApplication {

    public static void main(String[] args) {

        SpringApplication.run(HelpdeskApplication.class, args);

        System.out.println("Spring Boot started successfully.");

        if (!java.awt.GraphicsEnvironment.isHeadless()) {

            System.out.println("Opening Login Frame...");

            SwingUtilities.invokeLater(() -> {
                try {
                    LoginFrame login = new LoginFrame();
                    login.setVisible(true);

                    System.out.println("Login window opened successfully.");

                } catch (Exception e) {
                    System.out.println("Error opening Login window:");
                    e.printStackTrace();
                }
            });

        } else {
            System.out.println("Application is running in headless mode.");
        }
    }
}