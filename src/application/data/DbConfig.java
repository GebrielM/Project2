package application.data;

/**
 * Connection details for a MySQL database.
 */
public record DbConfig(String url, String user, String password) {

    /** Local development database: project2 @ localhost, MySQL account 'Dev'. */
    public static final DbConfig LOCALHOST = new DbConfig(
            "jdbc:mysql://localhost:3306/project2",
            "Dev",
            "1234");
}
