package com.waste.client.net;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.waste.client.model.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

public class ApiClient {
    private static final String BASE_URL = "http://localhost:8080/waste-server/api";
    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    // --- Container Sites ---
    public List<ContainerSite> getSites() throws Exception {
        String json = send("GET", "/sites", null);
        return mapper.readValue(json, new TypeReference<>() {});
    }

    public ContainerSite addSite(ContainerSite site) throws Exception {
        String json = send("POST", "/sites", mapper.writeValueAsString(site));
        return mapper.readValue(json, ContainerSite.class);
    }

    public void updateSite(ContainerSite site) throws Exception {
        send("PUT", "/sites/" + site.getId(), mapper.writeValueAsString(site));
    }

    public void deleteSite(long id) throws Exception {
        send("DELETE", "/sites/" + id, null);
    }

    // --- Vehicles ---
    public List<Vehicle> getVehicles() throws Exception {
        String json = send("GET", "/vehicles", null);
        return mapper.readValue(json, new TypeReference<>() {});
    }

    public Vehicle addVehicle(Vehicle v) throws Exception {
        String json = send("POST", "/vehicles", mapper.writeValueAsString(v));
        return mapper.readValue(json, Vehicle.class);
    }

    public void updateVehicle(Vehicle v) throws Exception {
        send("PUT", "/vehicles/" + v.getId(), mapper.writeValueAsString(v));
    }

    public void deleteVehicle(long id) throws Exception {
        send("DELETE", "/vehicles/" + id, null);
    }

    // --- Removal Requests ---
    public List<RemovalRequest> getRequests() throws Exception {
        String json = send("GET", "/requests", null);
        return mapper.readValue(json, new TypeReference<>() {});
    }

    public RemovalRequest addRequest(RemovalRequest r) throws Exception {
        String json = send("POST", "/requests", mapper.writeValueAsString(r));
        return mapper.readValue(json, RemovalRequest.class);
    }

    public void updateRequest(RemovalRequest r) throws Exception {
        send("PUT", "/requests/" + r.getId(), mapper.writeValueAsString(r));
    }

    public void changeRequestState(long id, RequestState targetState) throws Exception {
        String body = mapper.writeValueAsString(Map.of("state", targetState.name()));
        send("PUT", "/requests/" + id + "/state", body);
    }

    public void deleteRequest(long id) throws Exception {
        send("DELETE", "/requests/" + id, null);
    }

    // --- Trips ---
    public List<Trip> getTrips() throws Exception {
        String json = send("GET", "/trips", null);
        return mapper.readValue(json, new TypeReference<>() {});
    }

    public Trip addTrip(Trip t) throws Exception {
        String json = send("POST", "/trips", mapper.writeValueAsString(t));
        return mapper.readValue(json, Trip.class);
    }

    public void updateTrip(Trip t) throws Exception {
        send("PUT", "/trips/" + t.getId(), mapper.writeValueAsString(t));
    }

    public void deleteTrip(long id) throws Exception {
        send("DELETE", "/trips/" + id, null);
    }

    private String send(String method, String path, String jsonBody) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + path))
            .header("Content-Type", "application/json; charset=UTF-8");

        if ("GET".equals(method) || "DELETE".equals(method)) {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            builder.method(method, HttpRequest.BodyPublishers.ofString(
                jsonBody == null ? "" : jsonBody, StandardCharsets.UTF_8
            ));
        }

        HttpResponse<String> response = http.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() >= 400) {
            String errMsg = response.body();
            try {
                JsonNode node = mapper.readTree(errMsg);
                if (node.has("error")) {
                    errMsg = node.get("error").asText();
                }
            } catch (Exception ignored) {}
            throw new RuntimeException(errMsg);
        }
        return response.body();
    }
}