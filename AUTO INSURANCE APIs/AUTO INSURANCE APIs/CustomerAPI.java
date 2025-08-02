package com.company;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerAPI {

    private static final String URL = "jdbc:postgresql://localhost:5432/insr";
    private static final String USER = "postgres";
    private static final String PASSWORD = "asmara";

    public static void createCustomer(String firstName, String lastName, String dob, String phone, String email, String licenseIssueDate) {
        String sql = "INSERT INTO Customers (FirstName, LastName, DOB, Phone, Email, LicenseIssueDate) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, firstName);
            pstmt.setString(2, lastName);
            pstmt.setDate(3, java.sql.Date.valueOf(dob));
            pstmt.setString(4, phone);
            pstmt.setString(5, email);
            pstmt.setDate(6, java.sql.Date.valueOf(licenseIssueDate));
            pstmt.executeUpdate();

            System.out.println("Customer created successfully.");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }


    public static String updateCustomer(String firstName, String lastName, String dob, String phone, String email, String licenseIssueDate) {
        String sql = "UPDATE Customers SET DOB = ?, Phone = ?, Email = ?, LicenseIssueDate = ? WHERE FirstName = ? AND LastName = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, java.sql.Date.valueOf(dob));
            pstmt.setString(2, phone);
            pstmt.setString(3, email);
            pstmt.setDate(4, java.sql.Date.valueOf(licenseIssueDate));
            pstmt.setString(5, firstName);
            pstmt.setString(6, lastName);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                return "Customer updated successfully.";
            } else {
                return "No customer found with name " + firstName + " " + lastName;
            }
        } catch (SQLException e) {
            return e.getMessage();
        }
    }


    public static boolean deleteCustomer(String email) {
        String sql = "DELETE FROM Customers WHERE Email = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            int rowsAffected = pstmt.executeUpdate();

            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public static String getCustomerDetails(String email) {
        String sql = "SELECT * FROM Customers WHERE Email = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return "ID: " + rs.getInt("ID") + ", Name: " + rs.getString("FirstName") + " " + rs.getString("LastName") + ", DOB: " + rs.getDate("DOB") + ", Phone: " + rs.getString("Phone") + ", Email: " + rs.getString("Email") + ", License Issue Date: " + rs.getDate("LicenseIssueDate");
            } else {
                return "No customer found with email " + email;
            }
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public static String searchCustomers(String email) {
        String sql = "SELECT * FROM Customers WHERE Email LIKE ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + email + "%");
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return "ID: " + rs.getInt("ID") + ", Name: " + rs.getString("FirstName") + " " + rs.getString("LastName") + ", DOB: " + rs.getDate("DOB") + ", Phone: " + rs.getString("Phone") + ", Email: " + rs.getString("Email") + ", License Issue Date: " + rs.getDate("LicenseIssueDate");
            } else {
                return "No customer found with email containing " + email;
            }
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public static List<String> getCustomerPolicies(String email) {
        String sql = "SELECT PolicyNum FROM Policy INNER JOIN CustomerPolicy ON Policy.PolicyID = CustomerPolicy.PolicyID INNER JOIN Customers ON CustomerPolicy.CustomerID = Customers.ID WHERE Customers.Email = ?";
        List<String> policies = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                policies.add(rs.getString("PolicyNum"));
            }

            return policies;
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return policies;
        }
    }

    public static String customerToString(String email) {
        String sql = "SELECT * FROM Customers WHERE Email = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return "ID: " + rs.getInt("ID") +
                        ", Name: " + rs.getString("FirstName") + " " + rs.getString("LastName") +
                        ", DOB: " + rs.getDate("DOB") +
                        ", Phone: " + rs.getString("Phone") +
                        ", Email: " + rs.getString("Email") +
                        ", License Issue Date: " + rs.getDate("LicenseIssueDate");
            } else {
                return "No customer found with email " + email;
            }
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public static void main(String[] args) {
        createCustomer("John", "Doe", "1980-01-01", "1234567890", "john.doe@example.com", "2000-01-01");
        System.out.println(customerToString("john.doe@example.com"));

        String newDob = "1985-03-05";
        String newPhone = "1534566890";
        String newEmail = "john.doe121@example.com";
        String newLicenseIssueDate = "2005-02-04";
        String result = updateCustomer("John", "Doe", newDob, newPhone, newEmail, newLicenseIssueDate);
        System.out.println(result);

        System.out.println(customerToString(newEmail));
        System.out.println(deleteCustomer("john.doe@example.com"));
        System.out.println(getCustomerDetails("john.doe@example.com"));
        System.out.println(searchCustomers("doe"));
        System.out.println(getCustomerPolicies("virgil.vandijk@hotmail.com"));
    }

}