package mikhail.shell.test.concurrency;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.StructuredTaskScope;

public class Server {
    private final List<Socket> clients;
    private ServerSocket server;

    public Server() {
        clients = new ArrayList<>();
    }

    public void start() throws IOException {
        server = new ServerSocket();
        server.bind(new InetSocketAddress("localhost", 4000));
        try (final var taskScope = StructuredTaskScope.open()) {
            taskScope.fork(
                    () -> {
                        while(true) {
                            final Socket newClient = server.accept();
                            clients.add(newClient);
                            Thread.sleep(100); // TODO replace it with non-blocking code
                        }
                    }
            );
            clients.forEach(
                    client -> {
                        taskScope.fork(
                                () -> {
                                    try(
                                            final var input = client.getInputStream();
                                            final var output = client.getOutputStream()
                                    ) {
                                        while (true) {
                                            final byte[] request = input.readNBytes(16);
                                            final byte[] response = handleRequest(request);
                                            output.write(response);
                                        }
                                    } catch (IOException e) {
                                        throw new RuntimeException(e);
                                    }
                                }
                        );
                    }
            );
        } catch (Exception e) {
            System.out.println("Failed to start the server");
        }
    }

    public byte[] handleRequest(final byte[] request) {
        byte[] echo = "ECHO: ".getBytes(StandardCharsets.UTF_8);
        byte[] result = new byte[echo.length + request.length];
        return echo;
    }

    public void close() throws IOException {
        try (final var task = StructuredTaskScope.open()) {
            clients.forEach(
                    socket -> {
                        task.fork(
                                () -> {
                                    try {
                                        socket.close();
                                    } catch (IOException e) {
                                        throw new RuntimeException(e);
                                    }
                                }
                        );
                    }
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        server.close();
    }
    static void main() throws IOException {
        try(final var scope = StructuredTaskScope.open()) {
            final Server server = new Server();
            server.start();
            scope.join();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}