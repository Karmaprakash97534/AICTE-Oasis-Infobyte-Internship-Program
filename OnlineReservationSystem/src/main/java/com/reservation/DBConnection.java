package com.reservation;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.*;

public final class DBConnection {
    private static final String URL = "jdbc:sqlite:reservation.db";
    private DBConnection() {}
    public static Connection getConnection() throws SQLException {
        Connection c = DriverManager.getConnection(URL);
        try (Statement s = c.createStatement()) { s.execute("PRAGMA foreign_keys=ON"); }
        return c;
    }
    public static String hashPassword(String password) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder out = new StringBuilder();
            for (byte b : bytes) out.append(String.format("%02x", b));
            return out.toString();
        } catch (Exception e) { throw new IllegalStateException(e); }
    }
    private static void addColumnIfMissing(Connection c, String table, String column, String definition) throws SQLException {
        boolean found = false;
        try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery("PRAGMA table_info(" + table + ")")) {
            while (rs.next()) if (column.equalsIgnoreCase(rs.getString("name"))) found = true;
        }
        if (!found) try (Statement s = c.createStatement()) { s.executeUpdate("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition); }
    }
    public static void initializeDatabase() {
        try (Connection c = getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS users(id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT UNIQUE NOT NULL, password_hash TEXT NOT NULL)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS trains(train_number INTEGER PRIMARY KEY, train_name TEXT NOT NULL)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS reservations(pnr TEXT PRIMARY KEY, passenger_name TEXT NOT NULL, train_number INTEGER NOT NULL, train_name TEXT NOT NULL, class_type TEXT NOT NULL, journey_date TEXT NOT NULL, source_station TEXT NOT NULL, destination_station TEXT NOT NULL, created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
            addColumnIfMissing(c, "reservations", "status", "TEXT NOT NULL DEFAULT 'CONFIRMED'");
            addColumnIfMissing(c, "reservations", "user_id", "INTEGER");
            addColumnIfMissing(c, "reservations", "passenger_age", "INTEGER");
            addColumnIfMissing(c, "reservations", "passenger_gender", "TEXT");
            addColumnIfMissing(c, "reservations", "passenger_phone", "TEXT");
            try (PreparedStatement p = c.prepareStatement("INSERT OR IGNORE INTO users(username,password_hash) VALUES(?,?)")) {
                p.setString(1, "admin"); p.setString(2, hashPassword("admin123")); p.executeUpdate();
            }
            String[][] data = {{"12001","Bhopal Shatabdi Express"},{"12951","Mumbai Rajdhani Express"},{"12627","Karnataka Express"},{"12723","Telangana Express"},{"12137","Punjab Mail"}};
            try (PreparedStatement p = c.prepareStatement("INSERT OR IGNORE INTO trains(train_number,train_name) VALUES(?,?)")) {
                for (String[] t : data) { p.setInt(1,Integer.parseInt(t[0])); p.setString(2,t[1]); p.addBatch(); }
                p.executeBatch();
            }
        } catch (SQLException e) { throw new RuntimeException("Database initialization failed: " + e.getMessage(), e); }
    }
}
