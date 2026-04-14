import network.Server;

/*
    Creates a singleton instance of Server at given port(now 23 for telnet)
 */

public class ServerMain {
    public static void main(String[] args) throws Exception {
        Server server = Server.getInstance(23);
        server.start();
    }
}