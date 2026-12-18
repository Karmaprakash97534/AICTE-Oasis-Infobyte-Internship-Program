package com.reservation;
import javax.swing.*;
import java.awt.*;
public class Dashboard extends JFrame {
    public Dashboard(String user) {
        setTitle("Online Reservation System - Dashboard"); setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(520,330); setLocationRelativeTo(null); setLayout(new BorderLayout(12,12));
        JLabel title=new JLabel("Welcome, "+user,SwingConstants.CENTER); title.setFont(new Font("SansSerif",Font.BOLD,22));
        title.setBorder(BorderFactory.createEmptyBorder(25,10,10,10)); add(title,BorderLayout.NORTH);
        JPanel panel=new JPanel(new GridLayout(3,1,12,12)); panel.setBorder(BorderFactory.createEmptyBorder(15,90,25,90));
        JButton book=new JButton("New Reservation"), cancel=new JButton("Cancel Reservation"), logout=new JButton("Logout");
        book.addActionListener(e->new ReservationFrame().setVisible(true));
        cancel.addActionListener(e->new CancellationFrame().setVisible(true));
        logout.addActionListener(e->{dispose();new LoginFrame().setVisible(true);});
        panel.add(book);panel.add(cancel);panel.add(logout);add(panel,BorderLayout.CENTER);
    }
}
