package fn10.mods.riptide.networking;

import fn10.mods.riptide.Riptide;
import org.apache.logging.log4j.core.jmx.Server;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;

import static fn10.mods.riptide.Riptide.LOGGER;

public class RiptideNetwork {

    ///Must always start with 1150, the client reads it to tell what the next 4 bytes are going to be.
    public static final int VersionInt = 0x1150_0000;
    public static final int ReceivingVersionMask = 0x1151;

    public void acceptClient(Socket socket)  {
        try {
            LOGGER.info("Client connecting from {}...", socket.getInetAddress().getHostAddress());
            OutputStream sending = socket.getOutputStream();
            InputStream receiving = socket.getInputStream();
            sending.write("hello client, sending server data soon.".getBytes());
            sending.write(VersionInt);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public RiptideNetwork(ServerSocket socket) throws IOException {
        LOGGER.info("Listening for client connects at {}", socket.getLocalPort());

       new Thread(() -> {
           while (true) {
               try {
                   Socket client = socket.accept();
                   new Thread(() -> {
                   acceptClient(client);
                   },"RiptideClient-"+client.hashCode()).start();
               } catch (IOException e) {
                   throw new RuntimeException(e);
               }
           }
       },"RiptideNetworkListeningThread").start();
    }

    public static void start() throws IOException {
        ServerSocket socket = new ServerSocket(1150);
        new RiptideNetwork(socket);
    }
}
