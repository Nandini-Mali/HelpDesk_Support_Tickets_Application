package com.nexora.helpdesk.desktop.api;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import com.nexora.helpdesk.desktop.model.Ticket;
import com.nexora.helpdesk.desktop.model.UserSession;
import com.nexora.helpdesk.desktop.util.SessionManager;

public class ApiClient {

    private static final String BASE_URL =
            "http://localhost:8080";

    private final HttpClient client =
            HttpClient.newHttpClient();

    private final ObjectMapper mapper =
            new ObjectMapper();

    // =========================================
    // AUTHENTICATED REQUEST
    // =========================================

    private HttpRequest.Builder request(String path) {

        HttpRequest.Builder builder =
                HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL + path))
                        .header("Content-Type", "application/json");

        if (SessionManager.getUser() != null) {

            String email = SessionManager.getEmail();

            char[] password = SessionManager.getPassword();

            if (email != null && password != null) {

                try {

                    String credentials =
                            email + ":" + new String(password);

                    String encoded = Base64.getEncoder()
                            .encodeToString(
                                    credentials.getBytes(
                                            StandardCharsets.UTF_8
                                    )
                            );

                    builder.header(
                            "Authorization",
                            "Basic " + encoded
                    );

                } finally {

                    Arrays.fill(password, '\0');
                }
            }
        }

        return builder;
    }

    // =========================================
    // SEND HTTP REQUEST
    // =========================================

    private JsonNode send(HttpRequest request)
            throws Exception {

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        int status = response.statusCode();

        String responseBody = response.body();

        if (status < 200 || status >= 300) {

            throw new RuntimeException(
                    getFriendlyErrorMessage(
                            status,
                            responseBody
                    )
            );
        }

        if (responseBody == null ||
                responseBody.isBlank()) {

            return mapper.createObjectNode();
        }

        return mapper.readTree(responseBody);
    }

    // =========================================
    // FRIENDLY ERROR HANDLING
    // =========================================

    private String getFriendlyErrorMessage(
            int status,
            String responseBody) {

        String serverMessage = "";

        try {

            JsonNode error = mapper.readTree(responseBody);

            serverMessage =
                    error.path("message").asText("");

        } catch (Exception ignored) {

            // Avoid displaying raw JSON responses.
        }

        switch (status) {

            case 400:
                return serverMessage.isBlank()
                        ? "Invalid input. Please check your details."
                        : serverMessage;

            case 401:
                return "Invalid email or password. Please try again.";

            case 403:
                return "Access denied. You do not have permission.";

            case 404:
                return "Requested information was not found.";

            case 409:
                return "Email already registered. Please use a different email address.";

            case 500:
                return "Server error. Please try again later.";

            default:
                return "Something went wrong. Please try again.";
        }
    }

    // =========================================
    // REGISTER USER
    // =========================================

    public void register(
            String name,
            String email,
            char[] password) throws Exception {

        ObjectNode body = mapper.createObjectNode();

        body.put("name", name);
        body.put("email", email);
        body.put("password", new String(password));

        HttpRequest httpRequest =
                HttpRequest.newBuilder()
                        .uri(URI.create(
                                BASE_URL + "/api/auth/register"
                        ))
                        .header(
                                "Content-Type",
                                "application/json"
                        )
                        .POST(
                                HttpRequest.BodyPublishers.ofString(
                                        mapper.writeValueAsString(body)
                                )
                        )
                        .build();

        send(httpRequest);
    }

    // =========================================
    // LOGIN USER
    // =========================================

    public UserSession login(
            String email,
            char[] password) throws Exception {

        ObjectNode body = mapper.createObjectNode();

        body.put("email", email);
        body.put("password", new String(password));

        HttpRequest httpRequest =
                HttpRequest.newBuilder()
                        .uri(URI.create(
                                BASE_URL + "/api/auth/login"
                        ))
                        .header(
                                "Content-Type",
                                "application/json"
                        )
                        .POST(
                                HttpRequest.BodyPublishers.ofString(
                                        mapper.writeValueAsString(body)
                                )
                        )
                        .build();

        JsonNode response = send(httpRequest);

        return new UserSession(
                response.path("id").asLong(),
                response.path("name").asText(),
                response.path("email").asText(),
                response.path("role").asText()
        );
    }

    // =========================================
    // GET ALL TICKETS
    // =========================================

    public List<Ticket> getTickets() throws Exception {

        JsonNode response = send(
                request("/api/tickets")
                        .GET()
                        .build()
        );

        JsonNode rows = response.isArray()
                ? response
                : response.path("content");

        List<Ticket> tickets = new ArrayList<>();

        if (rows.isArray()) {

            for (JsonNode node : rows) {

                tickets.add(
                        mapper.treeToValue(
                                node,
                                Ticket.class
                        )
                );
            }
        }

        return tickets;
    }

    // =========================================
    // GET TICKET DETAILS
    // =========================================

    public Ticket getTicket(long ticketId)
            throws Exception {

        JsonNode response = send(
                request("/api/tickets/" + ticketId)
                        .GET()
                        .build()
        );

        return mapper.treeToValue(
                response,
                Ticket.class
        );
    }

    // =========================================
    // CREATE TICKET
    // =========================================

    public Ticket createTicket(
            String title,
            String description,
            String category,
            String priority) throws Exception {

        ObjectNode body = mapper.createObjectNode();

        body.put("title", title);
        body.put("description", description);
        body.put("category", category);
        body.put("priority", priority);

        HttpRequest httpRequest =
                request("/api/tickets")
                        .POST(
                                HttpRequest.BodyPublishers.ofString(
                                        mapper.writeValueAsString(body)
                                )
                        )
                        .build();

        JsonNode response = send(httpRequest);

        return mapper.treeToValue(
                response,
                Ticket.class
        );
    }

    // =========================================
    // UPDATE TICKET STATUS - AGENT
    // =========================================

    public Ticket updateStatus(
            long ticketId,
            String status) throws Exception {

        String encodedStatus = URLEncoder.encode(
                status,
                StandardCharsets.UTF_8
        );

        HttpRequest httpRequest =
                request(
                        "/api/tickets/" + ticketId
                        + "/status?status=" + encodedStatus
                )
                .PUT(HttpRequest.BodyPublishers.noBody())
                .build();

        return mapper.treeToValue(
                send(httpRequest),
                Ticket.class
        );
    }

    // =========================================
    // UPDATE TICKET PRIORITY - AGENT
    // =========================================

    public Ticket updatePriority(
            long ticketId,
            String priority) throws Exception {

        String encodedPriority = URLEncoder.encode(
                priority,
                StandardCharsets.UTF_8
        );

        HttpRequest httpRequest =
                request(
                        "/api/tickets/" + ticketId
                        + "/priority?priority=" + encodedPriority
                )
                .PUT(HttpRequest.BodyPublishers.noBody())
                .build();

        return mapper.treeToValue(
                send(httpRequest),
                Ticket.class
        );
    }

    // =========================================
    // GET COMMENTS
    // =========================================

    public String getComments(long ticketId)
            throws Exception {

        return send(
                request(
                        "/api/comments/ticket/" + ticketId
                )
                .GET()
                .build()
        ).toPrettyString();
    }

    // =========================================
    // ADD COMMENT
    // =========================================

    public String addComment(
            long ticketId,
            String message) throws Exception {

        ObjectNode body = mapper.createObjectNode();

        body.put("message", message);

        HttpRequest httpRequest =
                request(
                        "/api/comments/ticket/" + ticketId
                )
                .POST(
                        HttpRequest.BodyPublishers.ofString(
                                mapper.writeValueAsString(body)
                        )
                )
                .build();

        return send(httpRequest).toPrettyString();
    }

    // =========================================
    // GET TICKET HISTORY
    // =========================================

    public String getHistory(long ticketId)
            throws Exception {

        return send(
                request(
                        "/api/ticket-history/ticket/" + ticketId
                )
                .GET()
                .build()
        ).toPrettyString();
    }
}