# WorkConnect - Local Gig & Skill Matching Android App

WorkConnect is an Android application built in **Java** and designed with **Material 3 Components**. It connects local blue-collar and gig workers (electricians, plumbers, carpenters, drivers, painters, AC technicians) with local employers and households.

---

## 🌟 Overview & Key Highlights

- **Platform**: Android (Min SDK 24, Target SDK 34)
- **Language**: Java 17
- **UI Framework**: Android Material 3 Design Components (Material Design Cards, Extended FABs, Bottom Navigation, Chips, Dialogs)
- **Local Persistence**: Embedded **SQLite Database** (`workconnect.db`) with full lifecycle persistence.
- **Security & Privacy**:
  - **Salted SHA-256 Password Hashing**: User credentials are protected using cryptographic salting and SHA-256 hashing.
  - **Role-based Authentication**: Strict credential and role validation preventing unauthorized access.
  - **Local App-Private Storage**: Database stored exclusively within the sandboxed application directory (`/data/data/com.workconnect.app/databases/`).

---

## 🚀 Key Features

### 1. 🤖 AI & Smart Matching Engine (`com.workconnect.app.ai`)
- **Weighted Multi-Factor Scoring Engine**:
  $$\text{Match Score} = (0.40 \times \text{SkillAffinity}) + (0.30 \times \text{ProximityDecay}) + (0.20 \times \text{Rating}) + (0.10 \times \text{Availability})$$
- **Explainable AI Badges**:
  - Highlights compatibility directly on job and candidate cards (e.g., `✦ 98% AI Match`).
  - Provides natural language matching rationale (e.g., *"Top Candidate: 1.2km away, 4.9★, Certified Electrician"*).
- **Intelligent Ranking**: Nearby jobs and applicants are ranked dynamically by match score.

### 2. 🔒 Job Lifecycle & Proof of Work
- **Start OTP Verification**:
  - A secure 4-digit OTP generated on the employer side upon hiring.
  - The worker enters this OTP upon arrival at the job location to officially transition the job from `ASSIGNED` to `IN_PROGRESS`.
- **Proof of Work Submission**:
  - Interactive toggles for Before-repair and After-repair photo proof attachments.
  - Material/parts cost reimbursement input added on top of the base budget.
  - Worker submits the completed work directly through the app.
- **Payment Release & Review**:
  - Employer inspects the submitted work and clicks **"Verify Work & Release Payment"** to conclude the job (`COMPLETED`).
  - Seamless redirection to the 5-star rating and review screen.

### 3. 👤 Role-Based Profiles with Edit Mode
- **Worker Profile**:
  - View mode displays rating, contact info, hourly rate, skills, and GPS coordinates.
  - Dedicated **Edit Mode** (with clear UI indicators) allowing workers to update hourly rates, add/remove skill chips, and toggle real-time availability.
- **Employer Profile**:
  - Displays verified employer badge, contact details, rating, and posting stats.
  - Clean separation between view and edit modes.

---

## 📱 Application Flow & Architecture

```
com.workconnect.app
├── ai
│   └── SmartMatchingEngine.java     # Multi-factor candidate/job matching algorithm
├── data
│   ├── db
│   │   └── AppDatabaseHelper.java   # SQLite Database helper (Users, Jobs, Applicants tables)
│   ├── MockData.java                # Central data repository connecting SQLite with in-memory caching
│   └── SessionManager.java          # SharedPreferences session store (JWT token, user role, profile)
├── model
│   ├── Applicant.java               # Candidate model with AI score and application time
│   ├── Job.java                     # Job model with status, Start OTP, proof photos, budget
│   ├── JobStatus.java               # Enum: OPEN, ASSIGNED, IN_PROGRESS, COMPLETED, CANCELLED
│   ├── Notification.java            # Notification model
│   ├── User.java                    # User model with salted password hash
│   └── WorkerProfile.java           # Worker skills, rate, rating, and location
├── network
│   ├── ApiClient.java               # Retrofit REST client setup
│   ├── ApiService.java              # API service interface definitions
│   └── AuthInterceptor.java         # Interceptor attaching Bearer tokens
├── ui
│   ├── auth
│   │   ├── LoginActivity.java       # Credential validation and role selection
│   │   ├── RegisterActivity.java    # Registration with salted password hashing
│   │   └── SplashActivity.java      # Branded animated splash & session router
│   ├── common
│   │   ├── NotificationAdapter.java
│   │   ├── NotificationsActivity.java
│   │   └── RatingActivity.java      # Star rating and feedback review dialog
│   ├── employer
│   │   ├── ApplicantAdapter.java    # Candidate cards with AI score badge & hire button
│   │   ├── ApplicantsActivity.java # View and hire applicants for posted jobs
│   │   ├── EmployerJobsFragment.java# Active, assigned, and completed employer jobs
│   │   ├── EmployerMainActivity.java# Employer bottom navigation controller
│   │   ├── EmployerProfileFragment.java # Profile with separate view/edit modes
│   │   └── PostJobFragment.java     # Post new job with validation & date/time pickers
│   └── worker
│       ├── JobAdapter.java          # Job feed item adapter
│       ├── JobDetailActivity.java   # Lifecycle management (Start OTP, proof photos, payment request)
│       ├── MyJobsFragment.java      # Filterable tabs: Applied, Assigned, Completed
│       ├── NearbyJobsFragment.java  # Nearby open jobs with search & category filters
│       ├── WorkerMainActivity.java  # Worker bottom navigation controller
│       └── WorkerProfileFragment.java # Worker profile with view/edit toggle
├── util
│   └── PasswordHasher.java          # Salted SHA-256 cryptographic password hashing
└── viewmodel
    ├── JobViewModel.java            # LiveData for jobs and lifecycle events
    └── ProfileViewModel.java        # LiveData for worker profile state
```

---

## 🔑 Default Test Accounts

You can register any new account on the registration page or use the pre-configured accounts below:

| Role | Email / Phone | Password | Notes |
|------|---------------|----------|-------|
| **Worker** | `ramesh@example.com` / `9876543210` | `pass1234` | Electrician & AC Technician profile with active assignments |
| **Employer** | `ananya@example.com` / `9811122334` | `pass1234` | Verified employer with open and completed jobs |

*(Note: Passwords are automatically hashed upon storage using unique salt values and verified with SHA-256.)*

---

## 🛠️ Build and Setup Instructions

### Prerequisites
- **Android Studio** Hedgehog (2023.1.1) or newer
- **JDK**: Java 17
- **Android SDK**: API 34 (UpsideDownCake)

### Running the App
1. Clone the repository:
   ```bash
   git clone <repository_url>
   cd WorkConnect
   ```
2. Open the project in Android Studio.
3. Allow Gradle to sync dependencies.
4. Run on an Android Emulator or physical device (API 24+):
   ```bash
   ./gradlew assembleDebug
   ```
   The APK will be generated at:
   `app/build/outputs/apk/debug/app-debug.apk`

---

## 🎓 Academic Project Summary

This project was developed as a comprehensive mobile computing application demonstrating:
1. **Model-View-ViewModel (MVVM) and Component Architecture**
2. **Local SQLite Persistence & Relational Schema Design**
3. **Applied Cryptography (Salted SHA-256 Password Hashing)**
4. **Custom Algorithmic Matching (Multi-Factor Weighted Proximity & Skill Scoring)**
5. **Modern Material Design 3 Guidelines & Android UI Best Practices**
