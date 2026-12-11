package com.carrental.server;

import com.carrental.service.RentalService;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class BookingHandler extends BaseHandler {
    private final RentalService rentalService;

    public BookingHandler(RentalService rentalService) {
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

            if ("GET".equalsIgnoreCase(method)) {
                sendJson(exchange, 200, rentalService.getAllBookings());
            } else if ("POST".equalsIgnoreCase(method) && path.equals("/api/bookings/return")) {
                JsonObject body = gson.fromJson(
                    new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8), JsonObject.class
                );
                int bookingId = body.get("bookingId").getAsInt();
                rentalService.returnVehicle(bookingId);
                sendJson(exchange, 200, Map.of("message", "Vehicle returned and marked available."));
            } else if ("POST".equalsIgnoreCase(method)) {
                JsonObject body = gson.fromJson(
                    new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8), JsonObject.class
                );
                int vehicleId = body.get("vehicleId").getAsInt();
                String name = body.get("customerName").getAsString();
                String email = body.get("customerEmail").getAsString();
                String phone = body.get("customerPhone").getAsString();
                int days = body.get("days").getAsInt();

                double totalCost = rentalService.bookVehicle(vehicleId, name, email, phone, days);
                sendJson(exchange, 201, Map.of(
                    "message", "Booking confirmed!",
                    "totalCost", totalCost
                ));
            } else {
                sendError(exchange, 405, "Method Not Allowed");
            }
        } catch (Exception e) {
            sendError(exchange, 400, e.getMessage());
        }
    }
}
