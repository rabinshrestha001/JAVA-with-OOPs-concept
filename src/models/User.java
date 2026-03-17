package models;

/**
 * Abstract base class for all users in the Hall Booking System.
 * Demonstrates ABSTRACTION — cannot be instantiated directly.
 * Demonstrates ENCAPSULATION — all fields are private with getters/setters.
 */


public abstract class User {
    private String userId;
    private String password;
    private String name;
    private String role;

    public User(String userId, String name, String password, String role) {
        this.userId = userId;
        this.name = name;
        this.password = password;
        this.role = role;
    }

    // Abstract method — forces subclasses to implement login logic
    public abstract boolean login(String password);

    public void logout() {
        System.out.println(name + " has logged out.");
    }

    // Getters
    public String getUserId()   { return userId; }
    public String getName()     { return name; }
    public String getRole()     { return role; }
    public String getPassword() { return password; }

    // Setters
    public void setUserId(String userId)     { this.userId = userId; }
    public void setName(String name)         { this.name = name; }
    public void setRole(String role)         { this.role = role; }
    public void setPassword(String password) { this.password = password; }
}
