package com.smartcampus;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Establishes connections with the campus database.
public class MySqlConnection {

    private static final String DATABASE_URL =
            System.getenv().getOrDefault(
                    "SMART_CAMPUS_DB_URL",
                    "jdbc:mysql://localhost:3306/smart_campus"
            );

    private static final String DATABASE_USER =
            System.getenv().getOrDefault(
                    "SMART_CAMPUS_DB_USER", "root"
            );

    public static Connection openConnection() throws SQLException {

        String databasePassword =
                System.getenv("SMART_CAMPUS_DB_PASSWORD");

      

        return DriverManager.getConnection(
                DATABASE_URL,
                DATABASE_USER,
                databasePassword
        );
    }
}
