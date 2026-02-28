package com.priyanka.hostelmanagement.models;

import com.google.firebase.Timestamp;

public class MessMenu {
    private String date;
    private String breakfast;
    private String breakfastTime;
    private String lunch;
    private String lunchTime;
    private String snacks;
    private String snacksTime;
    private String dinner;
    private String dinnerTime;
    private Timestamp updatedAt;

    public MessMenu() {}

    public MessMenu(String date, String breakfast, String breakfastTime, String lunch, String lunchTime, 
                    String snacks, String snacksTime, String dinner, String dinnerTime) {
        this.date = date;
        this.breakfast = breakfast;
        this.breakfastTime = breakfastTime;
        this.lunch = lunch;
        this.lunchTime = lunchTime;
        this.snacks = snacks;
        this.snacksTime = snacksTime;
        this.dinner = dinner;
        this.dinnerTime = dinnerTime;
        this.updatedAt = Timestamp.now();
    }

    // Getters and Setters
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getBreakfast() { return breakfast; }
    public void setBreakfast(String breakfast) { this.breakfast = breakfast; }

    public String getBreakfastTime() { return breakfastTime; }
    public void setBreakfastTime(String breakfastTime) { this.breakfastTime = breakfastTime; }

    public String getLunch() { return lunch; }
    public void setLunch(String lunch) { this.lunch = lunch; }

    public String getLunchTime() { return lunchTime; }
    public void setLunchTime(String lunchTime) { this.lunchTime = lunchTime; }

    public String getSnacks() { return snacks; }
    public void setSnacks(String snacks) { this.snacks = snacks; }

    public String getSnacksTime() { return snacksTime; }
    public void setSnacksTime(String snacksTime) { this.snacksTime = snacksTime; }

    public String getDinner() { return dinner; }
    public void setDinner(String dinner) { this.dinner = dinner; }

    public String getDinnerTime() { return dinnerTime; }
    public void setDinnerTime(String dinnerTime) { this.dinnerTime = dinnerTime; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}
