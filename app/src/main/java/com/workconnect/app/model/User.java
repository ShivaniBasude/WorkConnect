package com.workconnect.app.model;

import java.io.Serializable;

public class User implements Serializable {
    private String id;
    private String name;
    private String email;
    private String phone;
    private String role; // "WORKER" or "EMPLOYER"
    private String token;
    private String password;

    public User() {}

    public User(String id, String name, String email, String phone, String role, String token) {
        this(id, name, email, phone, role, token, "pass1234");
    }

    public User(String id, String name, String email, String phone, String role, String token, String password) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.token = token;
        this.password = password;
    }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public boolean isWorker() {
        return "WORKER".equalsIgnoreCase(role);
    }

    public boolean isEmployer() {
        return "EMPLOYER".equalsIgnoreCase(role);
    }
}
