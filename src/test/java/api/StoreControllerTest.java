package api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import jakarta.persistence.*;
import org.junit.jupiter.api.*;
import java.net.URI;
import java.net.http.*;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class StoreControllerTest {
    private EntityManagerFactory factory;
    private HttpServer server;
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper json = new ObjectMapper();

    @BeforeEach
    void start() throws Exception {
        factory = Persistence.createEntityManagerFactory("KolekcjePU", Map.of(
                "jakarta.persistence.jdbc.url", "jdbc:h2:mem:restTest",
                "hibernate.hbm2ddl.auto", "create-drop", "hibernate.show_sql", "false"));
        server = RestApplication.start(factory, 0);
    }

    @AfterEach
    void stop() {
        if (server != null) server.stop(0);
        if (factory != null) factory.close();
    }

    private String send(String method, String path, String body, int expected) throws Exception {
        URI uri = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/api/" + path);
        var request = HttpRequest.newBuilder(uri).header("Content-Type", "application/json")
                .method(method, HttpRequest.BodyPublishers.ofString(body)).build();
        var result = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(expected, result.statusCode(), method + " " + path + " " + result.body());
        if (expected >= 400) assertTrue(json.readTree(result.body()).hasNonNull("error"));
        if (path.endsWith("/csv") && expected == 200)
            assertTrue(result.headers().firstValue("Content-Type").orElse("").startsWith("text/csv"));
        return result.body();
    }

    private String get(String path) throws Exception {
        return send("GET", path, "", 200);
    }

    private static final String BRANCH = """
            {"branchName":"Łódź;Centrum","maxCapacity":1}
            """;
    private static final String LAPTOP = """
            {"branchId":1,"model":"X1","brand":"Lenovo","condition":"Sprawny","year":2024,
             "price":3200,"serialNumber":"ABC","processor":"i5","graphicsCard":"Iris","ram":16}
            """;

    @Test
    void lifecycle() throws Exception {
        assertEquals(1, json.readTree(send("POST", "branch", BRANCH, 201)).get("id").asLong());
        assertEquals(1, json.readTree(get("storemanager")).size());
        assertEquals(0, json.readTree(get("branch/1")).get("count").asInt());
        assertEquals(1, json.readTree(send("POST", "laptop", LAPTOP, 201)).get("id").asLong());
        assertEquals("X1", json.readTree(get("laptop/1")).get("model").asText());
        assertEquals(1, json.readTree(get("branch/1/laptop")).size());
        assertEquals(100.0, json.readTree(get("branch/1/fill")).get("fillPercent").asDouble());
        send("POST", "laptop", LAPTOP.replace("X1", "X2"), 409);
        send("POST", "rating", "{\"branchId\":1,\"score\":5}", 201);
        assertEquals(5, json.readTree(get("branch/1/rating")).get(0).get("score").asInt());
        String csv = get("branch/1/csv");
        assertTrue(csv.contains("\"Łódź;Centrum\";1;X1;Lenovo"));
        assertTrue(csv.contains("3200"));
        assertEquals(csv, get("branch/csv"));
        send("DELETE", "laptop/1", "", 204);
        send("GET", "laptop/1", "", 404);
        assertEquals(0, json.readTree(get("branch/1/fill")).get("fillPercent").asDouble());
        send("POST", "laptop", LAPTOP, 201);
        send("DELETE", "branch/1", "", 204);
        send("GET", "laptop/2", "", 404);
        assertEquals("[]", get("storemanager"));
    }

    @Test
    void invalidRequests() throws Exception {
        send("POST", "branch", BRANCH.replace(":1", ":0"), 400);
        send("POST", "branch", "bad", 400);
        send("POST", "laptop", LAPTOP.replace("3200", "-1"), 400);
        send("POST", "laptop", LAPTOP, 404);
        send("POST", "rating", "{\"branchId\":1,\"score\":6}", 400);
        send("POST", "rating", "{\"branchId\":1,\"score\":2.5}", 400);
        send("GET", "branch/abc", "", 400);
        send("GET", "branch/99/csv", "", 404);
        send("DELETE", "branch/99", "", 404);
        send("DELETE", "laptop/99", "", 404);
        send("GET", "rating", "", 405);
        assertEquals("[]", get("storemanager"));
    }
}
