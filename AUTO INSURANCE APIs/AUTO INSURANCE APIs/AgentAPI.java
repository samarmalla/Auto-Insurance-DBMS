package com.company;
import java.sql.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AgentAPI {

    private static final String URL = "jdbc:postgresql://localhost:5432/insr";
    private static final String USER = "postgres";
    private static final String PASSWORD = "asmara";

    public static void createAgent(String firstName, String lastName, String agentEmail) throws SQLException {
        String sql = "INSERT INTO Agents (FirstName, LastName, Email) VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, firstName);
            pstmt.setString(2, lastName);
            pstmt.setString(3, agentEmail);
            pstmt.executeUpdate();

            System.out.println("Agent created successfully.");
        }
    }


    public static boolean deleteAgent(String agentEmail) {
        String sql = "DELETE FROM Agents WHERE Email = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, agentEmail);
            int rowsAffected = pstmt.executeUpdate();

            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public static String updateAgent(String agentEmail, String firstName, String lastName) {
        String sql = "UPDATE Agents SET FirstName = ?, LastName = ? WHERE Email = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, firstName);
            pstmt.setString(2, lastName);
            pstmt.setString(3, agentEmail);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                return "Agent updated successfully.";
            } else {
                return "No agent found with email " + agentEmail;
            }
        } catch (SQLException e) {
            return e.getMessage();
        }
    }


    public static String searchAgents(String emailAddress) {
        String sql = "SELECT * FROM Agents WHERE Email LIKE ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + emailAddress + "%");
            ResultSet rs = pstmt.executeQuery();

            StringBuilder result = new StringBuilder();
            while (rs.next()) {
                result.append("ID: ").append(rs.getInt("ID"))
                        .append(", Name: ").append(rs.getString("FirstName"))
                        .append(" ").append(rs.getString("LastName"))
                        .append(", Email: ").append(rs.getString("Email"))
                        .append("\n");
            }
            return result.toString();
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public static void main(String[] args) {
        try {
            String agentFirstName = "Rick";
            String agentLastName = "Diaz";
            String agentEmailAddress = "rick.diaz@yahoo.com";

            // Create an agent
            System.out.println("Creating an agent...");
            AgentAPI.createAgent(agentFirstName, agentLastName, agentEmailAddress);

            // Update the agent's details
            System.out.println("\nUpdating agent's details...");
            String updateResult = AgentAPI.updateAgent(agentEmailAddress, "Kylian", "Wrede");
            System.out.println(updateResult);

            // Search for agents by email address
            System.out.println("\nSearching for agents by email address...");
            String searchResult = AgentAPI.searchAgents(agentEmailAddress);
            System.out.println("Search results:\n" + searchResult);

            // Delete the agent
            System.out.println("\nDeleting the agent...");
            boolean deleteResult = AgentAPI.deleteAgent(agentEmailAddress);
            System.out.println("Agent deleted: " + deleteResult);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
