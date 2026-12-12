package application.portal;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.time.format.DateTimeFormatter;
import java.util.PriorityQueue;

import application.data.SupportTicket;
import application.data.TicketCache;
import application.data.TicketState;
import application.data.User;
import application.data.UserType;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

// Staff landing page: review every request and change its status.
// Built from the staff half of the original CampusSupportApp.
public final class StaffPortal {

    private final User user;

    private final TicketCache ticketCache = new TicketCache();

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

    private StaffPortal(User user) {
        this.user = user;
    }

    // Builds the page. Refuses to build for anyone who is not staff.
    public static Parent create(User user) {

        if (user == null || user.type() != UserType.STAFF) {
            throw new SecurityException(
                    "The staff portal is only available to staff accounts."
            );
        }

        return new StaffPortal(user).build();
    }

    private Parent build() {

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

        VBox.setVgrow(staffTable, Priority.ALWAYS);

        // Shows the full text of whichever request is selected in the table.
        TextArea detailsArea = new TextArea();
        detailsArea.setEditable(false);
        detailsArea.setWrapText(true);
        detailsArea.setPrefRowCount(6);
        detailsArea.setPromptText(
                "Select a request above to read its description."
        );

        staffTable.getSelectionModel().selectedItemProperty().addListener(
                (observed, previousTicket, selectedTicket) ->
                        detailsArea.setText(
                                selectedTicket == null
                                        ? ""
                                        : describe(selectedTicket)
                        )
        );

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

        HBox buttonRow = new HBox(
                10, updateButton, reloadButton, orderingButton
        );

        panel.getChildren().addAll(
                heading,
                staffTable,
                new Label("Request Details:"),
                detailsArea,
                new Label("Change Request Status:"),
                stateSelector,
                buttonRow,
                feedbackMessage
        );

        BorderPane page = new BorderPane();
        page.setTop(PortalRouter.header(user));
        page.setCenter(panel);

        // Load the requests once the page is on screen.
        Platform.runLater(this::refreshTickets);

        return page;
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
            staffTable.setItems(
                    FXCollections.observableArrayList(
                            ticketList
                    )
            );

        } catch (SQLException exception) {

            displayError(
                    "Could not load requests: "
                            + exception.getMessage()
            );
        }
    }

    // Builds the text shown in the details panel for one request.
    static String describe(SupportTicket ticket) {

        DateTimeFormatter format =
                DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a");

        return "Request #" + ticket.getTicketNumber()
                + "   Student: " + ticket.getRequester()
                + "\nCategory: " + ticket.getIssueType()
                + "   Priority: " + ticket.getUrgency()
                + "   Status: " + ticket.getCurrentState()
                + "\nSubmitted: " + ticket.getSubmissionTime().format(format)
                + "\n\n" + ticket.getIssueDetails();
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
}
