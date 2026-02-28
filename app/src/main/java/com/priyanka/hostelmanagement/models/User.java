package com.priyanka.hostelmanagement.models;

import com.google.firebase.firestore.PropertyName;

public class User {
    private String userId;
    private String name;
    private String email;
    private String rollNumber;
    private Object year; // Use Object to handle both String and Long from Firestore
    private String roomNumber;
    private String block;
    private String phoneNumber;
    private String department;
    private String role;
    private String fcmToken;

    public User() {}

    public User(String userId, String name, String email, String rollNumber,
                Object year, String roomNumber, String block, String phoneNumber, String department, String role) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.rollNumber = rollNumber;
        this.year = year;
        this.roomNumber = roomNumber;
        this.block = block;
        this.phoneNumber = phoneNumber;
        this.department = department;
        this.role = role;
    }

    // Getters and Setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }

    public String getYear() { 
        if (year == null) return "";
        return String.valueOf(year); 
    }
    public void setYear(Object year) { this.year = year; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public String getBlock() { return block; }
    public void setBlock(String block) { this.block = block; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getFcmToken() { return fcmToken; }
    public void setFcmToken(String fcmToken) { this.fcmToken = fcmToken; }
}
