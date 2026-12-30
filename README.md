# WorkConnect — Local Gig & Skill Matching Android App

**WorkConnect** (`com.workconnect.app`) is a location-aware Android application built in **Java** using **Material Design 3**, **MVVM architecture**, **real-time GPS location**, **Salted SHA-256 authentication**, and an embedded **SQLite database** (`workconnect.db`). It connects local gig workers (electricians, plumbers, carpenters, drivers, painters, AC technicians, appliance repairers) with nearby employers.

---

## 🌟 Overview & Key Technical Specs

- **Platform & SDK**: Android (`minSdk = 24`, `compileSdk = 37`, `targetSdk = 37`, Java 11 source/target compatibility)
- **Architecture**: Model–View–ViewModel (**MVVM**) with `ViewModel` + `LiveData`, plus Repository pattern (`MockData` + `AppDatabaseHelper`)
- **UI Framework**: Material Design 3 (`MaterialCardView`, `ChipGroup`, `BottomNavigationView`, `SwipeRefreshLayout`, `MaterialToolbar`, `MaterialAlertDialogBuilder`)
- **Local Persistence**: Embedded **SQLite Database** (`workconnect.db`) initialized at app startup by `WorkConnectApp`
- **Live Location**: Native Android `LocationManager` (`GPS_PROVIDER` + `NETWORK_PROVIDER`), background `Geocoder`, and Haversine distance calculation (`LocationHelper`)
- **Security**:
  - **Salted SHA-256 Password Hashing** (`PasswordHasher`: 16-byte `SecureRandom` salt + SHA-256 stored as `salt$hash`)
  - **Strict Role-Based Access**: Prevents workers from signing into the employer portal and vice versa
  - **Employer Job Isolation**: Employers only see and manage jobs they personally posted (`employerId` filtering)
  - **App-Private Storage**: Database stored privately inside `/data/data/com.workconnect.app/databases/workconnect.db`

---

## 🚀 Implemented Features (How Everything Works)

### 1. 🔐 Authentication, Security & Clean Login Flow (`ui.auth`, `util.PasswordHasher`, `data.SessionManager`)
- **`SplashActivity`**: Plays a 1.6-second animated splash screen and checks `SessionManager.isLoggedIn()` to auto-route returning users to `WorkerMainActivity` or `EmployerMainActivity` (or `LoginActivity` if logged out).
- **`LoginActivity`**:
  - Empty input fields with placeholder hints (no pre-filled values) and `android:fitsSystemWindows="true"` + top margin so the header stays clear of the system status bar.
  - Validates email/phone + password against SQLite-backed `users` via `MockData.authenticateUser(...)`.
  - Enforces **role matching** (`WORKER` vs `EMPLOYER`) and verifies salted password hashes using `PasswordHasher.verifyPassword(...)`.
- **`RegisterActivity`**:
  - Validates Name, Phone, Email, and Password (`>= 6` characters).
  - Hashes the password with a unique 16-byte salt (`PasswordHasher.hashPassword(password)`) before saving the `User` into SQLite.
- **`SessionManager`**: Uses private `SharedPreferences` (`workconnect_session`) to persist `is_logged_in`, `jwt_token`, `user_role`, `user_id`, `user_name`, `user_email`, `user_phone`, `company_name`, and `office_address`.

### 2. 📍 Real-Time GPS Location & Distance Calculation (`util.LocationHelper`)
- **Runtime Permissions**: Requests `ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION` via `ActivityResultContracts.RequestMultiplePermissions`.
- **Live Location Fetch (`LocationHelper.fetchCurrentLocation`)**:
  - Listens to both `LocationManager.GPS_PROVIDER` and `LocationManager.NETWORK_PROVIDER` for a fresh fix, with a 6-second timeout fallback to the newest `getLastKnownLocation`.
  - Reverse-geocodes `(latitude, longitude)` on a background `ExecutorService` using `Geocoder.getFromLocation(...)` into a readable neighborhood/city name (or falls back to formatted coordinates if offline).
