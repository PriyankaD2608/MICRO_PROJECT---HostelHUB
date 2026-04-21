# Hostel HUB - Hostel Management System

Hostel HUB is a comprehensive Android application designed to streamline hostel operations, providing a seamless interface for both **Admins** and **Students**. The app leverages **Firebase** for real-time data synchronization, ensuring that information like mess attendance, gate passes, and announcements are updated instantly across all devices.

## 🚀 Key Features

### **For Admins (Admin Portal)**
*   **Real-time Dashboard:** Monitor hostel statistics, including room occupancy and pending gate pass requests.
*   **Mess Attendance Tracking:** View live counts of students attending Breakfast, Lunch, and Dinner.
*   **Menu Management:** Update the daily mess menu. Saving updates triggers a real-time notification for all students.
*   **Gate Pass Approval:** Review and approve/reject student leave requests. Admins receive an instant red-badge notification for new requests.
*   **Broadcast Notices:** Post important announcements (e.g., event updates, maintenance notices) directly to the students' dashboard.
*   **Dual Notification System:** Separate toolbar icons for sent notices history and incoming student requests.

### **For Students (Student Dashboard)**
*   **Personalized Experience:** Dynamic greetings based on the time of day and display of specific room/block info.
*   **Real-time Mess Menu:** View today's menu and mark attendance ("I'll be there" or "I'll skip this").
*   **Attendance Locking:** Once a selection is made, the choice is locked to ensure data accuracy for the mess staff.
*   **Gate Pass Requests:** Apply for various types of leave (Home Visit, Emergency, etc.). Approved passes generate a unique **QR Code** for security verification.
*   **Notice Board:** Access the latest 5 broadcast notices on the dashboard and view full history via the notification icon.

---

## 🛠 Tech Stack

*   **Language:** Java (Android SDK)
*   **Backend:** Firebase
    *   **Firestore:** Real-time NoSQL Database.
    *   **Authentication:** Secure Email/Password based login.
    *   **Cloud Messaging (FCM):** For push notifications.
*   **UI/UX:** 
    *   **Material Design 3:** Modern, responsive component design.
    *   **ViewBinding:** Type-safe UI interaction.
*   **Libraries:**
    *   **ZXing:** For QR code generation and scanning.
    *   **Glide:** For efficient image loading and profile management.

---

## 📦 Installation & Setup

1.  **Clone the Repository:**
    ```bash
    git clone https://github.com/PriyankaD2608/MICRO_PROJECT---HostelHUB.git
    ```
2.  **Open in Android Studio:**
    Import the project and wait for Gradle sync to complete.
3.  **Firebase Configuration:**
    *   Create a new project in the [Firebase Console](https://console.firebase.google.com/).
    *   Add an Android app with the package name `com.priyanka.hostelmanagement`.
    *   Download the `google-services.json` and place it in the `app/` directory.
    *   Enable **Email/Password Auth** and **Firestore Database**.
4.  **Firestore Rules:**
    Deploy the following rules to your Firestore database for security:
    ```javascript
    rules_version = '2';
    service cloud.firestore {
      match /databases/{database}/documents {
        function isAdmin() {
          return request.auth != null && get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'admin';
        }
        match /users/{userId} {
          allow read: if request.auth != null;
          allow write: if request.auth != null && request.auth.uid == userId;
        }
        match /mess_menu/{date} {
          allow read: if request.auth != null;
          allow write: if isAdmin();
        }
        match /notices/{noticeId} {
          allow read: if request.auth != null;
          allow write: if isAdmin();
        }
        match /attendance/{attendanceId} {
          allow read, write: if request.auth != null;
        }
        match /updates/{updateId} {
          allow read, write: if request.auth != null;
        }
        match /passes/{passId} {
          allow read, write: if request.auth != null;
        }
      }
    }
    ```

---

## 📝 License

This project is part of a MICRO PROJECT series. All rights reserved.
