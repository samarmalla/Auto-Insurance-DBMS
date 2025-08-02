package com.company;
import java.sql.*;
import java.util.List;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Tester {
    public static void main(String[] args) throws SQLException {

        Connection conn = DriverManager.getConnection("jdbc:postgresql://localhost:5432/insr", "postgres", "asmara");


        // Test creating an agent
        System.out.println("Testing AgentAPI...");
        String agentFirstName = "Rick";
        String agentLastName = "Diaz";
        String agentEmailAddress = "rick.diaz@yahoo.com";

        System.out.println("Creating an agent...");
        AgentAPI.createAgent(agentFirstName, agentLastName, agentEmailAddress);

        // Test updating the agent's details
        System.out.println("\nUpdating agent's details...");
        String updateResultAgent = AgentAPI.updateAgent(agentEmailAddress, "Kylian", "Wrede");
        System.out.println(updateResultAgent);

        // Test searching for agents by email address
        System.out.println("\nSearching for agents by email address...");
        String searchResultAgent = AgentAPI.searchAgents(agentEmailAddress);
        System.out.println("Search results:\n" + searchResultAgent);

        // Test deleting the agent
        System.out.println("\nDeleting the agent...");
        boolean deleteResultAgent = AgentAPI.deleteAgent(agentEmailAddress);
        System.out.println("Agent deleted: " + deleteResultAgent);








        // CustomerAPI

        System.out.println("Testing CustomerAPI...");
        CustomerAPI customerAPI = new CustomerAPI();

        // Test creating a customer
        System.out.println("Creating a customer...");
        customerAPI.createCustomer("John", "Doe", "1980-01-01", "1234567890", "john.doe@example.com", "2000-01-01");

        // Test updating the customer's details
        System.out.println("\nUpdating customer's details...");
        String updateResultCustomer = customerAPI.updateCustomer("John", "Doe", "1985-03-05", "1534566890", "john.doe121@example.com", "2005-02-04");
        System.out.println(updateResultCustomer);

        // Test searching for customers by email address
        System.out.println("\nSearching for customers by email address...");
        String searchResultCustomer = customerAPI.searchCustomers("john.doe@example.com");
        System.out.println("Search results:\n" + searchResultCustomer);

        // Test deleting the customer
        System.out.println("\nDeleting the customer...");
        boolean deleteResultCustomer = customerAPI.deleteCustomer("john.doe@example.com");
        System.out.println("Customer deleted: " + deleteResultCustomer);

        // Test getting customer details
        System.out.println("\nGetting customer details...");
        String customerDetails = customerAPI.getCustomerDetails("john.doe121@example.com");
        System.out.println("Customer details:\n" + customerDetails);

        // Test searching for customers by last name
        System.out.println("\nSearching for customers by last name...");
        String searchResultByLastName = customerAPI.searchCustomers("Doe");
        System.out.println("Search results:\n" + searchResultByLastName);

        // Test getting customer policies
        System.out.println("\nGetting customer policies...");
        List<String> customerPolicies = customerAPI.getCustomerPolicies("virgil.vandijk@hotmail.com");
        System.out.println("Customer policies:\n" + customerPolicies);






        // DrivingHistoryAPI
        System.out.println("Testing DrivingHistoryAPI...");
        DrivingHistoryAPI drivingHistoryAPI = new DrivingHistoryAPI();

        // Get a customer's accident history
        System.out.println("Getting a customer's accident history...");
        String accidentHistory = drivingHistoryAPI.getAccidentHistory("lionel.messi@gmail.com");
        System.out.println(accidentHistory);

        // File a new claim
        System.out.println("\nFiling a new claim...");
        String fileClaimResult = drivingHistoryAPI.fileClaim("lionel.messi@gmail.com", "1ABC234DEF567GHI", "2023-03-15", "Accident", 1500.00);
        System.out.println(fileClaimResult);

        // Get details of a specific claim
        System.out.println("\nGetting details of a specific claim...");
        String claimDetails = drivingHistoryAPI.getClaimDetails("POL001");
        System.out.println(claimDetails);

        // Update a claim
        System.out.println("\nUpdating a claim...");
        String updateClaimResult = drivingHistoryAPI.updateClaim("POL001", "Cost", "2000");
        System.out.println(updateClaimResult);





        // LoyaltyProgramAPI

        System.out.println("Testing LoyaltyProgramAPI...");
        LoyaltyProgramAPI loyaltyProgramAPI = new LoyaltyProgramAPI();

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






        // testing PolicyAPI
        System.out.println("Testing PolicyAPI...");
        PolicyTrackingAPI api = new PolicyTrackingAPI();

        // Test GetPolicyDetails
        System.out.println("Getting details for policy POL001:");
        System.out.println(api.getPolicyDetails("POL001"));

        // Test ListPoliciesByCustomer - Example using Lionel Messi's email
        System.out.println("\nListing policies for customer Lionel Messi:");
        System.out.println(api.listPoliciesByCustomer("lionel.messi@gmail.com"));

        // Test RecordPayment - Example recording a payment for policy POL001
        System.out.println("\nRecording a payment for policy POL001:");
        System.out.println(api.recordPayment("POL001", 150.00, LocalDate.now()));

        // Test GetOverduePayments - Example getting overdue payments as of the current date minus 31 days
        System.out.println("\nRetrieving overdue payments:");
        System.out.println(api.getOverduePayments(LocalDate.now().minusDays(31)));

        // Test HowLongOverdue - Example calculating how long a payment is overdue for policy POL001
        System.out.println("\nCalculating how long a payment is overdue for policy POL001:");
        LocalDate lastPaymentDate = LocalDate.of(2023, 1, 1); // Assuming the last payment date
        LocalDate currentDate = LocalDate.now();
        long overdueDays = api.howLongOverdue(lastPaymentDate, currentDate);
        System.out.println("Policy POL001 is overdue by " + overdueDays + " days.");

        // Test UpdatePolicy method
        String updateResult2 = api.updatePolicy("POL001", LocalDate.of(2025, 1, 1), 500.00, 250.00);
        System.out.println("\nUpdatePolicy Result: " + updateResult2);


        // Test CancelPolicy method
        String cancelResult = api.cancelPolicy("POL002");
        System.out.println("\nCancelPolicy Result: " + cancelResult);







        // Create an instance of RelationshipManagementAPI
        RelationshipManagementAPI relationshipManagementAPI = new RelationshipManagementAPI();

        // Log communication
        System.out.println("Logging communication...");
        String logResult = relationshipManagementAPI.logCommunication("lionel.messi@gmail.com", "2023-03-10", "Follow-up email regarding policy renewal");
        System.out.println(logResult);

        // Get agent ID
        System.out.println("\nGetting agent ID...");
        int agentId = relationshipManagementAPI.getAgentID("pep.guardiola@example.com");
        System.out.println("Agent ID: " + agentId);

        // Assign agent
        System.out.println("\nAssigning agent...");
        String assignResult = relationshipManagementAPI.assignAgent("pep.guardiola@example.comm", "lionel.messi@gmail.com");
        System.out.println(assignResult);

        // Change agent
            String changeResult = relationshipManagementAPI.changeAgent("pep.guardiola@exapmle.com", "jurgen.klopp@example.com", "lionel.messi@gmail.com");
            System.out.println(changeResult);

        // Get agent customers
            System.out.println("\nGetting agent customers...");
            String agentCustomers = relationshipManagementAPI.getAgentCustomers("pep.guardiola@example.com");
            System.out.println("Customers managed by Agent:");
            System.out.println(agentCustomers);

        // Get customer agent
        System.out.println("\nGetting customer agent...");
        String customerAgent = relationshipManagementAPI.getCustomerAgent("lionel.messi@gmail.com");
        System.out.println("Agent details for customer Lionel Messi:");
        System.out.println(customerAgent);







        // Testing Repinder API
        System.out.println("Testing ReminderAPI...");
        ReminderAPI reminderAPI = new ReminderAPI(conn);

// Set a new reminder
        boolean setReminderResult = reminderAPI.setReminder(1, 123456, "2023-12-01", 1);
        System.out.println("Set new reminder result: " + setReminderResult);

// Search for reminders by customerID
        List<String> reminders = reminderAPI.searchReminders(1);
        System.out.println("Search results for CustomerID 1:");
        reminders.forEach(System.out::println);

// Update a reminder's date
        boolean updateReminderResult = reminderAPI.updateReminder(1, "2024-01-01");
        System.out.println("Update reminder result: " + updateReminderResult);

// Delete a reminder
        boolean deleteReminderResult = reminderAPI.deleteReminder(2); // Assuming reminderID 2 exists
        System.out.println("Delete reminder result: " + deleteReminderResult);






        // Testing Vehicel API
        System.out.println("Testing VehicleAPI...");
        VehicleAPI vehicleAPI = new VehicleAPI();

        // Test adding a new vehicle
        System.out.println("Adding a new vehicle...");
        String addResult = VehicleAPI.addVehicle("8XYZ456DEF123GHI", "Nissan", "Altima", 2022, "POL003", "cristiano.ronaldo@gmail.com");
        System.out.println(addResult);

        // Test getting the VIN of a customer's vehicle
        System.out.println("\nGetting the VIN of a customer's vehicle...");
        String vinResult = VehicleAPI.getVehicleVin("cristiano.ronaldo@gmail.com");
        System.out.println("VIN of Cristiano Ronaldo's vehicle: " + vinResult);

        // Test getting the details of a vehicle by its VIN
        System.out.println("\nGetting the details of a vehicle...");
        String vehicleDetails = VehicleAPI.getVehicleDetails("8XYZ456DEF123GHI");
        System.out.println("Details of the vehicle with VIN 8XYZ456DEF123GHI:");
        System.out.println(vehicleDetails);

        // Test searching for vehicles associated with a customer's email address
        System.out.println("\nSearching for vehicles associated with a customer's email address...");
        String searchRes = VehicleAPI.searchVehicles("cristiano.ronaldo@gmail.com");
        System.out.println("Vehicles associated with cristiano.ronaldo@gmail.com:");
        System.out.println(searchRes);



    }
}
