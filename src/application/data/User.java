package application.data;

/**
 * A row of the users table, minus the password.
 */
public record User(int id, String username, String email, UserType type) { }
