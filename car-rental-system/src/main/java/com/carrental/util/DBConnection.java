package com.carrental.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    public static Connection getConnection() throws SQLException {
        // Supports Railway MySQL variables automatically with local defaults
        String host = System.getenv().getOrDefault("MYSQLHOST", "localhost");
        String port = System.getenv().getOrDefault("MYSQLPORT", "3306");
        String db   = System.getenv().getOrDefault("MYSQLDATABASE", "car_rental");
        String user = System.getenv().getOrDefault("MYSQLUSER", "root");
        String pass = System.getenv().getOrDefault("MYSQLPASSWORD", "root");

        String url = String.format(
            "jdbc:mysql://%s:%s/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
            host, port, db
        );
        return DriverManager.getConnection(url, user, pass);
    }
}