- **Haversine Distance (`LocationHelper.calculateDistanceKm`)**:
  - Computes real distance (km) between worker and job coordinates (`Earth radius = 6371.0 km`).
  - **Worker Profile ("Use My Location")**: Updates worker GPS coordinates and recalculates distances and AI match scores for all jobs in SQLite.
  - **Employer Post Job ("Pick Location")**: Detects the employer's live GPS address/coordinates and attaches them to the new `Job`, computing real distance from the worker.

### 3. 🤖 AI Smart Matching Engine (`ai.SmartMatchingEngine`)
Ranks nearby `OPEN` jobs for workers and ranks job applicants for employers using a weighted score out of 100:

$$\text{Match Score} = \text{round}\Big(\big(0.40 \times \text{Skill}\big) + \big(0.30 \times \text{Proximity}\big) + \big(0.20 \times \text{Rating}\big) + \big(0.10 \times \text{Availability}\big) \times 100\Big)$$

- **Skill Affinity (`0.40`)**: `1.0` exact skill match, `0.75` partial match, `0.2` mismatch.
- **Proximity Decay (`0.30`)**: `max(0.1, 1.0 - (distanceKm / 12.0))`.
- **Rating (`0.20`)**: `min(1.0, rating / 5.0)`.
- **Availability (`0.10`)**: `1.0` if available, `0.4` if unavailable.

### 4. 🔒 End-to-End Job Lifecycle (`OPEN` → `ASSIGNED` → `IN_PROGRESS` → `COMPLETED`)
1. **Employer Posts a Job (`PostJobFragment`)**:
   - Form with title, skill dropdown, description, budget (`₹`), `DatePickerDialog`, `TimePickerDialog`, and live GPS **Pick Location**.
   - Saved to SQLite (`status = OPEN`) tagged with the logged-in employer's `employerId`.
2. **Worker Discovers & Applies (`NearbyJobsFragment`, `JobDetailActivity`)**:
   - Workers see **all `OPEN` jobs posted by all employers**, ranked by AI Match score, with skeleton shimmer loading, live text search, skill chips, and a **List / Radar Map toggle**.
   - Tapping **Apply for Job** creates an `Applicant` record in SQLite and marks `is_applied_by_me = 1`.
3. **Employer Reviews & Hires (`EmployerJobsFragment`, `ApplicantsActivity`)**:
   - **`EmployerJobsFragment` Isolation**: Filters by `SessionManager.getUserId()` in both `JobViewModel.loadEmployerJobs(employerId)` and `updateJobsUi()` so each employer **only sees their own posted jobs** (completed jobs are hidden from the active list).
   - Opening a job shows AI-ranked applicants. Tapping **Hire** marks the applicant hired, moves the job to `ASSIGNED`, generates a random 4-digit **Start Work OTP**, and reveals it to the employer (with a **Regenerate Start OTP** option).
4. **Worker Arrival & Start OTP (`JobDetailActivity`)**:
   - Worker opens the job from `MyJobsFragment` (**Assigned** tab), enters the employer's 4-digit **Start OTP**, and taps **Start Work** (`ASSIGNED` → `IN_PROGRESS`, triggering a milestone celebration card).
5. **Additional Parts / Material Cost Request (`JobDetailActivity`)**:
   - While `IN_PROGRESS`, the worker can enter any **Extra Parts / Material Cost (`₹`)** and tap **Submit Work & Request Payment**, saving the requested amount to SQLite.
   - *(Note: Earlier placeholder photo-toggle buttons were removed so only working, persisted flows remain in the UI.)*
6. **Employer Verification, Payment Release & Rating (`ApplicantsActivity`, `RatingActivity`)**:
   - On the employer side, any requested **Additional Material Cost** and updated **Total Payout** (`budget + materialCost`) are displayed inside `ApplicantsActivity`.
   - Employer inspects the completed work and taps **Verify Work & Release Payment** (`COMPLETED`), followed by optional 1–5 star feedback in `RatingActivity`.

