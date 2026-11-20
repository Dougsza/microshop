package com.doug.microshop.gateway;

import org.junit.jupiter.api.Assertions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;

import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UserGatewayIntegrationTest {
    private static final String BASE_URL =
            System.getenv().getOrDefault(
                    "GATEWAY_BASE_URL",
                    "http://127.0.0.1:8082");

    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Test
    void rejectsRequestsWithoutBasicAuthentication() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/users"))
                .GET()
                .build();

        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(401, response.statusCode());
    }

    @Test
    void rejectsWriteWithoutCsrfToken() throws Exception {
        HttpClient client = sessionClient();

        HttpResponse<String> csrfResponse = client.send(
                HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL + "/api/csrf"))
                        .header("Authorization", basicAuthorization())
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString());

        assertEquals(200, csrfResponse.statusCode());

        String body = JSON.writeValueAsString(Map.of(
                "name", "Teste sem CSRF",
                "email", uniqueEmail()));

        HttpResponse<String> response = client.send(
                HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL + "/api/users"))
                        .header("Authorization", basicAuthorization())
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(
                                body, StandardCharsets.UTF_8))
                        .build(),
                HttpResponse.BodyHandlers.ofString());

        Assertions.assertTrue(
                response.statusCode() == 401 || response.statusCode() == 403,
                "POST sem token CSRF deve ser recusado; status recebido: "
                        + response.statusCode());
    }

    @Test
    void createsReadsAndDeletesUserThroughGateway() throws Exception {
        HttpClient client = sessionClient();

        HttpResponse<String> csrfResponse = client.send(
                HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL + "/api/csrf"))
                        .header("Authorization", basicAuthorization())
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString());

        assertEquals(200, csrfResponse.statusCode());

        JsonNode csrf = JSON.readTree(csrfResponse.body());
        String token = csrf.path("token").stringValue();
        String headerName = csrf.path("headerName").stringValue();

        Assertions.assertFalse(token.isBlank(), "A resposta precisa incluir o token CSRF.");
        assertEquals("X-CSRF-TOKEN", headerName);

        String email = uniqueEmail();
        String body = JSON.writeValueAsString(Map.of(
                "name", "Usuario de integracao",
                "email", email));

        HttpResponse<String> createResponse = client.send(
                HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL + "/api/users"))
                        .header("Authorization", basicAuthorization())
                        .header("Content-Type", "application/json")
                        .header(headerName, token)
                        .POST(HttpRequest.BodyPublishers.ofString(
                                body, StandardCharsets.UTF_8))
                        .build(),
                HttpResponse.BodyHandlers.ofString());

        assertEquals(201, createResponse.statusCode());

        JsonNode created = JSON.readTree(createResponse.body());
        long id = created.path("id").asLong(-1);
        assertTrue(id > 0, "A resposta precisa incluir o ID criado.");

        try {
            HttpResponse<String> getResponse = client.send(
                    HttpRequest.newBuilder()
                            .uri(URI.create(BASE_URL + "/api/users/" + id))
                            .header("Authorization", basicAuthorization())
                            .GET()
                            .build(),
                    HttpResponse.BodyHandlers.ofString());

            assertEquals(200, getResponse.statusCode());
            assertEquals(email, JSON.readTree(getResponse.body())
                    .path("email").stringValue());
        } finally {
            HttpResponse<String> deleteResponse = client.send(
                    HttpRequest.newBuilder()
                            .uri(URI.create(BASE_URL + "/api/users/" + id))
                            .header("Authorization", basicAuthorization())
                            .header(headerName, token)
                            .DELETE()
                            .build(),
                    HttpResponse.BodyHandlers.ofString());

            assertEquals(204, deleteResponse.statusCode());
        }
    }

    @Test
    void updatesUserThroughGateway() throws Exception {
        HttpClient client = sessionClient();

        HttpResponse<String> csrfResponse = client.send(
                HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL + "/api/csrf"))
                        .header("Authorization", basicAuthorization())
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString());

        assertEquals(200, csrfResponse.statusCode());

        JsonNode csrf = JSON.readTree(csrfResponse.body());
        String token = csrf.path("token").stringValue();
        String headerName = csrf.path("headerName").stringValue();

        Assertions.assertFalse(token.isBlank(),
                "A resposta precisa incluir o token CSRF.");
        assertEquals("X-CSRF-TOKEN", headerName);

        String email = uniqueEmail();
        String createBody = JSON.writeValueAsString(Map.of(
                "name", "Usuario de integracao",
                "email", email));

        HttpResponse<String> createResponse = client.send(
                HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL + "/api/users"))
                        .header("Authorization", basicAuthorization())
                        .header("Content-Type", "application/json")
                        .header(headerName, token)
                        .POST(HttpRequest.BodyPublishers.ofString(
                                createBody, StandardCharsets.UTF_8))
                        .build(),
                HttpResponse.BodyHandlers.ofString());

        assertEquals(201, createResponse.statusCode());

        JsonNode created = JSON.readTree(createResponse.body());
        long id = created.path("id").asLong(-1);
        assertTrue(id > 0, "A resposta precisa incluir o ID criado.");

        try {
            String updatedName = "Usuario de integracao atualizado";
            String updatedEmail = "updated-" + UUID.randomUUID()
                    + "@example.test";
            String updateBody = JSON.writeValueAsString(Map.of(
                    "name", updatedName,
                    "email", updatedEmail));

            HttpResponse<String> updateResponse = client.send(
                    HttpRequest.newBuilder()
                            .uri(URI.create(BASE_URL + "/api/users/" + id))
                            .header("Authorization", basicAuthorization())
                            .header("Content-Type", "application/json")
                            .header(headerName, token)
                            .PUT(HttpRequest.BodyPublishers.ofString(
                                    updateBody, StandardCharsets.UTF_8))
                            .build(),
                    HttpResponse.BodyHandlers.ofString());

            assertEquals(200, updateResponse.statusCode());
            JsonNode updated = JSON.readTree(updateResponse.body());
            assertEquals(updatedName, updated.path("name").stringValue());
            assertEquals(updatedEmail, updated.path("email").stringValue());

            HttpResponse<String> updatedGetResponse = client.send(
                    HttpRequest.newBuilder()
                            .uri(URI.create(BASE_URL + "/api/users/" + id))
                            .header("Authorization", basicAuthorization())
                            .GET()
                            .build(),
                    HttpResponse.BodyHandlers.ofString());

            assertEquals(200, updatedGetResponse.statusCode());
            JsonNode persisted = JSON.readTree(updatedGetResponse.body());
            assertEquals(updatedName, persisted.path("name").stringValue());
            assertEquals(updatedEmail, persisted.path("email").stringValue());
        } finally {
            HttpResponse<String> deleteResponse = client.send(
                    HttpRequest.newBuilder()
                            .uri(URI.create(BASE_URL + "/api/users/" + id))
                            .header("Authorization", basicAuthorization())
                            .header(headerName, token)
                            .DELETE()
                            .build(),
                    HttpResponse.BodyHandlers.ofString());

            assertEquals(204, deleteResponse.statusCode());
        }
    }

    @Test
    void rejectsRequestsWithInvalidBasicAuthentication() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/users"))
                .header("Authorization",
                        basicAuthorization("invalid-user", "invalid-password"))
                .GET()
                .build();

        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(401, response.statusCode());
    }

    @Test
    void rejectsPutWithoutCsrfToken() throws Exception {
        HttpClient client = sessionClient();

        HttpResponse<String> csrfResponse = client.send(
                HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL + "/api/csrf"))
                        .header("Authorization", basicAuthorization())
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString());

        assertEquals(200, csrfResponse.statusCode());

        JsonNode csrf = JSON.readTree(csrfResponse.body());
        String token = csrf.path("token").stringValue();
        String headerName = csrf.path("headerName").stringValue();
        Assertions.assertFalse(token.isBlank(),
                "A resposta precisa incluir o token CSRF.");

        String email = uniqueEmail();
        String createBody = JSON.writeValueAsString(Map.of(
                "name", "Usuario para teste de CSRF",
                "email", email));

        HttpResponse<String> createResponse = client.send(
                HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL + "/api/users"))
                        .header("Authorization", basicAuthorization())
                        .header("Content-Type", "application/json")
                        .header(headerName, token)
                        .POST(HttpRequest.BodyPublishers.ofString(
                                createBody, StandardCharsets.UTF_8))
                        .build(),
                HttpResponse.BodyHandlers.ofString());

        assertEquals(201, createResponse.statusCode());

        JsonNode created = JSON.readTree(createResponse.body());
        long id = created.path("id").asLong(-1);
        assertTrue(id > 0, "A resposta precisa incluir o ID criado.");

        try {
            String updateBody = JSON.writeValueAsString(Map.of(
                    "name", "Atualizacao sem CSRF",
                    "email", uniqueEmail()));

            HttpResponse<String> response = client.send(
                    HttpRequest.newBuilder()
                            .uri(URI.create(BASE_URL + "/api/users/" + id))
                            .header("Authorization", basicAuthorization())
                            .header("Content-Type", "application/json")
                            .PUT(HttpRequest.BodyPublishers.ofString(
                                    updateBody, StandardCharsets.UTF_8))
                            .build(),
                    HttpResponse.BodyHandlers.ofString());

            Assertions.assertTrue(
                    response.statusCode() == 401 || response.statusCode() == 403,
                    "PUT sem token CSRF deve ser recusado; status recebido: "
                            + response.statusCode());

            HttpResponse<String> getResponse = client.send(
                    HttpRequest.newBuilder()
                            .uri(URI.create(BASE_URL + "/api/users/" + id))
                            .header("Authorization", basicAuthorization())
                            .GET()
                            .build(),
                    HttpResponse.BodyHandlers.ofString());

            assertEquals(200, getResponse.statusCode());
            JsonNode unchanged = JSON.readTree(getResponse.body());
            assertEquals("Usuario para teste de CSRF",
                    unchanged.path("name").stringValue());
            assertEquals(email, unchanged.path("email").stringValue());
        } finally {
            HttpResponse<String> deleteResponse = client.send(
                    HttpRequest.newBuilder()
                            .uri(URI.create(BASE_URL + "/api/users/" + id))
                            .header("Authorization", basicAuthorization())
                            .header(headerName, token)
                            .DELETE()
                            .build(),
                    HttpResponse.BodyHandlers.ofString());

            assertEquals(204, deleteResponse.statusCode());
        }
    }

    private static HttpClient sessionClient() {
        CookieManager cookies = new CookieManager();
        cookies.setCookiePolicy(CookiePolicy.ACCEPT_ALL);

        return HttpClient.newBuilder()
                .cookieHandler(cookies)
                .build();
    }

    private static String basicAuthorization() {
        String username = System.getenv("USER_SERVICE_USERNAME");
        String password = System.getenv("USER_SERVICE_PASSWORD");

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "Defina USER_SERVICE_USERNAME e USER_SERVICE_PASSWORD "
                            + "no ambiente antes de executar os testes.");
        }

        return basicAuthorization(username, password);
    }

    private static String basicAuthorization(String username, String password) {
        String credentials = username + ":" + password;
        String encoded = Base64.getEncoder().encodeToString(
                credentials.getBytes(StandardCharsets.UTF_8));

        return "Basic " + encoded;
    }

    private static String uniqueEmail() {
        return "gateway-test-" + UUID.randomUUID() + "@example.test";
    }

}
