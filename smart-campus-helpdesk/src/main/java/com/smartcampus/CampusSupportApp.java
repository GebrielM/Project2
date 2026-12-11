package com.smartcampus;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.PriorityQueue;
import java.util.Comparator;

// Main graphical application for the campus support system.
public class CampusSupportApp extends Application {

    private final TicketCache ticketCache =
            new TicketCache();

    private final SupportClient supportClient =
            new SupportClient();

    // Stores all retrieved support tickets.
    private final ArrayList<SupportTicket> ticketList =
            new ArrayList<>();

    // Organizes outstanding tickets according to urgency.
    private final PriorityQueue<SupportTicket> urgencyQueue =
            new PriorityQueue<>(
                    Comparator.comparingInt(
                            ticket -> calculateUrgency(
                                    ticket.getUrgency()
                            )
                    )
            );

    // Staff interface components.
    private TableView<SupportTicket> staffTable;

    private ComboBox<TicketState> stateSelector;

    // Starts the JavaFX application.
    @Override
    public void start(Stage primaryWindow) {

        TabPane navigation = new TabPane();

        Tab studentPortal = new Tab(
                "Student Portal",
                buildStudentPortal()
        );

        Tab employeePortal = new Tab(
                "Staff Portal",
                buildStaffPortal()
        );

        studentPortal.setClosable(false);
        employeePortal.setClosable(false);

        navigation.getTabs().addAll(
                studentPortal,
                employeePortal
        );

        Scene applicationScene = new Scene(
                navigation, 850, 650
        );

        primaryWindow.setTitle(
                "Smart Campus Help Desk System"
        );

        primaryWindow.setScene(applicationScene);
        primaryWindow.show();

        refreshTickets();
    }

    // Builds the student ticket submission interface.
    private VBox buildStudentPortal() {

        VBox panel = new VBox(12);
        panel.setPadding(new Insets(20));

        Label heading = new Label(
                "Student Service Request"
        );

        heading.setStyle(
                "-fx-font-size: 22px; -fx-font-weight: bold;"
        );

        TextField requesterField = new TextField();
        requesterField.setPromptText("Enter your full name");

        ComboBox<String> issueSelector = new ComboBox<>();

        issueSelector.setItems(
                FXCollections.observableArrayList(
                        "Technical Support",
                        "Classroom Equipment",
                        "Maintenance",
                        "Administrative"
                )
        );

        issueSelector.setPromptText("Select a category");

        TextArea detailsField = new TextArea();
        detailsField.setPromptText(
                "Describe your problem..."
        );

        detailsField.setPrefRowCount(4);

        ComboBox<String> urgencySelector = new ComboBox<>();

        urgencySelector.setItems(
                FXCollections.observableArrayList(
                        "Low", "Normal", "High", "Urgent"
                )
        );

        urgencySelector.setValue("Normal");

        Button submissionButton = new Button(
                "Submit Request"
        );

        Label submissionMessage = new Label();

        // Handles new ticket submissions.
        submissionButton.setOnAction(event -> {

            String requester =
                    requesterField.getText().trim();

            String issueType = issueSelector.getValue();

            String issueDetails =
                    detailsField.getText().trim();

            String urgency = urgencySelector.getValue();

            if (requester.isEmpty()
                    || issueType == null
                    || issueDetails.isEmpty()
                    || urgency == null) {

                submissionMessage.setText(
                        "Please complete all fields."
                );

                return;
            }

            SupportTicket ticket = new SupportTicket(
                    requester,
                    issueType,
                    issueDetails,
                    urgency
            );

            String serverReply =
                    supportClient.sendTicket(ticket);

            submissionMessage.setText(serverReply);

            if (serverReply.startsWith("SUCCESS")) {

                requesterField.clear();
                issueSelector.setValue(null);
                detailsField.clear();
                urgencySelector.setValue("Normal");

                refreshTickets();
            }
        });

        // Student ticket status lookup.
        Label lookupHeading = new Label(
                "Check Existing Request Status"
        );

        TextField ticketNumberField = new TextField();

        ticketNumberField.setPromptText(
                "Enter your request ID"
        );

        Button lookupButton = new Button(
                "Check Request Status"
        );

        Label lookupMessage = new Label();

        // Searches the database for a ticket.
        lookupButton.setOnAction(event -> {

            try {

                int searchedNumber = Integer.parseInt(
                        ticketNumberField.getText().trim()
                );

                ArrayList<SupportTicket> storedTickets =
                        ticketCache.retrieveTickets();

                boolean ticketFound = false;

                for (SupportTicket ticket : storedTickets) {

                    if (ticket.getTicketNumber() == searchedNumber) {

                        lookupMessage.setText(
                                "Request Status: "
                                        + ticket.getCurrentState()
                        );

                        ticketFound = true;
                        break;
                    }
                }

                if (!ticketFound) {

                    lookupMessage.setText(
                            "Request ID not found."
                    );
                }

            } catch (NumberFormatException exception) {

                lookupMessage.setText(
                        "Please enter a valid request ID."
                );

            } catch (SQLException exception) {

                lookupMessage.setText(
                        "Database error: " + exception.getMessage()
                );
            }
        });

        panel.getChildren().addAll(
                heading,
                new Label("Student Name:"),
                requesterField,
                new Label("Request Category:"),
                issueSelector,
                new Label("Description:"),
                detailsField,
                new Label("Priority:"),
                urgencySelector,
                submissionButton,
                submissionMessage,
                new Separator(),
                lookupHeading,
                ticketNumberField,
                lookupButton,
                lookupMessage
        );

        return panel;
    }

