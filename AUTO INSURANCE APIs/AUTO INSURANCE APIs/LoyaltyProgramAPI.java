package com.company;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoyaltyProgramAPI {

    private static final String URL = "jdbc:postgresql://localhost:5432/insr";
    private static final String USER = "postgres";
    private static final String PASSWORD = "asmara";

    public static String getStatusLevel(String email) {
        String sql = "SELECT ll.Name FROM LoyaltyProgram lp JOIN Customers c ON lp.CustomerID = c.ID JOIN LoyaltyLevels ll ON lp.Level = ll.Level WHERE c.Email = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return "Customer's current level: " + rs.getString("Name");
            } else {
                return "No loyalty level found for customer with email " + email;
            }
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public static String updateStatus(String email, int level) {
        String sql = "UPDATE LoyaltyProgram SET Level = ? WHERE CustomerID = (SELECT ID FROM Customers WHERE Email = ? LIMIT 1)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, level);
            pstmt.setString(2, email);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                return "Customer's level updated to level " + level + ".";
            } else {
                return "No customer found with email " + email + " or level " + level + " is invalid.";
            }
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.println("Testing LoyaltyProgramAPI...");

            // Get the current loyalty level of a customer
            String currentLevel = getStatusLevel("lionel.messi@gmail.com");
            System.out.println("Current Loyalty Level of Lionel Messi: " + currentLevel);

            // Update the loyalty level of a customer
            String updateResult = updateStatus("lionel.messi@gmail.com", 5);
            System.out.println("Loyalty Level Update Result: " + updateResult);

            // Check the updated loyalty level
            String updatedLevel = getStatusLevel("lionel.messi@gmail.com");
            System.out.println("Updated Loyalty Level of Lionel Messi: " + updatedLevel);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}