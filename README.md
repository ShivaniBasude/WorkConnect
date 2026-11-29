# WorkConnect - Local Gig & Skill Matching Android App

WorkConnect is a modern Android application built in **Java** and designed with **Material 3 Components** for local gig workers (electricians, plumbers, carpenters, drivers, AC technicians) and employers.

---

## 📱 Implemented Screens

### 1. Authentication Flow (`ui.auth`)
- **`SplashActivity`**: Full-screen brand splash screen. Checks `SessionManager` and auto-navigates either to the role home screen if a login session exists or to `LoginActivity`.
- **`LoginActivity`**: Sign-in with email/phone and password, role selector, quick "Demo Worker" and "Demo Employer" test login buttons, and link to register.
- **`RegisterActivity`**: Account registration (Name, Phone, Email, Password, Role selector for Worker or Employer).

### 2. Worker Flow (`ui.worker`)
- **`WorkerMainActivity`**: Hosts bottom navigation with 3 tabs:
  - **`NearbyJobsFragment`**: Real-time list of available nearby jobs with search bar, horizontal category filter chips (Electrician, Plumber, Driver, etc.), status badges, budget (₹), distance (km), and empty-state view.
  - **`JobDetailActivity`**: Full job info, employer name and rating, mock map area card, address, estimated payout, and an interactive "Apply" button that displays progress and updates state to "Applied".
  - **`MyJobsFragment`**: Filterable list (Applied, Assigned, Completed) of jobs assigned to or applied by the worker.
  - **`WorkerProfileFragment`**: Profile header with rating stars, multi-select skill chips, expected hourly rate (₹), availability toggle switch, "Use My Location" GPS button, and Save/Logout buttons.

### 3. Employer Flow (`ui.employer`)
- **`EmployerMainActivity`**: Hosts bottom navigation with 3 tabs:
  - **`EmployerJobsFragment`**: Summary metrics (active jobs, total posted) and a list of posted jobs with status badges (`OPEN`, `ASSIGNED`, `IN_PROGRESS`, `COMPLETED`).
  - **`PostJobFragment`**: Form to post a new job with title, skill dropdown, description, budget (₹), date picker dialog, time picker dialog, location picker, and form validation.
  - **`EmployerProfileFragment`**: Employer account details, verified badge, rating, and logout.

### 4. Shared Common Screens (`ui.common`)
- **`NotificationsActivity`**: List of notifications (job alerts, application status, payment confirmations) reachable via the bell icon on both Worker and Employer toolbars.

---

## 🗂️ Project Architecture & Structure

```
com.workconnect.app
├── data
│   ├── MockData.java            # Seeded mock data for jobs, applicants, profile, notifications
│   └── SessionManager.java      # SharedPreferences session store (fake JWT, role, user info)
├── model
│   ├── Applicant.java           # Job applicant data model
│   ├── Job.java                 # Job entity model
│   ├── JobStatus.java           # Status enum (OPEN, ASSIGNED, IN_PROGRESS, COMPLETED, CANCELLED)
│   ├── Notification.java        # Notification item model
│   ├── User.java                # User credentials & session model
│   └── WorkerProfile.java       # Worker skills, rate, rating, and GPS coordinates
├── network
│   ├── ApiClient.java           # Retrofit client with OkHttp and JWT AuthInterceptor
│   ├── ApiService.java          # REST API endpoints skeleton
│   └── AuthInterceptor.java     # Attaches JWT Bearer token from SessionManager
├── ui
│   ├── auth
│   │   ├── LoginActivity.java
│   │   ├── RegisterActivity.java
│   │   └── SplashActivity.java
│   ├── common
│   │   ├── NotificationAdapter.java
│   │   └── NotificationsActivity.java
│   ├── employer
│   │   ├── EmployerJobsFragment.java
│   │   ├── EmployerMainActivity.java
│   │   ├── EmployerProfileFragment.java
│   │   └── PostJobFragment.java
│   └── worker
│       ├── JobAdapter.java
│       ├── JobDetailActivity.java
│       ├── MyJobsFragment.java
│       ├── NearbyJobsFragment.java
│       ├── WorkerMainActivity.java
│       └── WorkerProfileFragment.java
└── viewmodel
    ├── JobViewModel.java        # LiveData for nearby jobs, my jobs, posting, applying
    └── ProfileViewModel.java    # LiveData for worker profile state & updates
```

---

## 🔌 Spring Boot Backend Integration Points (`TODO`)

The network skeleton is ready for wiring to a Spring Boot REST API. Locations marked with `TODO`:

1. **`ApiService.java`**:
   - `POST /api/auth/login` → Authenticates user and returns JWT token + user details.
   - `POST /api/auth/register` → Registers new worker or employer.
   - `GET /api/jobs/nearby` → Queries jobs filtered by latitude, longitude, radius, and skill.
   - `GET /api/jobs/my` → Retrieves authenticated user's jobs.
   - `GET /api/jobs/{id}` → Retrieves detailed job data.
   - `POST /api/jobs` → Creates a new job posting.
   - `POST /api/jobs/{id}/apply` → Submits a worker application for a job.
   - `GET /api/profiles/worker/{userId}` → Fetches worker profile details.
   - `PUT /api/profiles/worker/{userId}` → Updates worker profile (skills, hourly rate, availability).
   - `GET /api/notifications` → Fetches notifications for the authenticated user.

2. **`ApiClient.java`**:
   - Update `BASE_URL = "http://10.0.2.2:8080/"` to your production server URL or keep `10.0.2.2` for testing with a local Spring Boot server in the Android emulator.

3. **`JobViewModel.java` & `ProfileViewModel.java`**:
   - Replace the `MockData.*` fallback calls with asynchronous `ApiClient.getApiService(context).*` Retrofit calls.
