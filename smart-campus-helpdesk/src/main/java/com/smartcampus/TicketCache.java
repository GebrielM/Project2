package com.smartcampus;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;

// Manages database operations for campus support tickets.
public class TicketCache {

    // Saves a new support ticket.
    public int saveTicket(SupportTicket ticket) throws SQLException {

        String query = "INSERT INTO service_requests "
                + "(student_name, category, description, priority, status) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = MySqlConnection.openConnection();
             PreparedStatement command = connection.prepareStatement(
                     query, Statement.RETURN_GENERATED_KEYS)) {

            command.setString(1, ticket.getRequester());
            command.setString(2, ticket.getIssueType());
            command.setString(3, ticket.getIssueDetails());
            command.setString(4, ticket.getUrgency());
            command.setString(5, ticket.getCurrentState().name());

            command.executeUpdate();

            try (ResultSet generatedIds = command.getGeneratedKeys()) {

                if (generatedIds.next()) {

                    int generatedId = generatedIds.getInt(1);

                    ticket.setTicketNumber(generatedId);

                    return generatedId;
                }
            }
        }

        return -1;
    }

    // Retrieves all support tickets.
    public ArrayList<SupportTicket> retrieveTickets()
            throws SQLException {

        ArrayList<SupportTicket> ticketCollection = new ArrayList<>();

        String query =
                "SELECT * FROM service_requests ORDER BY created_at DESC";

        try (Connection connection = MySqlConnection.openConnection();
             Statement command = connection.createStatement();
             ResultSet records = command.executeQuery(query)) {

            while (records.next()) {

                Timestamp storedTime = records.getTimestamp("created_at");

                LocalDateTime submissionTime =
                        storedTime.toLocalDateTime();

                SupportTicket ticket = new SupportTicket(
                        records.getInt("id"),
                        records.getString("student_name"),
                        records.getString("category"),
                        records.getString("description"),
                        records.getString("priority"),
                        TicketState.valueOf(records.getString("status")),
                        submissionTime
                );

                ticketCollection.add(ticket);
            }
        }

        return ticketCollection;
    }

    // Changes the state of an existing ticket.
    public boolean changeTicketState(
            int ticketNumber, TicketState updatedState)
            throws SQLException {

        String query =
                "UPDATE service_requests SET status = ? WHERE id = ?";

        try (Connection connection = MySqlConnection.openConnection();
             PreparedStatement command =
                     connection.prepareStatement(query)) {

            command.setString(1, updatedState.name());
            command.setInt(2, ticketNumber);

            return command.executeUpdate() > 0;
        }
    }
}
