package carehome.dao;

import carehome.model.User;
import carehome.util.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data Access Object for Users table.
 * Manages user authentication, registration, and user data retrieval.
 */
public class UserDAO {

    // Inserts a new user with specified ID and credentials
    public static void insertUser(int id, String username, String password, String role, String firstName, String lastName, String gender) {
        String sql = "INSERT INTO Users (id, username, password, role, firstName, lastName, gender) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, username);
            ps.setString(3, password);
            ps.setString(4, role);
            ps.setString(5, firstName);
            ps.setString(6, lastName);
            ps.setString(7, gender);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error inserting user: " + e.getMessage());
        }
    }

    // Inserts or updates a user by username (used for seeding default users)
    public static void upsertUserByUsername(String username, String password, String role, String firstName, String lastName, String gender) {
        String sql = "INSERT INTO Users (username, password, role, firstName, lastName, gender) VALUES (?, ?, ?, ?, ?, ?)\n" +
                "ON CONFLICT(username) DO UPDATE SET password=excluded.password, role=excluded.role, firstName=excluded.firstName, lastName=excluded.lastName, gender=excluded.gender";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, role);
            ps.setString(4, firstName);
            ps.setString(5, lastName);
            ps.setString(6, gender);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error upserting user: " + e.getMessage());
        }
    }

    // Authenticates a user by username and password, returns User object if found
    public static User selectByCredentials(String username, String password) {
        String sql = "SELECT * FROM Users WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("id");
                    String role = rs.getString("role");
                    User.UserRole r = User.UserRole.valueOf(role.toUpperCase());
                    return new User(id, username, password, r);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error selecting user: " + e.getMessage());
        }
        return null;
    }

    // Retrieves users filtered by role, or all users if role is "ALL"
    public static java.util.List<User> listByRole(String roleOrAll) {
        java.util.List<User> users = new java.util.ArrayList<>();
        String sql = roleOrAll == null || roleOrAll.equals("ALL") ?
                "SELECT * FROM Users" : "SELECT * FROM Users WHERE role = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!(roleOrAll == null || roleOrAll.equals("ALL"))) ps.setString(1, roleOrAll);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            User.UserRole.valueOf(rs.getString("role").toUpperCase())
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error listing users: " + e.getMessage());
        }
        return users;
    }

    // Updates a user's password
    public static void updatePassword(int userId, String newPassword) {
        String sql = "UPDATE Users SET password = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error updating password: " + e.getMessage());
        }
    }

    // Retrieves a user by their ID
    public static User getById(int id) {
        String sql = "SELECT * FROM Users WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            User.UserRole.valueOf(rs.getString("role").toUpperCase())
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error getById user: " + e.getMessage());
        }
        return null;
    }

    // Gets a user's display name (first + last name, or username if name not set)
    public static String getDisplayNameById(int id) {
        String sql = "SELECT firstName, lastName, username FROM Users WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String fn = rs.getString("firstName");
                    String ln = rs.getString("lastName");
                    String un = rs.getString("username");
                    String name = ((fn == null ? "" : fn.trim()) + " " + (ln == null ? "" : ln.trim())).trim();
                    return name.isEmpty() ? un : name;
                }
            }
        } catch (SQLException e) {
            return String.valueOf(id);
        }
        return String.valueOf(id);
    }
}

