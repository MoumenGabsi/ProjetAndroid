package com.example.projetandroid.model;

/** Modèle (M de MVC) : un utilisateur de l'application. */
public class User {
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_STUDENT = "STUDENT"; // passager : réserve des places
    public static final String ROLE_DRIVER = "DRIVER";   // conducteur : publie des trajets

    private long id;
    private String name;
    private String email;
    private String password;
    private String phone;
    private String role;
    private boolean blocked;

    public User() { }

    public User(String name, String email, String password, String phone, String role) {
        this.name = name; this.email = email; this.password = password;
        this.phone = phone; this.role = role;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public boolean isBlocked() { return blocked; }
    public void setBlocked(boolean blocked) { this.blocked = blocked; }
    public boolean isAdmin() { return ROLE_ADMIN.equals(role); }
    public boolean isDriver() { return ROLE_DRIVER.equals(role); }
    public boolean isStudent() { return ROLE_STUDENT.equals(role); }

    @Override public String toString() { return name + " (" + email + ")"; }
}
