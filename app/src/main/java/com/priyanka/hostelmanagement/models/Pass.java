package com.priyanka.hostelmanagement.models;

import com.google.firebase.Timestamp;

public class Pass {
    private String passId;
    private String userId;
    private String studentName;
    private String studentRoll;
    private String department;
    private String contactNumber;
    private String passType;
    private String outDate;
    private String outTime;
    private String returnDate;
    private String returnTime;
    private String destination;
    private String emergencyContact;
    private String status; // PENDING, APPROVED, REJECTED, USED, RETURNED
    private Timestamp createdAt;

    public Pass() {}

    public Pass(String passId, String userId, String studentName, String studentRoll, String department, 
                String contactNumber, String passType, String outDate, String outTime, 
                String returnDate, String returnTime, String destination, String emergencyContact, String status) {
        this.passId = passId;
        this.userId = userId;
        this.studentName = studentName;
        this.studentRoll = studentRoll;
        this.department = department;
        this.contactNumber = contactNumber;
        this.passType = passType;
        this.outDate = outDate;
        this.outTime = outTime;
        this.returnDate = returnDate;
        this.returnTime = returnTime;
        this.destination = destination;
        this.emergencyContact = emergencyContact;
        this.status = status;
        this.createdAt = Timestamp.now();
    }

    // Getters and Setters
    public String getPassId() { return passId; }
    public void setPassId(String passId) { this.passId = passId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getStudentRoll() { return studentRoll; }
    public void setStudentRoll(String studentRoll) { this.studentRoll = studentRoll; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public String getPassType() { return passType; }
    public void setPassType(String passType) { this.passType = passType; }

    public String getOutDate() { return outDate; }
    public void setOutDate(String outDate) { this.outDate = outDate; }

    public String getOutTime() { return outTime; }
    public void setOutTime(String outTime) { this.outTime = outTime; }

    public String getReturnDate() { return returnDate; }
    public void setReturnDate(String returnDate) { this.returnDate = returnDate; }

    public String getReturnTime() { return returnTime; }
    public void setReturnTime(String returnTime) { this.returnTime = returnTime; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
