package application.data;

/**
 * Everything the UI needs from "the backend".
 *
 * The login and register screens only ever talk to this interface.
 * Right now it is implemented by JdbcAuthService (direct JDBC to localhost).
 * When the networking feature is built, write a second implementation
 * (e.g. RemoteAuthService that calls your server) and switch it in
 * AuthServiceProvider.get() -- no UI code has to change.
 */
public interface AuthService {

    /**
     * Checks a username/password pair.
     *
     * @return the logged-in user
     * @throws AuthException if the credentials are wrong or the backend can't be reached
     */
    User login(String username, String password) throws AuthException;

    /**
     * Creates a new account.
     *
     * @return the newly created user (with its generated id)
     * @throws AuthException if the username is taken or the backend can't be reached
     */
    User register(String username, String email, String password, UserType type) throws AuthException;
}