    // Builds the staff management interface.
    private VBox buildStaffPortal() {

        VBox panel = new VBox(12);
        panel.setPadding(new Insets(20));

        Label heading = new Label(
                "Help Desk Staff Portal"
        );

        heading.setStyle(
                "-fx-font-size: 22px; -fx-font-weight: bold;"
        );

        staffTable = new TableView<>();

        // Ticket identification column.
        TableColumn<SupportTicket, Integer> numberColumn =
                new TableColumn<>("ID");

        numberColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleIntegerProperty(
                        data.getValue().getTicketNumber()
                ).asObject()
        );

        // Student name column.
        TableColumn<SupportTicket, String> requesterColumn =
                new TableColumn<>("Student");

        requesterColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getRequester()
                )
        );

        // Issue category column.
        TableColumn<SupportTicket, String> typeColumn =
                new TableColumn<>("Category");

        typeColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getIssueType()
                )
        );

        // Urgency column.
        TableColumn<SupportTicket, String> urgencyColumn =
                new TableColumn<>("Priority");

        urgencyColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getUrgency()
                )
        );

        // Current state column.
        TableColumn<SupportTicket, String> stateColumn =
                new TableColumn<>("Status");

        stateColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getCurrentState().toString()
                )
        );

        staffTable.getColumns().add(numberColumn);
        staffTable.getColumns().add(requesterColumn);
        staffTable.getColumns().add(typeColumn);
        staffTable.getColumns().add(urgencyColumn);
        staffTable.getColumns().add(stateColumn);

        // Allows staff to select a replacement ticket state.
        stateSelector = new ComboBox<>();

        stateSelector.setItems(
                FXCollections.observableArrayList(
                        TicketState.values()
                )
        );

        stateSelector.setPromptText(
                "Select new status"
        );

        Button updateButton = new Button(
                "Update Request Status"
        );

        Button reloadButton = new Button(
                "Refresh Requests"
        );

        Button orderingButton = new Button(
                "Show Priority Order"
        );

        Label feedbackMessage = new Label();

        // Updates the selected ticket.
        updateButton.setOnAction(event -> {

            SupportTicket selectedTicket =
                    staffTable.getSelectionModel()
                            .getSelectedItem();

            TicketState replacementState =
                    stateSelector.getValue();

            if (selectedTicket == null
                    || replacementState == null) {

                feedbackMessage.setText(
                        "Select a request and a new status."
                );

                return;
            }

            try {

                boolean successful =
                        ticketCache.changeTicketState(
                                selectedTicket.getTicketNumber(),
                                replacementState
                        );

                if (successful) {

                    feedbackMessage.setText(
                            "Request updated successfully."
                    );

                    refreshTickets();

                } else {

                    feedbackMessage.setText(
                            "Request could not be updated."
                    );
                }

            } catch (SQLException exception) {

                feedbackMessage.setText(
                        "Database error: " + exception.getMessage()
                );
            }
        });

        // Reloads tickets from the database.
        reloadButton.setOnAction(
                event -> refreshTickets()
        );

        // Displays outstanding tickets in priority order.
        orderingButton.setOnAction(event -> {

            if (urgencyQueue.isEmpty()) {

                feedbackMessage.setText(
                        "There are no requests."
                );

                return;
            }

            // Copies the queue without changing the original.
            PriorityQueue<SupportTicket> queueCopy =
                    new PriorityQueue<>(urgencyQueue);

            StringBuilder ordering =
                    new StringBuilder("Priority Order: ");

            while (!queueCopy.isEmpty()) {

                SupportTicket nextTicket = queueCopy.poll();

                ordering.append("#")
                        .append(nextTicket.getTicketNumber())
                        .append(" (")
                        .append(nextTicket.getUrgency())
                        .append(") ");
            }

            feedbackMessage.setText(ordering.toString());
        });

        panel.getChildren().addAll(
                heading,
                staffTable,
                new Label("Change Request Status:"),
                stateSelector,
                updateButton,
                reloadButton,
                orderingButton,
                feedbackMessage
        );

        return panel;
    }

    // Retrieves database records and refreshes application collections.
    private void refreshTickets() {

        try {

            ticketList.clear();
            urgencyQueue.clear();

            // Retrieve existing tickets.
            ticketList.addAll(
                    ticketCache.retrieveTickets()
            );

            for (SupportTicket ticket : ticketList) {

                // Only outstanding tickets are prioritized.
                if (ticket.getCurrentState()
                        != TicketState.COMPLETED) {

                    urgencyQueue.add(ticket);
                }
            }

            // Refresh the staff table.
            if (staffTable != null) {

                staffTable.setItems(
                        FXCollections.observableArrayList(
                                ticketList
                        )
                );
            }

        } catch (SQLException exception) {

            displayError(
                    "Could not load requests: "
                            + exception.getMessage()
            );
        }
    }

    // Assigns numerical values to urgency levels.
    private static int calculateUrgency(String urgency) {

        switch (urgency.toUpperCase()) {

            case "URGENT":
                return 1;

            case "HIGH":
                return 2;

            case "NORMAL":
                return 3;

            case "LOW":
                return 4;

            default:
                return 5;
        }
    }

    // Displays application errors.
    private void displayError(String message) {

        Alert errorDialog = new Alert(
                Alert.AlertType.ERROR
        );

        errorDialog.setTitle("Application Error");

        errorDialog.setHeaderText(
                "Something went wrong."
        );

        errorDialog.setContentText(message);

        errorDialog.showAndWait();
    }

    // Launches the JavaFX application.
    public static void main(String[] args) {

        launch(args);
    }
}
