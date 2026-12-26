package model;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <20.12.2026> — <nothing changed after review>
/**
 * Login data, kept separate from Student / Instructor (stored in its own file, users.csv).
 * The password is stored as plain text on purpose: a deliberate simplification for this project.
 * userId equals the Student / Instructor id; ADMIN accounts have no matching model object.
 */
public class UserAccount {
    private final String userId;
    private String password;
    private final Role role;

    public UserAccount(String userId, String password, Role role) {
        if (userId == null || userId.isBlank() || password == null || role == null) {
            throw new IllegalArgumentException("userId, password and role cannot be null or blank");
        }
        this.userId = userId;
        this.password = password;
        this.role = role;
    }

    public boolean checkPassword(String attempt) {
        return password.equals(attempt);
    }

    public String getUserId() { return userId; }
    public Role getRole() { return role; }
    public String getPassword() { return password; }

    public void setPassword(String password) {
        if (password == null) {
            throw new IllegalArgumentException("password cannot be null");
        }
        this.password = password;
    }
}
