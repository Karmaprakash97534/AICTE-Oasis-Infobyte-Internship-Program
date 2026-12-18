package com.reservation;
import javax.swing.*;
public class Main {
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        DBConnection.initializeDatabase();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
