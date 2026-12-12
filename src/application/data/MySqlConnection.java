package application.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Establishes connections with the campus database.
//
// This uses the same DbConfig as the login system, so the whole app talks to
// ONE database (project2). When the database moves to another computer there
// is a single place to change.
public class MySqlConnection {

    public static Connection openConnection() throws SQLException {

        DbConfig config = DbConfig.LOCALHOST;

        return DriverManager.getConnection(
                config.url(),
                config.user(),
                config.password()
        );
    }
}
