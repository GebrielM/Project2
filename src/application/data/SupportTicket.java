package application.data;

import java.time.LocalDateTime;

// Stores information about an individual campus support ticket.
public class SupportTicket {

    private int ticketNumber;
    private String requester;
    private String issueType;
    private String issueDetails;
    private String urgency;
    private TicketState currentState;
    private LocalDateTime submissionTime;

    // Creates a new ticket.
    public SupportTicket(String requester, String issueType,
                         String issueDetails, String urgency) {

        this.requester = requester;
        this.issueType = issueType;
        this.issueDetails = issueDetails;
        this.urgency = urgency;
        this.currentState = TicketState.PENDING;
        this.submissionTime = LocalDateTime.now();
    }

    // Creates a ticket using information retrieved from MySQL.
    public SupportTicket(int ticketNumber, String requester,
                         String issueType, String issueDetails,
                         String urgency, TicketState currentState,
                         LocalDateTime submissionTime) {

        this.ticketNumber = ticketNumber;
        this.requester = requester;
        this.issueType = issueType;
        this.issueDetails = issueDetails;
        this.urgency = urgency;
        this.currentState = currentState;
        this.submissionTime = submissionTime;
    }

    public int getTicketNumber() {
        return ticketNumber;
    }

    public void setTicketNumber(int ticketNumber) {
        this.ticketNumber = ticketNumber;
    }

    public String getRequester() {
        return requester;
    }

    public String getIssueType() {
        return issueType;
    }

    public String getIssueDetails() {
        return issueDetails;
    }

    public String getUrgency() {
        return urgency;
    }

    public TicketState getCurrentState() {
        return currentState;
    }

    public void setCurrentState(TicketState currentState) {
        this.currentState = currentState;
    }

    public LocalDateTime getSubmissionTime() {
        return submissionTime;
    }

    @Override
    public String toString() {
        return "Ticket #" + ticketNumber + " - "
                + requester + " - "
                + issueType + " - "
                + currentState;
    }
}
