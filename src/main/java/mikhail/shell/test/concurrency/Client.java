package mikhail.shell.test.concurrency;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.UUID;

public class Client {
    private final String id;
    private Socket socket;
    private InputStream input;
    private OutputStream output;

    public Client() {
        id = UUID.randomUUID().toString();
    }

    public void connect() throws IOException {
        socket = new Socket();
        socket.connect(new InetSocketAddress("localhost", 4000));
        input = socket.getInputStream();
        output = socket.getOutputStream();
    }

    public byte[] send(final byte[] request) throws IOException {
        output.write(request);
        return input.readNBytes(16);
    }

    public void disconnect() throws IOException {
        input.close();
        output.close();
        socket.close();
    }

    static void main() throws IOException {
        final Client client = new Client();
        final Scanner scanner = new Scanner(System.in);
        client.connect();
        while (true) {
            System.out.println("Write a line");
            final String requestLine = scanner.nextLine();
            final byte[] request = requestLine.getBytes(StandardCharsets.UTF_8);
            final byte[] response = client.send(request);
            final String responseLine = new String(response);
            System.out.println(responseLine);
        }
    }
}
