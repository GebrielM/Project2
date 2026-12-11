package application.data;

/**
 * The ONE place that decides which AuthService the app uses.
 *
 * When the database moves to another computer / behind a server,
 * change the line inside get() and nothing else.
 */
public final class AuthServiceProvider {

    private static AuthService instance;

    private AuthServiceProvider() { }

    public static synchronized AuthService get() {
        if (instance == null) {
            // ---- swap this line when networking is ready ----
            instance = new JdbcAuthService(DbConfig.LOCALHOST);
            // e.g. instance = new RemoteAuthService("https://your-server/api");
        }
        return instance;
    }
}
