import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class TcpEchoApp {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int PORT = 5000;

    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Usage:");
            System.out.println("  java TcpEchoApp server");
            System.out.println("  java TcpEchoApp client");
            return;
        }

        if (args[0].equalsIgnoreCase("server")) {
            startServer();
        } else if (args[0].equalsIgnoreCase("client")) {
            startClient();
        } else {
            System.out.println("Please choose either 'server' or 'client'.");
        }
    }

    private static void startServer() {
        System.out.println("Starting echo server on port " + PORT + "...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Waiting for a client...");

            try (Socket clientSocket = serverSocket.accept();
                 BufferedReader input = new BufferedReader(
                         new InputStreamReader(clientSocket.getInputStream()));
                 PrintWriter output = new PrintWriter(
                         clientSocket.getOutputStream(), true)) {

                System.out.println("Client connected.");

                String message;
                while ((message = input.readLine()) != null) {
                    System.out.println("Received: " + message);
                    output.println(message);

                    if (message.equalsIgnoreCase("exit")) {
                        System.out.println("Exit received. Server stopped.");
                        break;
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    private static void startClient() {
        try (Socket socket = new Socket(SERVER_ADDRESS, PORT);
             BufferedReader serverInput = new BufferedReader(
                     new InputStreamReader(socket.getInputStream()));
             PrintWriter serverOutput = new PrintWriter(
                     socket.getOutputStream(), true);
             BufferedReader consoleInput = new BufferedReader(
                     new InputStreamReader(System.in))) {

            System.out.println("Connected to the echo server.");
            System.out.println("Type a message, or type 'exit' to quit.");

            while (true) {
                System.out.print("You: ");
                String message = consoleInput.readLine();

                if (message == null) {
                    break;
                }

                serverOutput.println(message);

                String echoedMessage = serverInput.readLine();
                if (echoedMessage == null) {
                    System.out.println("The server closed the connection.");
                    break;
                }

                System.out.println("Server: " + echoedMessage);

                if (message.equalsIgnoreCase("exit")) {
                    System.out.println("Connection closed.");
                    break;
                }
            }
        } catch (Exception e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }
}
