package network;

import network.enums.Command;
import network.enums.ServerResponse;
import org.apache.commons.net.telnet.TelnetClient;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class Client {

    private final TelnetClient telnet;
    private       InputStream  input;
    private       OutputStream output;

    public Client() {
        telnet = new TelnetClient();
    }

    // Open telnet socket to a server and grab input and output
    public void connect(String host, int port) throws IOException {
        telnet.connect(host, port);

        input  = telnet.getInputStream();
        output = telnet.getOutputStream();
    }

    // Close the connection
    public void disconnect() throws IOException {
        telnet.disconnect();
    }

    /*
        Serialize command + arguments into e.g. SIGN_UP bohdan   123
                                                   ^       ^      ^
                                                command username password
    */
    public void sendCommand(Command command, String... args) throws IOException {
        String message = command.name();

        if (args.length > 0) {
            message += " " + String.join(" ", args);
        }

        output.write((message + "\n").getBytes());
        output.flush();
    }

    // Wait for server to reply and return a response
    public ServerResponse readResponse() throws IOException {
        byte[] buffer = new byte[1024];
        int bytesRead = input.read(buffer);
        if (bytesRead == -1)
            return ServerResponse.UNKNOWN;

        return ServerResponse.fromString(new String(buffer, 0, bytesRead).trim());
    }
}
