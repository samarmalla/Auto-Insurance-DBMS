package com.company;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class PolicyTrackingAPI {

    // Get policy details
    public String getPolicyDetails(String policyNum) {
        String url = "jdbc:postgresql://localhost:5432/insr";
        String user = "postgres";
        String password = "asmara";

        String sql = "SELECT p.PolicyID, p.StartDate, p.EndDate, p.Deductible, b.Amount AS BillingAmount, p.PolicyStatus " +
                "FROM Policy p LEFT JOIN Billing b ON p.PolicyID = b.PolicyID " +
                "WHERE p.PolicyNum = ?";
        StringBuilder details = new StringBuilder();
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, policyNum);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                details.append(String.format("Policy ID: %d, Start Date: %s, End Date: %s, Deductible: %.2f, Billing Amount: %.2f, Status: %s\n",
                        rs.getInt("PolicyID"), rs.getDate("StartDate"), rs.getDate("EndDate"),
                        rs.getDouble("Deductible"), rs.getDouble("BillingAmount"), rs.getString("PolicyStatus")));
            }
            return details.toString().isEmpty() ? "Policy not found." : details.toString();
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error retrieving policy details.";
        }
    }

    // Update policy details
    public String updatePolicy(String policyNum, LocalDate endDate, Double deductible, Double billing) {
        String url = "jdbc:postgresql://localhost:5432/insr";
        String user = "postgres";
        String password = "asmara";

        try {
            // Update policy's end date and deductible
            String sqlPolicy = "UPDATE Policy SET EndDate = ?, Deductible = ? WHERE PolicyNum = ?";
            try (Connection conn = DriverManager.getConnection(url, user, password);
                 PreparedStatement pstmt = conn.prepareStatement(sqlPolicy)) {
                pstmt.setDate(1, java.sql.Date.valueOf(endDate));
                pstmt.setDouble(2, deductible);
                pstmt.setString(3, policyNum);
                pstmt.executeUpdate();
            }

            // Update billing amount for the most recent billing record of the policy
            String sqlBilling = "UPDATE Billing SET Amount = ? WHERE PolicyID = (SELECT PolicyID FROM Policy WHERE PolicyNum = ? AND EndDate = (SELECT MAX(EndDate) FROM Policy WHERE PolicyNum = ?))";
            try (Connection conn = DriverManager.getConnection(url, user, password);
                 PreparedStatement pstmt = conn.prepareStatement(sqlBilling)) {
                pstmt.setDouble(1, billing);
                pstmt.setString(2, policyNum);
                pstmt.setString(3, policyNum);
                pstmt.executeUpdate();
            }

            return "Policy updated successfully.";
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error updating policy.";
        }
    }

    // List policies by a customer's email
    public String listPoliciesByCustomer(String email) {
        String url = "jdbc:postgresql://localhost:5432/insr";
        String user = "postgres";
        String password = "asmara";

        String sql = "SELECT p.PolicyNum, p.StartDate, p.EndDate, p.Deductible, p.PolicyStatus " +
                "FROM Policy p JOIN CustomerPolicy cp ON p.PolicyID = cp.PolicyID " +
                "JOIN Customers c ON cp.CustomerID = c.ID WHERE c.Email = ?";
        StringBuilder policies = new StringBuilder();
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                policies.append(String.format("Policy Number: %s, Start Date: %s, End Date: %s, Deductible: %.2f, Status: %s\n",
                        rs.getString("PolicyNum"), rs.getDate("StartDate"), rs.getDate("EndDate"),
                        rs.getDouble("Deductible"), rs.getString("PolicyStatus")));
            }
            return policies.toString().isEmpty() ? "No policies found for the customer." : policies.toString();
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error listing policies.";
        }
    }

    public String recordPayment(String policyNum, double amount, LocalDate paymentDate) {
        String url = "jdbc:postgresql://localhost:5432/insr";
        String user = "postgres";
        String password = "asmara";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            // Step 1: Retrieve the PolicyID based on the PolicyNum
            String findPolicyIdSql = "SELECT PolicyID FROM Policy WHERE PolicyNum = ?";
            int policyId = 0;

            try (PreparedStatement pstmt = conn.prepareStatement(findPolicyIdSql)) {
                pstmt.setString(1, policyNum);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    policyId = rs.getInt("PolicyID");
                } else {
                    return "Policy not found.";
                }
            }

            // Step 2: Insert the payment into the Billing table
            String recordPaymentSql = "INSERT INTO Billing (PolicyID, BillingDate, Amount) VALUES (?, ?, ?)";

            try (PreparedStatement pstmt = conn.prepareStatement(recordPaymentSql)) {
                pstmt.setInt(1, policyId);
                pstmt.setDate(2, java.sql.Date.valueOf(paymentDate));
                pstmt.setDouble(3, amount);
                int affectedRows = pstmt.executeUpdate();

                if (affectedRows > 0) {
                    return "Payment recorded successfully.";
                } else {
                    return "Failed to record payment.";
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error recording payment.";
        }
    }

    // Get overdue payments (assuming there's a logic to calculate due dates for payments)
    public String getOverduePayments(LocalDate currentDate) {
        String url = "jdbc:postgresql://localhost:5432/insr";
        String user = "postgres";
        String password = "asmara";

        StringBuilder result = new StringBuilder();

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            // Prepare SQL query to retrieve overdue payments
            String sql = "SELECT PolicyNum " +
                    "FROM Policy " +
                    "JOIN Billing ON Policy.PolicyID = Billing.PolicyID " +
                    "WHERE BillingDate < ? AND CURRENT_DATE - BillingDate > 31";

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setDate(1, java.sql.Date.valueOf(currentDate));
                ResultSet rs = pstmt.executeQuery();

                // Process results
                while (rs.next()) {
                    String policyNum = rs.getString("PolicyNum");
                    result.append("Policy Number: ").append(policyNum).append("\n");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error retrieving overdue payments.";
        }

        return result.toString();
    }

    // Calculate how many days a payment is late
    public long howLongOverdue(LocalDate lastPaymentDate, LocalDate currentDate) {
        return lastPaymentDate.until(currentDate).getDays();
    }

    // Cancel a policy
    public String cancelPolicy(String policyNum) {
        String url = "jdbc:postgresql://localhost:5432/insr";
        String user = "postgres";
        String password = "asmara";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String sql = "UPDATE Policy SET PolicyStatus = 'Cancelled' WHERE PolicyNum = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, policyNum);
                int affectedRows = pstmt.executeUpdate();
                return affectedRows > 0 ? "Policy cancelled successfully." : "Policy not found.";
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error cancelling policy.";
        }
    }
}