package com.reservation;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
public class ReservationFrame extends JFrame {
    private final JTextField passenger=new JTextField(20), trainNumber=new JTextField(20), trainName=new JTextField(20);
    private final JComboBox<String> classType=new JComboBox<>(new String[]{"Sleeper","AC 3 Tier","AC 2 Tier","AC First Class","General"});
    private final JTextField journeyDate=new JTextField(20), source=new JTextField(20), destination=new JTextField(20);
    public ReservationFrame() {
        setTitle("Book Train Ticket");setSize(540,490);setLocationRelativeTo(null);trainName.setEditable(false);
        JPanel form=new JPanel(new GridBagLayout());form.setBorder(BorderFactory.createEmptyBorder(15,25,15,25));
        GridBagConstraints g=new GridBagConstraints();g.insets=new Insets(6,6,6,6);g.fill=GridBagConstraints.HORIZONTAL;
        row(form,g,0,"Passenger name:",passenger);row(form,g,1,"Train number:",trainNumber);row(form,g,2,"Train name (auto):",trainName);
        row(form,g,3,"Class:",classType);row(form,g,4,"Journey date (YYYY-MM-DD):",journeyDate);
        row(form,g,5,"Source station:",source);row(form,g,6,"Destination station:",destination);
        JButton lookup=new JButton("Find Train"),book=new JButton("Insert / Book");
        lookup.addActionListener(e->lookupTrain());book.addActionListener(e->bookTicket());
        JPanel buttons=new JPanel();buttons.add(lookup);buttons.add(book);g.gridx=1;g.gridy=7;form.add(buttons,g);
        journeyDate.setText(LocalDate.now().plusDays(1).toString());add(form);
    }
    private void row(JPanel p,GridBagConstraints g,int y,String label,JComponent field) {
        g.gridx=0;g.gridy=y;p.add(new JLabel(label),g);g.gridx=1;p.add(field,g);
    }
    private Integer getTrainNumber() {
        String v=trainNumber.getText().trim();
        if(!v.matches("\\d+")) {JOptionPane.showMessageDialog(this,"Train number must contain digits only.");return null;}
        try{return Integer.parseInt(v);}catch(NumberFormatException e){JOptionPane.showMessageDialog(this,"Train number is too large.");return null;}
    }
    private void lookupTrain() {
        Integer n=getTrainNumber();if(n==null)return;
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT train_name FROM trains WHERE train_number=?")) {
            p.setInt(1,n);try(ResultSet r=p.executeQuery()) {
                if(r.next())trainName.setText(r.getString(1));
                else {trainName.setText("");JOptionPane.showMessageDialog(this,"Train not found. Check sample train numbers in README.");}
            }
        }catch(SQLException e){error(e);}
    }
    private void bookTicket() {
        String pn=passenger.getText().trim(),src=source.getText().trim(),dst=destination.getText().trim(),date=journeyDate.getText().trim();
        Integer n=getTrainNumber();if(n==null)return;
        if(pn.isEmpty()||src.isEmpty()||dst.isEmpty()||date.isEmpty()){JOptionPane.showMessageDialog(this,"Please fill all required fields.");return;}
        if(src.equalsIgnoreCase(dst)){JOptionPane.showMessageDialog(this,"Source and destination must be different.");return;}
        try {if(LocalDate.parse(date).isBefore(LocalDate.now())){JOptionPane.showMessageDialog(this,"Journey date cannot be in the past.");return;}}
        catch(DateTimeParseException e){JOptionPane.showMessageDialog(this,"Use valid date format YYYY-MM-DD.");return;}
        if(trainName.getText().trim().isEmpty())lookupTrain();
        String tn=trainName.getText().trim();if(tn.isEmpty())return;
        String pnr="PNR"+System.currentTimeMillis()+String.format("%03d",(int)(Math.random()*1000));
        String sql="INSERT INTO reservations(pnr,passenger_name,train_number,train_name,class_type,journey_date,source_station,destination_station) VALUES(?,?,?,?,?,?,?,?)";
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)) {
            p.setString(1,pnr);p.setString(2,pn);p.setInt(3,n);p.setString(4,tn);p.setString(5,(String)classType.getSelectedItem());
            p.setString(6,date);p.setString(7,src);p.setString(8,dst);p.executeUpdate();
            JOptionPane.showMessageDialog(this,"Booking confirmed!\n\nPNR: "+pnr+"\nPassenger: "+pn+"\nTrain: "+n+" - "+tn+
                "\nClass: "+classType.getSelectedItem()+"\nJourney date: "+date+"\nFrom: "+src+"\nTo: "+dst,"Reservation successful",JOptionPane.INFORMATION_MESSAGE);
            passenger.setText("");trainNumber.setText("");trainName.setText("");source.setText("");destination.setText("");
            journeyDate.setText(LocalDate.now().plusDays(1).toString());classType.setSelectedIndex(0);
        }catch(SQLException e){error(e);}
    }
    private void error(Exception e){JOptionPane.showMessageDialog(this,e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}
}
