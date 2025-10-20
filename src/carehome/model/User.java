package carehome.model;

/**
 * Represents a system user with authentication credentials and role-based access.
 * Supports three roles: MANAGER, DOCTOR, and NURSE with different permissions.
 */
public class User {
    private String username;
    private String password;
    private UserRole role;
    private int userId;

    // Enum defining the three types of users in the system
    public enum UserRole {
        MANAGER, DOCTOR, NURSE
    }

    // Constructs a User with specified credentials and role
    public User(int userId, String username, String password, UserRole role) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // Returns the username for this user
    public String getUsername() { return username; }
    
    // Returns the password for this user
    public String getPassword() { return password; }
    
    // Returns the role assigned to this user
    public UserRole getRole() { return role; }
    
    // Returns the unique identifier for this user
    public int getUserId() { return userId; }
}