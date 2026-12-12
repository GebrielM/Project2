package application.data;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

// Receives and processes incoming campus support tickets.
public class SupportServer {

    private static final int CONNECTION_PORT = 5000;

    public static void main(String[] args) {

        TicketCache ticketStorage = new TicketCache();

        try (ServerSocket listeningSocket =
                     new ServerSocket(CONNECTION_PORT)) {

            System.out.println("Campus Support Server is running: ");
            System.out.println("Waiting for incoming connections: ");

            while (true) {

                try (Socket connectedClient = listeningSocket.accept();
                     DataInputStream receivedData = new DataInputStream(
                             connectedClient.getInputStream());
                     DataOutputStream returnedData = new DataOutputStream(
                             connectedClient.getOutputStream())) {

                    System.out.println("A client has connected.");

                    String requester = receivedData.readUTF();
                    String issueType = receivedData.readUTF();
                    String issueDetails = receivedData.readUTF();
                    String urgency = receivedData.readUTF();

                    SupportTicket newTicket = new SupportTicket(
                            requester,
                            issueType,
                            issueDetails,
                            urgency
                    );

                    int ticketNumber =
                            ticketStorage.saveTicket(newTicket);

                    if (ticketNumber > 0) {

                        returnedData.writeUTF(
                                "Request #: " + ticketNumber
                                        + " submitted."
                        );

                    } else {

                        returnedData.writeUTF(
                                "ERROR: Request could not be saved."
                        );
                    }

                    returnedData.flush();

                    System.out.println(
                            "Ticket received from " + requester
                    );

                } catch (Exception exception) {

                    System.out.println(
                            "Client processing error: "
                                    + exception.getMessage()
                    );
                }
            }

        } catch (IOException exception) {

            System.out.println(
                    "Server startup error: " + exception.getMessage()
            );
        }
    }
}
