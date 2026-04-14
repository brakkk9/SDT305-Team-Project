package network;

import db.data_models.User;
import db.repos.UserRepository;
import network.enums.Command;
import network.enums.ServerResponse;

import java.io.IOException;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;

import java.sql.SQLException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class Server {

    private static Server instance;

    private final int                         port;
    private       ServerSocket                serverSocket;
    // Increments every time a new client connects. A unique ID for each client
    private final AtomicInteger               clientCounter = new AtomicInteger(0);
    // Maps client ID to their output stream, so the server knows where to write responses
    private final Map<Integer,  OutputStream> clientOutputs = new ConcurrentHashMap<>();
    // Storage of currently logged-in usernames
    private final Set<String>                 loggedInUsers = ConcurrentHashMap.newKeySet();
    // Storage of which user belongs to which client
    private final Map<Integer, String>        clientUsers = new ConcurrentHashMap<>();

    private Server(int port) { this.port = port; }

    public static Server getInstance(int port) {
        if (instance == null)
            instance = new Server(port);

        return instance;
    }

    public void start() throws IOException {
        // Create a new socket and start listening
        serverSocket = new ServerSocket(port);
        System.out.println("Server listening on port: " + port);

        while (!serverSocket.isClosed()) {
            Socket clientSocket = serverSocket.accept();
            int    clientId     = clientCounter.incrementAndGet();  // Increment the counter when the client connects

            System.out.println("Client #" + clientId + " connected");

            // Create a new thread for the client
            Thread clientThread = new Thread(() -> {
                handleClient(clientSocket, clientId);
            });

            clientThread.setDaemon(true);  // Kill the thread automatically when the server stops
            clientThread.start();
        }
    }

    public void stop() throws IOException {
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
            System.out.println("Server Stopped");
        }
    }

    private void handleClient(Socket socket, int clientId) {
        try {
            clientOutputs.put(clientId, socket.getOutputStream());  // Register client output so the server can write responses to it later

            var    input  = socket.getInputStream();
            byte[] buffer = new byte[1024];  // 1024 should be more than enough
            int    bytesRead;

            // Wait until the client sends something. When -1 - client has disconnected
            while ((bytesRead = input.read(buffer)) != -1) {
                String raw      = new String(buffer, 0, bytesRead).trim();
                Command command = Command.fromString(raw);
                dispatch(clientId, command, raw);
            }
        } catch (IOException e) {
            System.out.println("Client #" + clientId + " error: " + e.getMessage());
        } finally {
            // Remove the user from the client and remove from logged-in users
            String username = clientUsers.remove(clientId);
            if (username != null)
                loggedInUsers.remove(username);

            clientOutputs.remove(clientId);  // Remove the client
            System.out.println("Client #" + clientId + " disconnected.");
        }
    }

    private void dispatch(int clientId, Command command, String raw) {
        String[] parts = raw.split(" ");  // "SIGN_UP bohdan 123" -> ["SIGN_UP", "bohdan", 123]

        // Each command dispatches callback based on type
        switch (command) {
            case LOG_IN  -> onLogIn(clientId, parts[1], parts[2]);
            case SIGN_UP -> onSignUp(clientId, parts[1], parts[2]);
            case UNKNOWN -> System.out.println("Client #" + clientId + " sent unknown command: " + raw);
        }
    }


    private void sendResponse(int clientId, ServerResponse response) throws IOException {
        // Find the corresponding client's output stream and write the response there
        OutputStream output = clientOutputs.get(clientId);
        if (output != null) {
            output.write((response.name() + "\n").getBytes());
            output.flush();
        }
    }

    // -------------------
    // ---- Callbacks ----
    // -------------------

    private void onLogIn(int clientId, String username, String password) {
        // Get the user with a given name from a database
        // If user not found - return USER_NOT_FOUND
        // If user was found but incorrect password was provided - return WRONG_PASSWORD
        // If user wants to log-in, but the user is already logged in in a different client - return ALREADY_LOGGED_IN
        // Otherwise return LOG_IN_OK
        try {
            UserRepository repo = new UserRepository();
            User user           = repo.getUser(username);

            if (user == null) {
                sendResponse(clientId, ServerResponse.USER_NOT_FOUND);
            } else if (!user.getPassword().equals(password)) {
                sendResponse(clientId, ServerResponse.WRONG_PASSWORD);
            } else if (loggedInUsers.contains(username)) {
                sendResponse(clientId, ServerResponse.ALREADY_LOGGED_IN);
            } else {
                loggedInUsers.add(username);
                clientUsers  .put(clientId, username);

                sendResponse(clientId, ServerResponse.LOG_IN_OK);
            }
        } catch (SQLException | IOException e) {
            System.out.println("Client #" + clientId + " error: " + e.getMessage());
        }
    }

    private void onSignUp(int clientId, String username, String password) {
        // Check if password's length is too short(< 8). Return PASSWORD_TOO_SHORT
        // If a user with the given username already exists - return USERNAME_TAKEN
        // Otherwise return SIGN_UP_OK
        try {
            if (password.length() < 8) {
                sendResponse(clientId, ServerResponse.PASSWORD_TOO_SHORT);
                return;
            }

            UserRepository repo = new UserRepository();
            if (repo.getUser(username) != null) {
                sendResponse(clientId, ServerResponse.USERNAME_TAKEN);
            } else {
                repo.addUser(username, password);
                /* Commented out for now, since doesn't allow to test log in if already signed up. Will make sense once we transition to the same screen as login
                    // Users that just signed-up should also be considered as logged-in, to prevent logging into the same account from multiple clients
                    loggedInUsers.add(username);
                    clientUsers.put(clientId, username);
                */

                sendResponse(clientId, ServerResponse.SIGN_UP_OK);
            }
        } catch (SQLException | IOException e) {
            System.out.println("Client #" + clientId + " error: " + e.getMessage());
        }
    }
}
