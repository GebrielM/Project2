package application.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;

/**
 * AuthService that talks straight to MySQL over JDBC.
 *
 * Table used (project2.users):
 *   id INT PK AUTO_INCREMENT, username VARCHAR(100) UNIQUE, email VARCHAR(100),
 *   user_type VARCHAR(10) NOT NULL CHECK IN ('Staff','Student'), PASSWORD VARCHAR(100)
 */
public class JdbcAuthService implements AuthService {

    private static final String SELECT_BY_USERNAME =
            "SELECT id, username, email, user_type, PASSWORD FROM users WHERE username = ?";

    private static final String INSERT_USER =
            "INSERT INTO users (username, email, user_type, PASSWORD) VALUES (?, ?, ?, ?)";

    private final DbConfig config;

    public JdbcAuthService(DbConfig config) {
        this.config = config;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(config.url(), config.user(), config.password());
    }

    // Shows the REAL reason (wrong password, unknown database, MySQL off, ...)
    // so it is obvious what to fix. Also prints the full error to the Eclipse console.
    private static AuthException databaseProblem(SQLException e) {
        e.printStackTrace();
        String reason = String.valueOf(e.getMessage()).split("\\R")[0];
        return new AuthException("Database error: " + reason, e);
    }

    @Override
    public User login(String username, String password) throws AuthException {
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_USERNAME)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                // Same message for "no such user" and "wrong password" on purpose,
                // so the screen doesn't reveal which usernames exist.
                if (!rs.next() || !password.equals(rs.getString("PASSWORD"))) {
                    throw new AuthException("Invalid username or password.");
                }
                return new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        UserType.fromDb(rs.getString("user_type")));
            }
        } catch (SQLException e) {
            throw databaseProblem(e);
        }
    }

    @Override
    public User register(String username, String email, String password, UserType type) throws AuthException {
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(INSERT_USER, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, username);
            ps.setString(2, email);
            ps.setString(3, type.dbValue());
            ps.setString(4, password);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                int id = keys.next() ? keys.getInt(1) : -1;
                return new User(id, username, email, type);
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            // Thrown for the UNIQUE username constraint (and the user_type CHECK)
            throw new AuthException("That username is already taken.", e);
        } catch (SQLException e) {
            throw databaseProblem(e);
        }
    }
}
