package com.company;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DrivingHistoryAPI {

    private static final String URL = "jdbc:postgresql://localhost:5432/insr";
    private static final String USER = "postgres";
    private static final String PASSWORD = "asmara";

    public static String getAccidentHistory(String email) {
        String sql = "SELECT dh.date, dh.description FROM DrivingHistory dh JOIN Customers c ON dh.customer_id = c.ID WHERE c.Email = ? ORDER BY dh.date DESC";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            StringBuilder result = new StringBuilder();
            while (rs.next()) {
                result.append("Date: ").append(rs.getDate("date"))
                        .append(", Description: ").append(rs.getString("description"))
                        .append("\n");
            }
            return result.length() > 0 ? result.toString() : "No accident history found for customer with email " + email;
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public static String fileClaim(String email, String vin, String incidentDate, String incidentType, double cost) {
        String sql = "INSERT INTO Claims (PolicyID, VehicleID, IncidentDate, IncidentType, Cost) VALUES ((SELECT cp.PolicyID FROM CustomerPolicy cp JOIN Customers c ON cp.CustomerID = c.ID WHERE c.Email = ?), (SELECT vp.ID FROM VehiclePolicy vp WHERE vp.VIN = ?), ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            pstmt.setString(2, vin);
            pstmt.setDate(3, java.sql.Date.valueOf(incidentDate));
            pstmt.setString(4, incidentType);
            pstmt.setDouble(5, cost);
            pstmt.executeUpdate();

            return "Claim filed successfully.";
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public static String getClaimDetails(String policyNum) {
        String sql = "SELECT c.IncidentDate, c.IncidentType, c.Cost FROM Claims c JOIN Policy p ON c.PolicyID = p.PolicyID WHERE p.PolicyNum = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, policyNum);
            ResultSet rs = pstmt.executeQuery();

            StringBuilder result = new StringBuilder();
            while (rs.next()) {
                result.append("Incident Date: ").append(rs.getDate("IncidentDate"))
                        .append(", Incident Type: ").append(rs.getString("IncidentType"))
                        .append(", Cost: $").append(rs.getDouble("Cost"))
                        .append("\n");
            }
            return result.length() > 0 ? result.toString() : "No claim details found for policy number " + policyNum;
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public static String updateClaim(String policyNum, String field, String newValue) {
        String sql = "UPDATE Claims SET " + field + " = ? WHERE PolicyID = (SELECT PolicyID FROM Policy WHERE PolicyNum = ?)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (field.equalsIgnoreCase("Cost")) {
                pstmt.setDouble(1, Double.parseDouble(newValue));
            } else {
                pstmt.setString(1, newValue);
            }
            pstmt.setString(2, policyNum);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                return "Claim updated successfully.";
            } else {
                return "No claim found for policy number " + policyNum + " or update failed.";
            }
        } catch (SQLException e) {
            return e.getMessage();
        } catch (NumberFormatException e) {
            return "Invalid cost value: " + newValue;
        }
    }
    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.println("Testing DrivingHistoryAPI...");

            // Get a customer's Driving history
            String accidentHistory = DrivingHistoryAPI.getAccidentHistory("lionel.messi@gmail.com");
            System.out.println("Accident History of Lionel Messi:");
            System.out.println(accidentHistory);

            // File a new claim
            String fileClaimResult = DrivingHistoryAPI.fileClaim("lionel.messi@gmail.com", "1ABC234DEF567GHI", "2023-03-15", "Accident", 1500.00);
            System.out.println("File Claim Result: " + fileClaimResult);

            // Get details of a specific claim
            String claimDetails = DrivingHistoryAPI.getClaimDetails("POL001");
            System.out.println("Claim Details for POL001:");
            System.out.println(claimDetails);

            // Update a claim
            String updateClaimResult = DrivingHistoryAPI.updateClaim("POL001", "Cost", "2000");
            System.out.println("Update Claim Result: " + updateClaimResult);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


}
