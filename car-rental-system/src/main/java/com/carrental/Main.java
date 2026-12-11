package com.carrental;

import com.carrental.server.BookingHandler;
import com.carrental.server.StaticFileHandler;
import com.carrental.server.VehicleHandler;
import com.carrental.service.RentalService;
import com.sun.net.httpserver.HttpServer;

import java.net.InetSocketAddress;

public class Main {
    public static void main(String[] args) throws Exception {
        RentalService rentalService = new RentalService();
        rentalService.initDatabase();

        String portEnv = System.getenv("PORT");
        int port = (portEnv != null && !portEnv.isBlank()) ? Integer.parseInt(portEnv) : 8080;

        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        server.createContext("/api/vehicles", new VehicleHandler(rentalService));
        server.createContext("/api/quote", new VehicleHandler(rentalService));
        server.createContext("/api/bookings", new BookingHandler(rentalService));
        server.createContext("/", new StaticFileHandler());

        server.setExecutor(null);
        server.start();
        System.out.println("DriveEase Car Rental Server started on http://0.0.0.0:" + port);
    }
}
