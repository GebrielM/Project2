package application.data;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;

// Sends support ticket information to the campus server.
public class SupportClient {

    private static final String HOST_ADDRESS = "localhost";
    private static final int CONNECTION_PORT = 5000;

    // Submits a ticket and retrieves the server response.
    public String sendTicket(SupportTicket ticket) {

        try (Socket connection =
                     new Socket(HOST_ADDRESS, CONNECTION_PORT);

             DataOutputStream outgoingData = new DataOutputStream(
                     connection.getOutputStream());

             DataInputStream incomingData = new DataInputStream(
                     connection.getInputStream())) {

            outgoingData.writeUTF(ticket.getRequester());
            outgoingData.writeUTF(ticket.getIssueType());
            outgoingData.writeUTF(ticket.getIssueDetails());
            outgoingData.writeUTF(ticket.getUrgency());

            outgoingData.flush();

            return incomingData.readUTF();

        } catch (Exception exception) {

            return "ERROR: Could not connect to server. "
                    + exception.getMessage();
        }
    }
}
