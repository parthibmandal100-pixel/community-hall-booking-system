package com.parthib.chms.ui;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;

public class ApiClient {
    private static final String BASE_URL = System.getProperty("api.url", "http://localhost:8080/api");
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());

    public List<Map<String, Object>> getList(String path) throws Exception {
        String response = send("GET", path, null);
        return mapper.readValue(response, new TypeReference<>() {});
    }

    public Map<String, Object> post(String path, Object data) throws Exception {
        return mapper.readValue(send("POST", path, mapper.writeValueAsString(data)),
                new TypeReference<>() {});
    }

    public Map<String, Object> put(String path, Object data) throws Exception {
        return mapper.readValue(send("PUT", path, mapper.writeValueAsString(data)),
                new TypeReference<>() {});
    }

    public Map<String, Object> patch(String path) throws Exception {
        return mapper.readValue(send("PATCH", path, "{}"), new TypeReference<>() {});
    }

    public void delete(String path) throws Exception { send("DELETE", path, null); }

    private String send(String method, String path, String body) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json");
        HttpRequest request = switch (method) {
            case "POST" -> builder.POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8)).build();
            case "PUT" -> builder.PUT(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8)).build();
            case "PATCH" -> builder.method("PATCH", HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8)).build();
            case "DELETE" -> builder.DELETE().build();
            default -> builder.GET().build();
        };
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            try {
                Map<String, Object> error = mapper.readValue(response.body(), new TypeReference<>() {});
                throw new RuntimeException(String.valueOf(error.getOrDefault("message", response.body())));
            } catch (RuntimeException ex) { throw ex; }
            catch (Exception ignored) { throw new RuntimeException(response.body()); }
        }
        return response.body();
    }
}
