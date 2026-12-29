package com.formhouse.model;

public class User {
    private final int id;
    private final String username;
    private final String role;
    private final Integer teacherId;

    public User(int id, String username, String role, Integer teacherId) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.teacherId = teacherId;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public Integer getTeacherId() { return teacherId; }
    public boolean isAdmin() { return "ADMIN".equals(role); }
}
