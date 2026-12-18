
package com.reservation.controller;

import com.reservation.DBConnection;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/trains")
public class TrainController {

    @GetMapping
    public List<Map<String, Object>> getAllTrains() {

        List<Map<String, Object>> trains = new ArrayList<>();

        String sql = "SELECT train_number, train_name FROM trains";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                Map<String, Object> train = Map.of(
                    "trainNumber", result.getInt("train_number"),
                    "trainName", result.getString("train_name")
                );

                trains.add(train);
            }

        } catch (Exception e) {
            throw new RuntimeException("Unable to fetch trains", e);
        }

        return trains;
    }
}
