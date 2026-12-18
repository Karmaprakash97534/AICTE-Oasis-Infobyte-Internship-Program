package com.reservation;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
public class CancellationFrame extends JFrame {
    private final JTextField pnrField=new JTextField(22);
    private final JTextArea details=new JTextArea(11,34);
    private String fetchedPnr;
    public CancellationFrame() {
        setTitle("Fetch / Cancel Reservation");setSize(540,430);setLocationRelativeTo(null);
        details.setEditable(false);details.setLineWrap(true);details.setWrapStyleWord(true);
        JPanel top=new JPanel();top.add(new JLabel("PNR number:"));top.add(pnrField);
        JButton fetch=new JButton("Fetch");fetch.addActionListener(e->fetchBooking());top.add(fetch);
        JButton cancel=new JButton("Confirm Cancellation");cancel.addActionListener(e->cancelBooking());
        JPanel bottom=new JPanel();bottom.add(cancel);
        add(top,BorderLayout.NORTH);add(new JScrollPane(details),BorderLayout.CENTER);add(bottom,BorderLayout.SOUTH);
    }
    private void fetchBooking() {
        String pnr=pnrField.getText().trim();if(pnr.isEmpty()){JOptionPane.showMessageDialog(this,"Enter a PNR number.");return;}
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT * FROM reservations WHERE pnr=?")) {
            p.setString(1,pnr);try(ResultSet r=p.executeQuery()) {
                if(r.next()) {
                    fetchedPnr=pnr;
                    details.setText("PNR: "+r.getString("pnr")+"\nPassenger: "+r.getString("passenger_name")+
                    "\nTrain number: "+r.getInt("train_number")+"\nTrain name: "+r.getString("train_name")+
                    "\nClass: "+r.getString("class_type")+"\nJourney date: "+r.getString("journey_date")+
                    "\nSource: "+r.getString("source_station")+"\nDestination: "+r.getString("destination_station")+
                    "\nBooked at: "+r.getString("created_at"));
                } else {fetchedPnr=null;details.setText("");JOptionPane.showMessageDialog(this,"No active reservation found for this PNR.");}
            }
        }catch(SQLException e){error(e);}
    }
    private void cancelBooking() {
        if(fetchedPnr==null){JOptionPane.showMessageDialog(this,"Fetch a valid reservation first.");return;}
        int answer=JOptionPane.showConfirmDialog(this,"Are you sure you want to cancel "+fetchedPnr+"?","Confirm cancellation",JOptionPane.YES_NO_OPTION);
        if(answer!=JOptionPane.YES_OPTION)return;
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM reservations WHERE pnr=?")) {
            p.setString(1,fetchedPnr);int count=p.executeUpdate();
            if(count>0){JOptionPane.showMessageDialog(this,"Reservation cancelled successfully.");pnrField.setText("");details.setText("");fetchedPnr=null;}
            else {JOptionPane.showMessageDialog(this,"Reservation not found. Fetch again.");fetchedPnr=null;}
        }catch(SQLException e){error(e);}
    }
    private void error(Exception e){JOptionPane.showMessageDialog(this,e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}
}
