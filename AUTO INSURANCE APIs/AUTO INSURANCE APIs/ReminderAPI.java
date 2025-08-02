package com.company;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReminderAPI {

    private Connection conn;

    public ReminderAPI(Connection conn) {
        this.conn = conn;
    }

    // Set a reminder with description
    public boolean setReminder(int customerID, int confirmationNum, String reminderDate, int reminderTypeID) {
        String sql = "INSERT INTO reminder (customerid, confirmationnum, reminderdate, remindertypeid) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, customerID);
            pstmt.setInt(2, confirmationNum);
            pstmt.setDate(3, java.sql.Date.valueOf(reminderDate));
            pstmt.setInt(4, reminderTypeID);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Search for reminders by various criteria (flexible)
    // Search for reminders by a flexible criteria (reverting to a simple search by customerID)
    public List<String> searchReminders(int customerID) {
        List<String> reminders = new ArrayList<>();
        String sql = "SELECT * FROM reminder WHERE customerid = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, customerID);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                reminders.add(String.format("ReminderID: %d, CustomerID: %d, ConfirmationNum: %d, ReminderDate: %s, ReminderTypeID: %d",
                        rs.getInt("reminderid"), rs.getInt("customerid"), rs.getInt("confirmationnum"), rs.getDate("reminderdate").toString(), rs.getInt("remindertypeid")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return reminders;
    }

    // Update multiple fields of a reminder
    public boolean updateReminder(int reminderID, String newDate) {
        String sql = "UPDATE reminder SET reminderdate = ? WHERE reminderid = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDate(1, java.sql.Date.valueOf(newDate));
            pstmt.setInt(2, reminderID);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Delete a reminder by ID
    // Delete a reminder by ID (No changes needed from previous explanation)
    public boolean deleteReminder(int reminderID) {
        String sql = "DELETE FROM reminder WHERE reminderid = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, reminderID);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public static void main(String[] args) {
        try {
            // Establish a connection to the database
            Connection conn = DriverManager.getConnection("jdbc:postgresql://localhost:5432/insr", "postgres", "asmara");

            // Create an instance of ReminderAPI with the database connection
            ReminderAPI api = new ReminderAPI(conn);

            // Set a new reminder using the corrected parameters
            boolean setReminderResult = api.setReminder(1, 123456, "2023-12-01", 1);
            System.out.println("Set new reminder result: " + setReminderResult);

            // Search for reminders by customerID
            List<String> reminders = api.searchReminders(1);
            System.out.println("Search results for CustomerID 1:");
            reminders.forEach(System.out::println);

            // Update a reminder's date by reminderID
            boolean updateReminderResult = api.updateReminder(1, "2024-01-01");
            System.out.println("Update reminder result: " + updateReminderResult);

            // Delete a reminder by reminderID
            boolean deleteReminderResult = api.deleteReminder(2); // Assuming reminderID 2 exists
            System.out.println("Delete reminder result: " + deleteReminderResult);

            // Close the database connection
            conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}