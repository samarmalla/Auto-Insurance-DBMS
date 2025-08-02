package com.company;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class VehicleAPI {

    private static final String URL = "jdbc:postgresql://localhost:5432/insr";
    private static final String USER = "postgres";
    private static final String PASSWORD = "asmara";

    public static String getVehicleVin(String email) {
        String sql = "SELECT v.VIN FROM Vehicles v JOIN VehiclePolicy vp ON v.VIN = vp.VIN JOIN CustomerPolicy cp ON vp.PolicyID = cp.PolicyID JOIN Customers c ON cp.CustomerID = c.ID WHERE c.Email = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return "VIN: " + rs.getString("VIN");
            } else {
                return "No vehicle found for customer with email " + email;
            }
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public static String getVehicleDetails(String vin) {
        String sql = "SELECT Make, Model, Year FROM Vehicles WHERE VIN = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, vin);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return "Make: " + rs.getString("Make") + ", Model: " + rs.getString("Model") + ", Year: " + rs.getInt("Year");
            } else {
                return "No vehicle found with VIN " + vin;
            }
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public static String searchVehicles(String email) {
        String sql = "SELECT v.VIN, v.Make, v.Model, v.Year FROM Vehicles v JOIN VehiclePolicy vp ON v.VIN = vp.VIN JOIN CustomerPolicy cp ON vp.PolicyID = cp.PolicyID JOIN Customers c ON cp.CustomerID = c.ID WHERE c.Email = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            StringBuilder result = new StringBuilder();
            while (rs.next()) {
                result.append("VIN: ").append(rs.getString("VIN"))
                        .append(", Make: ").append(rs.getString("Make"))
                        .append(", Model: ").append(rs.getString("Model"))
                        .append(", Year: ").append(rs.getInt("Year"))
                        .append("\n");
            }
            return result.toString();
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public static String addVehicle(String vin, String make, String model, int year, String policyNum, String email) {
        String sql = "INSERT INTO Vehicles (VIN, Make, Model, Year) VALUES (?, ?, ?, ?); " +
                "INSERT INTO VehiclePolicy (PolicyID, VIN) VALUES ((SELECT PolicyID FROM Policy WHERE PolicyNum = ?), ?); ";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, vin);
            pstmt.setString(2, make);
            pstmt.setString(3, model);
            pstmt.setInt(4, year);
            pstmt.setString(5, policyNum);
            pstmt.setString(6, vin);  // Set VIN again for the second insert statement
            pstmt.executeUpdate();

            return "Vehicle added successfully.";
        } catch (SQLException e) {
            return e.getMessage();
        }
    }


    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.println("Testing VehicleAPI...");

            // Add a new vehicle
            String addResult = VehicleAPI.addVehicle("8XYZ456DEF123GHI", "Nissan", "Altima", 2022, "POL003", "cristiano.ronaldo@gmail.com");
            System.out.println(addResult);

            // Get the VIN of a customer's vehicle
            String vinResult = VehicleAPI.getVehicleVin("cristiano.ronaldo@gmail.com");
            System.out.println("VIN of Cristiano Ronaldo's vehicle: " + vinResult);

            // Get the details of a vehicle by its VIN
            String vehicleDetails = VehicleAPI.getVehicleDetails("8XYZ456DEF123GHI");
            System.out.println("Details of the vehicle with VIN 8XYZ456DEF123GHI:");
            System.out.println(vehicleDetails);

            // Search for vehicles associated with a customer's email address
            String searchRes = VehicleAPI.searchVehicles("cristiano.ronaldo@gmail.com");
            System.out.println("Vehicles associated with cristiano.ronaldo@gmail.com:");
            System.out.println(searchRes);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}
