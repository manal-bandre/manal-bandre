# CareLink - Android Healthcare App

CareLink is a Kotlin Android Studio project with Firebase backend integration for patients, doctors, guardians, and admins.

## Implemented modules
- **Patient module**: registration/login, dashboard, QR generation, report upload, prescription history, medicine reminder + mark as taken.
- **Doctor module**: registration/login, QR scan, add prescription, upload diagnosis report.
- **Guardian module**: link patient, receive/save FCM token, monitor adherence.
- **Admin panel**: role-based admin login, verify doctors, monitor users/reports.
- **Medicine reminder system**: AlarmManager local notifications and taken-status update; 15-min guardian escalation path documented for FCM/Cloud Function.

## Firebase services used
- Firebase Authentication (Email/Password)
- Cloud Firestore
- Firebase Storage
- Firebase Cloud Messaging

## Firestore structure
- `users/{uid}` -> role mapping (`PATIENT`, `DOCTOR`, `GUARDIAN`, `ADMIN`)
- `patients/{patientID}` -> name, age, guardianID, medicalHistory
- `doctors/{doctorID}` -> name, specialization, verified
- `medications/{medicationID}` -> patientID, medicineName, dosage, scheduleTime, takenStatus
- `guardians/{guardianID}` -> name, phone, notificationToken

## Setup
1. Open project in Android Studio (Giraffe+).
2. Add your Firebase `google-services.json` into `app/`.
3. Enable Email/Password auth in Firebase Authentication.
4. Create Firestore + Storage rules.
5. Optional: Configure Cloud Functions/FCM server workflow to send guardian alerts 15 minutes after missed confirmations.

## Admin configuration
Admin access is controlled from Firestore role mapping:
- Set `users/{uid}.role = "ADMIN"` for any account to grant admin panel access.

## Screen map
1. Splash
2. Login
3. Registration
4. Patient Dashboard
5. Doctor Dashboard
6. QR Generator
7. QR Scanner
8. Upload Report
9. Prescription History
10. Medicine Reminder
11. Guardian Monitoring
12. Admin Panel
