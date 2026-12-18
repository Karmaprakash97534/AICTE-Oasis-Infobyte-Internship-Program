package com.reservation.controller;

import com.reservation.DBConnection;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.sql.*;
import java.util.*;

@RestController
@RequestMapping("/api/reservations")
@CrossOrigin(origins = "*")
public class ReservationController {
    @PostMapping
    public Map<String,Object> create(@RequestBody Map<String,Object> b) {
        int userId = number(b.get("userId"));
        int trainNo = number(b.get("trainNumber"));
        String passenger = str(b,"passengerName"), cls = str(b,"classType"), date = str(b,"journeyDate"), from = str(b,"sourceStation"), to = str(b,"destinationStation");
        if (userId <= 0 || trainNo <= 0 || passenger.isBlank() || cls.isBlank() || date.isBlank() || from.isBlank() || to.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please login and provide all required booking details.");
        try (Connection c = DBConnection.getConnection()) {
            String trainName;
            try (PreparedStatement p=c.prepareStatement("SELECT train_name FROM trains WHERE train_number=?")) { p.setInt(1,trainNo); try(ResultSet r=p.executeQuery()){ if(!r.next()) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Train not found"); trainName=r.getString(1); } }
            String pnr = "PNR" + UUID.randomUUID().toString().replace("-", "").substring(0,16).toUpperCase();
            String sql="INSERT INTO reservations(pnr,passenger_name,train_number,train_name,class_type,journey_date,source_station,destination_station,user_id,passenger_age,passenger_gender,passenger_phone,status) VALUES(?,?,?,?,?,?,?,?,?,?,?,?, 'CONFIRMED')";
            try(PreparedStatement p=c.prepareStatement(sql)) {
                p.setString(1,pnr); p.setString(2,passenger); p.setInt(3,trainNo); p.setString(4,trainName); p.setString(5,cls); p.setString(6,date); p.setString(7,from); p.setString(8,to); p.setInt(9,userId);
                p.setObject(10,b.get("age")==null?null:number(b.get("age"))); p.setString(11,optional(b.get("gender"))); p.setString(12,optional(b.get("phone"))); p.executeUpdate();
            }
            return findByPnr(c,pnr);
        } catch (SQLException e) { throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Booking failed: "+e.getMessage()); }
    }
    @GetMapping
    public List<Map<String,Object>> list(@RequestParam int userId) {
        List<Map<String,Object>> out=new ArrayList<>();
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement("SELECT * FROM reservations WHERE user_id=? ORDER BY created_at DESC")) {
            p.setInt(1,userId); try(ResultSet r=p.executeQuery()){while(r.next())out.add(row(r));} return out;
        } catch(SQLException e){throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Could not load bookings: "+e.getMessage());}
    }
    @GetMapping("/{pnr}")
    public Map<String,Object> get(@PathVariable String pnr) {
        try(Connection c=DBConnection.getConnection()){Map<String,Object> b=findByPnr(c,pnr); if(b==null)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"PNR not found"); return b;}
        catch(SQLException e){throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,e.getMessage());}
    }
    @PutMapping("/{pnr}/cancel")
    public Map<String,Object> cancel(@PathVariable String pnr,@RequestParam int userId) {
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement("UPDATE reservations SET status='CANCELLED' WHERE pnr=? AND user_id=? AND status='CONFIRMED'")){
            p.setString(1,pnr);p.setInt(2,userId);if(p.executeUpdate()==0)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Booking not found or already cancelled");return findByPnr(c,pnr);
        }catch(SQLException e){throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,e.getMessage());}
    }
    private static Map<String,Object> findByPnr(Connection c,String pnr)throws SQLException{try(PreparedStatement p=c.prepareStatement("SELECT * FROM reservations WHERE pnr=?")){p.setString(1,pnr);try(ResultSet r=p.executeQuery()){return r.next()?row(r):null;}}}
    private static Map<String,Object> row(ResultSet r)throws SQLException{Map<String,Object> m=new LinkedHashMap<>();m.put("pnr",r.getString("pnr"));m.put("name",r.getString("passenger_name"));m.put("trainNumber",String.valueOf(r.getInt("train_number")));m.put("trainName",r.getString("train_name"));m.put("travelClass",r.getString("class_type"));m.put("date",r.getString("journey_date"));m.put("from",r.getString("source_station"));m.put("to",r.getString("destination_station"));m.put("status",r.getString("status"));m.put("userId",r.getInt("user_id"));m.put("age",r.getObject("passenger_age"));m.put("gender",r.getString("passenger_gender"));m.put("phone",r.getString("passenger_phone"));m.put("createdAt",r.getString("created_at"));return m;}
    private static String str(Map<String,Object>b,String k){return b.get(k)==null?"":String.valueOf(b.get(k)).trim();}
    private static String optional(Object v){return v==null?null:String.valueOf(v);}
    private static int number(Object v){try{return Integer.parseInt(String.valueOf(v));}catch(Exception e){return 0;}}
}
