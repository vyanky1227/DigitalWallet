package com.wallet;

/**
 * Represents a User in the digital wallet system.
 */
public class User {
    private String userId;
    private String name;
    private String email;
    private String passwordHash;

    /**
     * Constructs a new User.
     *
     * @param userId       the unique identifier of the user
     * @param name         the name of the user
     * @param email        the email of the user
     * @param passwordHash the hashed password (or plain text) for authentication
     */
    public User(String userId, String name, String email, String passwordHash) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
}
