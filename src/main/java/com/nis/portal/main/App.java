package com.nis.portal.main;

import com.formdev.flatlaf.FlatLightLaf;
import com.nis.portal.db.UserDAO;
import com.nis.portal.ui.LoginFrame;

import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        
        // 1. Initialize the beautiful modern UI theme
        FlatLightLaf.setup();
        javax.swing.UIManager.put("defaultFont", new java.awt.Font("Poppins", java.awt.Font.PLAIN, 14));

        // 2. Prepare the Security Engine (Creates users table and default admin)
        UserDAO.initDatabase();

        // 3. Launch the Login Screen!
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}