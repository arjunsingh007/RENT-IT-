package com.carrental.server;

import com.carrental.service.RentalService;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class VehicleHandler extends BaseHandler {
    private final RentalService rentalService;

    public VehicleHandler(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 200, Map.of());
            return;
        }

        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            String query = exchange.getRequestURI().getQuery();

            if ("GET".equalsIgnoreCase(method) && path.equals("/api/quote")) {
                int vehicleId = Integer.parseInt(getQueryParam(query, "vehicleId"));
                int days = Integer.parseInt(getQueryParam(query, "days"));
                sendJson(exchange, 200, rentalService.calculateQuote(vehicleId, days));
            } else if ("GET".equalsIgnoreCase(method)) {
                sendJson(exchange, 200, rentalService.getAllVehiclesWithRules());
            } else if ("POST".equalsIgnoreCase(method)) {
                JsonObject body = gson.fromJson(
                    new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8), JsonObject.class
                );
                String brand = body.get("brand").getAsString();
                String model = body.get("model").getAsString();
                String type = body.get("type").getAsString();
                String fuelType = body.get("fuelType").getAsString();
                int seats = body.get("seats").getAsInt();
                double baseRate = body.get("baseRate").getAsDouble();

                rentalService.addVehicle(brand, model, type, fuelType, seats, baseRate);
                sendJson(exchange, 201, Map.of("message", "Vehicle added to fleet."));
            } else {
                sendError(exchange, 405, "Method Not Allowed");
            }
        } catch (Exception e) {
            sendError(exchange, 400, e.getMessage());
        }
    }

    private String getQueryParam(String query, String key) {
        if (query == null) throw new IllegalArgumentException("Missing query string.");
        for (String pair : query.split("&")) {
            String[] kv = pair.split("=");
            if (kv.length == 2 && kv[0].equals(key)) return kv[1];
        }
        throw new IllegalArgumentException("Missing parameter: " + key);
    }
}
