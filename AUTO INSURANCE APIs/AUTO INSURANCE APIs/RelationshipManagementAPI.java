package com.company;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RelationshipManagementAPI {

    private static final String URL = "jdbc:postgresql://localhost:5432/insr";
    private static final String USER = "postgres";
    private static final String PASSWORD = "asmara";


    public static String logCommunication(String customerEmail, String date, String description) {
        String sql = "INSERT INTO CommunicationHistory (customerid, Date, Description) VALUES ((SELECT ID FROM Customers WHERE Email = ? LIMIT 1), ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, customerEmail);
            pstmt.setDate(2, java.sql.Date.valueOf(date));
            pstmt.setString(3, description);
            pstmt.executeUpdate();

            return "Communication logged successfully.";
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public static String assignAgent(String agentEmail, String customerEmail) {
        String sql = "UPDATE Policy SET AgentId = (SELECT ID FROM Agents WHERE Email = ? LIMIT 1) WHERE PolicyID IN (SELECT PolicyID FROM CustomerPolicy WHERE CustomerID = (SELECT ID FROM Customers WHERE Email = ? LIMIT 1))";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, agentEmail);
            pstmt.setString(2, customerEmail);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                return "Customer assigned to agent successfully.";
            } else {
                return "No customer or agent found with the provided emails, or no policies to update.";
            }
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

        public static String changeAgent(String oldAgentEmail, String newAgentEmail, String customerEmail) {
            String sql = "UPDATE Policy SET AgentId = (SELECT ID FROM Agents WHERE Email = ?) WHERE PolicyID = (SELECT PolicyID FROM CustomerPolicy WHERE CustomerID = (SELECT ID FROM Customers WHERE Email = ?)) AND AgentId = (SELECT ID FROM Agents WHERE Email = ?)";

            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(2, newAgentEmail);
                pstmt.setString(3, customerEmail);
                pstmt.setString(1, oldAgentEmail);
                int rowsAffected = pstmt.executeUpdate();

                if (rowsAffected > 0) {
                    return "Agent changed successfully.";
                } else {
                    return "No matching customer-agent relationship found.";
                }
            } catch (SQLException e) {
                return e.getMessage();
            }
        }

        public static int getAgentID(String agentEmail) {
        String sql = "SELECT ID FROM Agents WHERE Email = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, agentEmail);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("ID");
            } else {
                return -1; // Indicate that no agent was found
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return -1;
        }
    }

    public static String getAgentCustomers(String agentEmail) {
        String sql = "SELECT c.FirstName, c.LastName, c.Email FROM Customers c JOIN CustomerPolicy cp ON c.ID = cp.CustomerID JOIN Policy p ON cp.PolicyID = p.PolicyID JOIN Agents a ON p.agentid = a.id WHERE a.email = ?";


        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, agentEmail);
            ResultSet rs = pstmt.executeQuery();

            StringBuilder result = new StringBuilder();
            while (rs.next()) {
                result.append("Name: ").append(rs.getString("FirstName"))
                        .append(" ").append(rs.getString("LastName"))
                        .append(", Email: ").append(rs.getString("Email"))
                        .append("\n");
            }
            return result.toString();
        } catch (SQLException e) {
            e.printStackTrace();
            return e.getMessage();
        }

    }
    public static String getCustomerAgent(String customerEmail) {
        String sql = "SELECT a.FirstName, a.LastName, a.Email FROM Agents a JOIN Policy p ON a.ID = p.AgentId JOIN CustomerPolicy cp ON p.PolicyID = cp.PolicyID JOIN Customers c ON cp.CustomerID = c.ID WHERE c.Email = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, customerEmail);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return "Agent Name: " + rs.getString("FirstName") + " " + rs.getString("LastName") + ", Email: " + rs.getString("Email");
            } else {
                return "No agent found for the customer with email " + customerEmail;
            }
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

}




