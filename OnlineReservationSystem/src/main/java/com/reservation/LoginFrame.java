package com.reservation;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
public class LoginFrame extends JFrame {
    private final JTextField username = new JTextField(18);
    private final JPasswordField password = new JPasswordField(18);
    public LoginFrame() {
        setTitle("Online Reservation System - Login"); setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(430,270); setLocationRelativeTo(null);
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20,30,20,30));
        GridBagConstraints g = new GridBagConstraints(); g.insets = new Insets(8,8,8,8); g.fill = GridBagConstraints.HORIZONTAL;
        row(panel,g,0,"Username:",username); row(panel,g,1,"Password:",password);
        JButton login = new JButton("Login"); login.addActionListener(e -> authenticate());
        g.gridx=1; g.gridy=2; panel.add(login,g);
        JLabel hint = new JLabel("Demo login: admin / admin123"); g.gridy=3; panel.add(hint,g);
        add(panel);
    }
    private void row(JPanel p, GridBagConstraints g, int y, String label, JComponent field) {
        g.gridx=0; g.gridy=y; p.add(new JLabel(label),g); g.gridx=1; p.add(field,g);
    }
    private void authenticate() {
        String u=username.getText().trim(), pw=new String(password.getPassword());
        if(u.isEmpty() || pw.isEmpty()) { JOptionPane.showMessageDialog(this,"Enter username and password."); return; }
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement("SELECT id FROM users WHERE username=? AND password_hash=?")) {
            p.setString(1,u); p.setString(2,DBConnection.hashPassword(pw));
            try(ResultSet r=p.executeQuery()) {
                if(r.next()) { dispose(); new Dashboard(u).setVisible(true); }
                else JOptionPane.showMessageDialog(this,"Access denied. Invalid username or password.","Login failed",JOptionPane.ERROR_MESSAGE);
            }
        } catch(SQLException e) { JOptionPane.showMessageDialog(this,e.getMessage(),"Database error",JOptionPane.ERROR_MESSAGE); }
    }
}
