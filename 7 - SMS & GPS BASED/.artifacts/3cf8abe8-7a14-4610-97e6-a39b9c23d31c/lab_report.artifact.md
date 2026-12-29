# Exercise 4: Campus Shuttle Tracking and SMS Alert System

## 1. Aim
To design and develop an Android mobile application for a **Campus Shuttle Tracking and SMS Alert System** that integrates **GPS technologies** (Google Play Services Fused Location Provider) to track campus shuttle coordinates in real-time and sends automated **SMS alerts** to registered students upon shuttle arrival or status updates.

---

## 2. UI Components
The user interface (`activity_main.xml`) is built using Material 3 design principles and organized within a scrollable layout:
- **Header Card (`MaterialCardView`)**: Displays the application title ("Campus Shuttle Tracker & SMS Alerts") and exercise description.
- **GPS Shuttle Tracking Card**:
  - `TextView` (`tvGpsStatus`): Displays real-time GPS status, latitude, longitude, accuracy, and last update timestamp.
  - `Button` (`btnGetLocation`): Triggers location permission requests and starts real-time fused GPS tracking.
- **SMS Configuration Card**:
  - `TextInputLayout` & `TextInputEditText` (`etPhoneNumber`): Input field for entering student/recipient phone numbers.
  - `TextInputLayout` & `TextInputEditText` (`etMessage`): Editable text area for composing alert messages pre-populated with live GPS coordinates.
  - `Button` (`btnSendSms`): Dispatches real SMS alerts using `SmsManager`.
- **Alert Verification & Logs Card**:
  - `TextView` (`tvAlertLog`): Scrollable text container showing system logs, GPS fixes, and SMS delivery status (`SENT` / `DELIVERED`).
  - `Button` (`btnVerify`): Runs a comprehensive system verification check across GPS lock, permissions, and service readiness.

---

## 3. Algorithm
1. **Initialization Step**:
   - Initialize `FusedLocationProviderClient`, location request parameters (`Priority.PRIORITY_HIGH_ACCURACY`, 5-second interval), and SMS broadcast receivers (`SMS_SENT`, `SMS_DELIVERED`).
2. **Permission Check & Request**:
   - Check if `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`, and `SEND_SMS` permissions are granted.
   - If not granted, request permissions dynamically via `ActivityResultContracts.RequestMultiplePermissions`.
3. **GPS Tracking Algorithm**:
   - Fetch the last known location via `fusedLocationClient.getLastLocation()`.
   - Register a `LocationCallback` via `fusedLocationClient.requestLocationUpdates(...)` to receive continuous latitude and longitude updates.
   - Format the coordinates and dynamically update the UI text and SMS message body.
4. **SMS Configuration & Alert Dispatch Algorithm**:
   - Validate recipient phone number and message body.
   - Create `PendingIntent` objects for `SMS_SENT` and `SMS_DELIVERED` broadcasts.
   - Call `SmsManager.getDefault().sendTextMessage(...)` to dispatch the SMS alert over cellular networks.
   - Listen to broadcast intents to confirm carrier transmission and delivery.
5. **System Verification Algorithm**:
   - Inspect permission states, GPS lock status, and telephony readiness to generate a comprehensive verification report.

---

## 4. UI Design
- **Theme & Styling**: Uses Material 3 (`Theme.SMSGPSBASEDAPP`) with edge-to-edge window insets padding support, rounded card containers (`cardCornerRadius = 12dp`), and elevated shadows (`cardElevation`).
- **Color Palette**: Clean modern neutral background (`#F5F7FA`) with primary brand accent colors for headers and action buttons.
- **Responsiveness**: Wrapped in a vertical `ScrollView` with `fillViewport="true"` to support all screen sizes, foldables, and landscape orientations without clipping.

---

## 5. Result
The Campus Shuttle Tracking and SMS Alert System was successfully designed, developed, and compiled with **0 errors**.
- **GPS Integration**: Successfully acquires real-time high-accuracy coordinates (`CO1`).
- **SMS Configuration**: Successfully configures recipient numbers and dispatches SMS alerts with delivery tracking (`CO1`).
- **Alert Verification**: Successfully verifies system readiness and maintains a detailed operational log (`CO1`).
