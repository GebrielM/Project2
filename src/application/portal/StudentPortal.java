package application.portal;

import java.sql.SQLException;
import java.util.ArrayList;

import application.data.SupportClient;
import application.data.SupportTicket;
import application.data.TicketCache;
import application.data.User;
import application.data.UserType;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

// Student landing page: submit a help desk request and check its status.
// Built from the student half of the original CampusSupportApp.
public final class StudentPortal {

    private final User user;

    private final TicketCache ticketCache = new TicketCache();

    private final SupportClient supportClient = new SupportClient();

    private StudentPortal(User user) {
        this.user = user;
    }

    // Builds the page. Refuses to build for anyone who is not a student.
    public static Parent create(User user) {

        if (user == null || user.type() != UserType.STUDENT) {
            throw new SecurityException(
                    "The student portal is only available to student accounts."
            );
        }

        return new StudentPortal(user).build();
    }

    private Parent build() {

        VBox panel = new VBox(12);
        panel.setPadding(new Insets(20));

        Label heading = new Label(
                "Student Service Request"
        );

        heading.setStyle(
                "-fx-font-size: 22px; -fx-font-weight: bold;"
        );

        // The request is always filed under the logged-in student's account.
        TextField requesterField = new TextField(user.username());
        requesterField.setEditable(false);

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

            String issueType = issueSelector.getValue();

            String issueDetails =
                    detailsField.getText().trim();

            String urgency = urgencySelector.getValue();

            if (issueType == null
                    || issueDetails.isEmpty()
                    || urgency == null) {

                submissionMessage.setText(
                        "Please complete all fields."
                );

                return;
            }

            SupportTicket ticket = new SupportTicket(
                    user.username(),
                    issueType,
                    issueDetails,
                    urgency
            );

            String serverReply =
                    supportClient.sendTicket(ticket);

            submissionMessage.setText(serverReply);

            // The server answers "Request #: N submitted." on success and
            // "ERROR: ..." on failure, so anything else than an error is a success.
            if (!serverReply.startsWith("ERROR")) {

                issueSelector.setValue(null);
                detailsField.clear();
                urgencySelector.setValue("Normal");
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

        // Searches the database for one of THIS student's tickets.
        lookupButton.setOnAction(event -> {

            try {

                int searchedNumber = Integer.parseInt(
                        ticketNumberField.getText().trim()
                );

                ArrayList<SupportTicket> storedTickets =
                        ticketCache.retrieveTicketsFor(user.username());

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
                new Label("Submitting as:"),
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

        ScrollPane scroller = new ScrollPane(panel);
        scroller.setFitToWidth(true);

        BorderPane page = new BorderPane();
        page.setTop(PortalRouter.header(user));
        page.setCenter(scroller);

        return page;
    }
}
