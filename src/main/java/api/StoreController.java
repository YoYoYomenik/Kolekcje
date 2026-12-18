package api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.*;
import com.sun.net.httpserver.*;
import java.io.IOException;
import java.util.Map;
import static java.nio.charset.StandardCharsets.UTF_8;
import static api.StoreService.*;

public class StoreController implements HttpHandler {
    private final StoreService service;
    private final ObjectMapper json = new ObjectMapper()
            .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

    StoreController(StoreService service) {
        this.service = service;
    }

    private record Response(int status, Object body) {}

    private <T> T read(HttpExchange request, Class<T> type) throws IOException {
        String content = request.getRequestHeaders().getFirst("Content-Type");
        if (content == null || !content.split(";", 2)[0].trim().equalsIgnoreCase("application/json"))
            throw new Problem(415, "Wymagany Content-Type: application/json.");
        byte[] bytes = request.getRequestBody().readNBytes(65537);
        if (bytes.length > 65536) throw new Problem(413, "Za duże żądanie.");
        T data = json.readValue(bytes, type);
        if (data == null) throw new Problem(400, "Brak danych.");
        return data;
    }

    private Response route(HttpExchange request) throws IOException {
        String path = request.getRequestURI().getPath();
        String method = request.getRequestMethod();
        String[] parts = path.split("/", -1);
        String route = path;
        Long id = null;
        if (parts.length >= 4 && parts[1].equals("api") &&
                (parts[2].equals("branch") || parts[2].equals("laptop")) && !path.equals("/api/branch/csv")) {
            id = Long.parseLong(parts[3]);
            if (id <= 0) throw new Problem(400, "ID musi być dodatnie.");
            parts[3] = "{id}";
            route = String.join("/", parts);
        }
        String allowed = switch (route) {
            case "/api/laptop", "/api/branch", "/api/rating" -> "POST";
            case "/api/laptop/{id}", "/api/branch/{id}" -> "GET, DELETE";
            case "/api/storemanager", "/api/branch/csv", "/api/branch/{id}/csv",
                 "/api/branch/{id}/fill", "/api/branch/{id}/laptop", "/api/branch/{id}/rating" -> "GET";
            default -> throw new Problem(404, "Nieznany adres API.");
        };
        if (!java.util.List.of(allowed.split(", ")).contains(method)) {
            request.getResponseHeaders().set("Allow", allowed);
            throw new Problem(405, "Dozwolone metody: " + allowed);
        }
        if (method.equals("DELETE")) {
            if (route.equals("/api/laptop/{id}")) service.deleteLaptop(id);
            else service.deleteBranch(id);
            return new Response(204, null);
        }
        return switch (route) {
            case "/api/laptop" -> new Response(201, service.addLaptop(read(request, NewLaptop.class)));
            case "/api/branch" -> new Response(201, service.addBranch(read(request, NewBranch.class)));
            case "/api/rating" -> new Response(201, service.addRating(read(request, NewRating.class)));
            case "/api/laptop/{id}" -> new Response(200, service.laptop(id));
            case "/api/branch/{id}" -> new Response(200, service.branch(id));
            case "/api/storemanager" -> new Response(200, service.branches());
            case "/api/branch/{id}/laptop" -> new Response(200, service.laptops(id));
            case "/api/branch/{id}/rating" -> new Response(200, service.ratings(id));
            case "/api/branch/{id}/fill" -> new Response(200, Map.of("fillPercent", service.fill(id)));
            case "/api/branch/csv", "/api/branch/{id}/csv" -> new Response(200, service.csv(id));
            default -> throw new Problem(404, "Nieznany adres API.");
        };
    }

    private Response dispatch(HttpExchange request) throws IOException {
        try {
            return route(request);
        } catch (Problem e) {
            return new Response(e.status, Map.of("error", e.getMessage()));
        } catch (NumberFormatException e) {
            return new Response(400, Map.of("error", "Niepoprawny identyfikator."));
        } catch (JsonProcessingException e) {
            return new Response(400, Map.of("error", "Niepoprawny JSON lub typ pola."));
        } catch (jakarta.persistence.PersistenceException e) {
            e.printStackTrace();
            return new Response(503, Map.of("error", "Nie udało się wykonać operacji w bazie."));
        } catch (RuntimeException e) {
            e.printStackTrace();
            return new Response(500, Map.of("error", "Nieoczekiwany błąd serwera."));
        }
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            Response response = dispatch(exchange);
            if (response.status == 204) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            Headers headers = exchange.getResponseHeaders();
            byte[] body;
            if (response.body instanceof String csv) {
                headers.set("Content-Type", "text/csv; charset=UTF-8");
                headers.set("Content-Disposition", "attachment; filename=cennik.csv");
                body = csv.getBytes(UTF_8);
            } else {
                headers.set("Content-Type", "application/json; charset=UTF-8");
                body = json.writeValueAsBytes(response.body);
            }
            exchange.sendResponseHeaders(response.status, body.length);
            exchange.getResponseBody().write(body);
        }
    }
}