### 5. 👤 View / Edit Mode Separation on Profiles (`WorkerProfileFragment`, `EmployerProfileFragment`)
- Both profiles open in clean read-only **View Mode**.
- Tapping **Edit** switches explicitly into **Edit Mode** (with a visible Edit Mode indicator banner on Worker Profile, Cancel/Save buttons, editable skills/rate/availability for Workers, and editable name/phone/company/address for Employers).

---

## 🗄️ SQLite Database Schema (`data.db.AppDatabaseHelper`)

Database file: `workconnect.db` (`DATABASE_VERSION = 1`), managed via `SQLiteOpenHelper` singleton and `CONFLICT_REPLACE` upserts.

1. **`users` Table**: `id` (`PRIMARY KEY`), `name`, `email`, `phone`, `role`, `token`, `password` (`salt$hash`)
2. **`jobs` Table**: `id` (`PRIMARY KEY`), `title`, `skill`, `description`, `budget`, `distance_km`, `scheduled_time`, `status`, `employer_id`, `employer_name`, `employer_rating`, `address`, `latitude`, `longitude`, `is_applied_by_me` (`0/1`), `ai_match_score`, `ai_match_reason`, `start_otp`, `is_before_photo`, `is_after_photo`, `material_cost`
3. **`applicants` Table**: `id` (`PRIMARY KEY`), `job_id`, `worker_id`, `worker_name`, `skills` (comma-separated), `rating`, `distance_km`, `hourly_rate`, `applied_time`, `is_hired` (`0/1`), `ai_match_score`, `ai_match_reason`

*(Note: `AppDatabaseHelper` maps Java booleans to SQLite `INTEGER` `0`/`1`. When `WorkConnectApp` launches, `MockData.init(this)` seeds initial records if `users` is empty, and loads persisted SQLite rows on subsequent launches.)*

---

## 🗂️ Project Package Structure

```text
com.workconnect.app
├── WorkConnectApp.java                 # Application class: initializes SQLite & loads persisted data
├── ai/
│   └── SmartMatchingEngine.java        # Weighted 4-factor AI match scoring & sorting
├── data/
│   ├── db/
│   │   └── AppDatabaseHelper.java      # SQLiteOpenHelper schema & CRUD (users, jobs, applicants)
│   ├── MockData.java                   # Repository bridge between SQLite, SmartMatching & LocationHelper
│   └── SessionManager.java             # SharedPreferences session & role storage
├── model/
│   ├── Applicant.java, Job.java, JobStatus.java, Notification.java, User.java, WorkerProfile.java
├── network/
│   └── ApiClient.java, ApiService.java, AuthInterceptor.java  # Retrofit/OkHttp REST skeleton (JWT-ready)
├── ui/
│   ├── auth/                           # SplashActivity, LoginActivity, RegisterActivity
│   ├── common/                         # NotificationsActivity, NotificationAdapter, RatingActivity
│   ├── employer/                       # EmployerMainActivity, EmployerJobsFragment, PostJobFragment,
│   │                                   # ApplicantsActivity, ApplicantAdapter, EmployerProfileFragment
│   └── worker/                         # WorkerMainActivity, NearbyJobsFragment, MyJobsFragment,
│                                       # JobDetailActivity, JobAdapter, WorkerProfileFragment
├── util/
│   ├── LocationHelper.java             # Live GPS/Network LocationManager, Geocoder & Haversine distance
│   └── PasswordHasher.java             # Salted SHA-256 hashing & verification
└── viewmodel/
    ├── JobViewModel.java               # LiveData for jobs, employer filter, OTP & payment completion
    └── ProfileViewModel.java           # LiveData for worker profile updates
```

---

## 👥 Team Role Distribution (For Viva Explanation)

