package com.company;

import java.sql.*;

import static com.company.CustomerAPI.*;

public class database {

    public static void main(String[] args) {

        // Database connection details
        String url = "jdbc:postgresql://localhost:5432/insr"; // Connection URL
        String user = "postgres"; // Database username
        String password = "asmara"; // Database password

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            System.out.println("Connected to the insr database successfully.");

            // Select records from each table
            selectAllRecords(conn, "Customers");
            selectAllRecords(conn, "Agents");
            selectAllRecords(conn, "Vehicles");
            selectAllRecords(conn, "Policy");
            selectAllRecords(conn, "VehiclePolicy");
            selectAllRecords(conn, "Claims");
            selectAllRecords(conn, "Address");
            selectAllRecords(conn, "Billing");
            selectAllRecords(conn, "CustomerPolicy");
            selectAllRecords(conn, "Reminder");
            selectAllRecords(conn, "ReminderType");
            selectAllRecords(conn, "CommunicationHistory");
            selectAllRecords(conn, "LoyaltyProgram");
            selectAllRecords(conn, "LoyaltyLevels");
            selectAllRecords(conn, "DrivingHistory");


            // CustomerAPI

            System.out.println("Testing CustomerAPI...");
            CustomerAPI customerAPI = new CustomerAPI();

            // Test creating a customer
            System.out.println("Creating a customer...");
            customerAPI.createCustomer("John", "Doe", "1980-01-01", "1234567890", "john.doe@example.com", "2000-01-01");


            selectAllRecords(conn, "Customers");






             // Test creating an agent
        System.out.println("Testing AgentAPI...");
        String agentFirstName = "Rick";
        String agentLastName = "Diaz";
        String agentEmailAddress = "rick.diaz@yahoo.com";

        System.out.println("Creating an agent...");
        AgentAPI.createAgent(agentFirstName, agentLastName, agentEmailAddress);
         selectAllRecords(conn, "Agents");







            // Get a customer's Driving history
            String accidentHistory = DrivingHistoryAPI.getAccidentHistory("lionel.messi@gmail.com");
            System.out.println("Accident History of Lionel Messi:");
            System.out.println(accidentHistory);




/*

            loyaltyProgramAPI loyaltyProgramAPI = new loyaltyProgramAPI();

            // Test getting the current loyalty level of a customer
        System.out.println("Getting the current loyalty level of a customer...");
        String currentLevel = loyaltyProgramAPI.getStatusLevel("lionel.messi@gmail.com");
        System.out.println(currentLevel);

// Test updating the loyalty level of a customer
        System.out.println("\nUpdating the loyalty level of a customer...");
        String updateResult = loyaltyProgramAPI.updateStatus("lionel.messi@gmail.com", 5);
        System.out.println(updateResult);

// Test getting the updated loyalty level of a customer
        System.out.println("\nGetting the updated loyalty level of a customer...");
        String updatedLevel = loyaltyProgramAPI.getStatusLevel("lionel.messi@gmail.com");
        System.out.println(updatedLevel);

*/






            // Test adding a new vehicle
        System.out.println("Adding a new vehicle...");
        String addResult = VehicleAPI.addVehicle("8XYZ456DEF123GHI", "Nissan", "Altima", 2022, "POL003", "cristiano.ronaldo@gmail.com");
        System.out.println(addResult);

        selectAllRecords(conn, "Vehicles");



        } catch (SQLException e) {
            System.out.println("Connection failure.");
            e.printStackTrace();
        }
    }

    private static void selectAllRecords(Connection conn, String tableName) throws SQLException {
        System.out.println("Selecting all records from " + tableName + ":");
        try (Statement stmt = conn.createStatement()) {

            System.out.println("------------"+ tableName+"--------------");
            String query = "SELECT * FROM " + tableName + ";";
            try (ResultSet rs = stmt.executeQuery(query)) {
                ResultSetMetaData rsmd = rs.getMetaData();
                int columnsNumber = rsmd.getColumnCount();

                // Print column names
                for (int i = 1; i <= columnsNumber; i++) {
                    if (i > 1) System.out.print(",  ");
                    System.out.print(rsmd.getColumnName(i));
                }
                System.out.println();

                // Process the result set
                while (rs.next()) {
                    for (int i = 1; i <= columnsNumber; i++) {
                        if (i > 1) System.out.print(",  ");
                        String columnValue = rs.getString(i);
                        System.out.print(columnValue);
                    }
                    System.out.println();
                }
            }
        }
        System.out.println();
    }
}

