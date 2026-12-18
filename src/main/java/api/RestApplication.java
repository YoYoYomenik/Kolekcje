package api;

import com.sun.net.httpserver.HttpServer;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.io.IOException;
import java.net.InetSocketAddress;

public class RestApplication {
    static HttpServer start(EntityManagerFactory factory, int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", new StoreController(new StoreService(factory)));
        server.start();
        return server;
    }

    public static void main(String[] args) throws IOException {
        try (var factory = Persistence.createEntityManagerFactory("KolekcjePU")) {
            HttpServer server = start(factory, 8080);
            var shutdown = new java.util.concurrent.CountDownLatch(1);
            Runtime.getRuntime().addShutdownHook(new Thread(shutdown::countDown));
            System.out.println("API: http://127.0.0.1:8080/api/storemanager");
            try {
                shutdown.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                server.stop(0);
            }
        }
    }
}