| Team Role | Owned Modules | Key Points to Explain |
|---|---|---|
| **Member 1 — Worker UI & Lifecycle** | `NearbyJobsFragment`, `JobDetailActivity`, `MyJobsFragment`, `WorkerProfileFragment` | All-employer job feed, search/chips, Radar Map toggle, Start OTP entry, extra material cost submission, View/Edit profile separation |
| **Member 2 — Employer UI & Gig Management** | `EmployerJobsFragment`, `PostJobFragment`, `ApplicantsActivity`, `EmployerProfileFragment`, `RatingActivity` | Employer-scoped job isolation (`employerId`), job creation + live GPS picker, AI-ranked applicants, Hire + Start OTP reveal, verifying extra material cost & releasing payment |
| **Member 3 — Auth, Sessions & Security** | `SplashActivity`, `LoginActivity`, `RegisterActivity`, `SessionManager`, `PasswordHasher` | Salted SHA-256 (`SecureRandom` + `MessageDigest`, `salt$hash`), role mismatch prevention, clean placeholder login UX, SharedPreferences session lifecycle |
| **Member 4 — Database & Architecture** | `AppDatabaseHelper`, `WorkConnectApp`, `MockData`, `model/*`, `LocationHelper` | 3-table SQLite schema (`workconnect.db`), `WorkConnectApp` startup initialization, CRUD persistence across restarts, Haversine distance & `SmartMatchingEngine` |

---

## 🔑 Pre-Seeded Test Accounts

| Role | Email / Phone | Password | Notes |
|---|---|---|---|
| **Worker** | `ramesh@example.com` / `9876543210` | `pass1234` | Electrician & AC Technician (`usr_101`) |
| **Employer** | `ananya@example.com` / `9811122334` | `pass1234` | Posted `job_1` (`OPEN`) & `job_4` (`ASSIGNED`) (`emp_01`) |

*(You can also register brand-new accounts on `RegisterActivity`; all passwords are stored hashed with Salted SHA-256.)*

---

## 📱 Live Mobile Demo Sequence (Single Device)

To reset demo data before presenting: **Phone Settings → Apps → WorkConnect → Storage → Clear Data**.

1. **Splash & Auth**: Open app → show `SplashActivity` → demonstrate clean `LoginActivity` (optionally show wrong-password / wrong-role rejection) → sign in as **Worker** (`ramesh@example.com` / `pass1234`).
2. **Worker Flow**: Show all employers' jobs in `NearbyJobsFragment` (search, chips, Radar Map) → open **"Fix Ceiling Fan & Switchboard Wiring"** (`job_1`) → tap **Apply for Job** → inspect `WorkerProfileFragment` (View vs. Edit mode & live **Use My Location** GPS) → **Log Out**.
3. **Employer Flow**: Sign in as **Employer** (`ananya@example.com` / `pass1234`) → show that only Ananya's jobs appear → open `job_1` → see Ramesh Kumar → tap **Hire** → note the 4-digit **Start Work OTP** → **Log Out**.
4. **Start OTP & Material Cost**: Sign back in as **Worker** → **My Jobs → Assigned** → open `job_1` → enter the 4-digit **Start OTP** (`IN_PROGRESS`) → enter optional **Extra Parts / Material Cost** (e.g., `150`) → tap **Submit Work & Request Payment** → **Log Out**.
5. **Verify & Release Payment**: Sign back in as **Employer** → open `job_1` → see the requested additional material cost & total payout → tap **Verify Work & Release Payment** (`COMPLETED`) → show `RatingActivity`.

---

## 🛠️ Build & Setup Instructions

### Prerequisites
- **Android Studio** (Hedgehog / Jellyfish / Ladybug or newer)
- **Android SDK** (`compileSdk 37`, `minSdk 24`)

### Build Debug APK
```bash
./gradlew assembleDebug
```
Generated APK location:
- `app/build/intermediates/apk/debug/app-debug.apk` (or `app/build/outputs/apk/debug/app-debug.apk` via Android Studio **Build → Build APK(s)**)
