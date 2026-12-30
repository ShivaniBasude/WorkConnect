# WorkConnect — Project Presentation & Viva Defense Document

**Application Name**: WorkConnect — Local Gig & Skill Matching Android App  
**Platform**: Android (Java 17, Min SDK 24, Target SDK 34)  
**Architecture**: Model-View-ViewModel (MVVM) with Material Design 3 & Embedded SQLite Persistence  
**Date**: November 2026  

---

## 📋 Executive Project Summary

WorkConnect is a location-aware gig and skill-matching Android application designed to bridge blue-collar and household gig workers (electricians, plumbers, carpenters, drivers, AC technicians, painters) with local employers. 

The application implements:
1. **Explainable AI matching** based on weighted multi-factor scoring (skill affinity, proximity, ratings, and availability).
2. **Secure multi-stage job lifecycle tracking** using employer-generated **Start OTP verification**, photographic before/after proof of work, and employer payment release.
3. **Applied security** using cryptographic **Salted SHA-256 password hashing** and session authorization.
4. **Local ACID-compliant relational persistence** using an embedded **SQLite Database** (`workconnect.db`).

---

## 👥 Team Roles & Module Distribution

```
+-------------------------------------------------------------+
|                     Frontend Layer (Material 3)             |
|  - Member 1: Worker UI, Feed & Job Lifecycle                |
|  - Member 2: Employer UI, Gig Management & Hiring           |
+-------------------------------------------------------------+
                              |
                              v
+-------------------------------------------------------------+
|                     Business & Security Layer               |
|  - Member 3: Authentication, SessionManager & SHA-256 Auth  |
+-------------------------------------------------------------+
                              |
                              v
+-------------------------------------------------------------+
|                     Persistence & Storage Layer             |
|  - Member 4: Relational SQLite Schema & Database Engine     |
+-------------------------------------------------------------+
```

---

## 👤 Member 1: Worker UI & Job Lifecycle

### 📌 Core Modules & Responsibilities
- **`NearbyJobsFragment`**: Real-time gig feed with instant search filtering, category chips (`Electrician`, `Plumber`, `AC Technician`), and Explainable AI match badges (`✦ 98% AI Match`).
- **`JobDetailActivity`**: Full job specifications, employer rating, location display, and interactive lifecycle panel (Start OTP entry, Before/After photo toggles, material costs).
- **`MyJobsFragment`**: Filterable tabs for the worker (**Applied**, **Assigned**, **Completed**).
- **`WorkerProfileFragment`**: Clean separation between **View Mode** and **Edit Mode** for managing skills, hourly rates (₹), and availability status.

### 🔄 The Worker Flow Walkthrough
1. **Discover**: Worker browses open jobs nearby ranked by proximity and skill match.
2. **Apply**: Worker taps **"Apply Now"**, which creates an applicant record and marks `is_applied_by_me = 1`.
3. **Arrival & Start**: When hired, the worker arrives at the job site, asks the employer for the 4-digit **Start OTP**, and enters it in the app. Status changes from `ASSIGNED` → `IN_PROGRESS`.
4. **Submit Proof**: Worker toggles photo proof attachments and enters spare part/material costs.
5. **Payment Request**: Worker taps **"Submit Work & Request Payment"**, awaiting employer verification.

### ❓ Sample Viva Q&A
> **Q: How does the worker view jobs from all employers while keeping privacy intact?**  
> *A: `NearbyJobsFragment` requests open jobs via `jobViewModel.loadNearbyJobs()`. This queries the SQLite database for all entries with `status = 'OPEN'` without filtering by employer ID, allowing workers full marketplace discovery.*

> **Q: What prevents a worker from claiming they finished a job without starting?**  
> *A: A strict state machine transition is enforced. The job cannot transition to `IN_PROGRESS` without the employer's confidential Start OTP, and cannot be marked completed without proof-of-work submission and employer approval.*

---

## 👤 Member 2: Employer UI & Gig Management

### 📌 Core Modules & Responsibilities
- **`EmployerJobsFragment`**: Employer command center displaying active job statistics (`Active Count`, `Total Posted`) and managed listings.
- **`PostJobFragment`**: Multi-input gig creation form with validation, dropdown selection, `DatePickerDialog`, `TimePickerDialog`, and budget formatting.
- **`ApplicantsActivity`**: Candidate ranking screen displaying applicant ratings, distance, hourly charges, and AI match compatibility scores.
- **`EmployerProfileFragment`**: Employer company info, rating, and toggleable edit view.

### 🔄 The Employer Flow Walkthrough
1. **Post Gig**: Employer fills out the form. The system assigns a unique ID and attaches the logged-in employer's `userId`.
2. **Review Candidates**: The employer opens the job and inspects applicants sorted by AI match score.
3. **Hire Worker**: Tapping **"Hire"** triggers a confirmation dialog, assigns the job (`ASSIGNED`), and reveals the secret 4-digit **Start OTP**.
4. **Verify & Release**: When the worker submits work, the employer inspects the physical work and photo proof, then taps **"Verify Work & Release Payment"** (`COMPLETED`).
5. **Rating**: Direct transition to `RatingActivity` to leave a 1–5 star rating and feedback review.

### ❓ Sample Viva Q&A
> **Q: How do you ensure employers cannot see or hire for other employers' gigs?**  
> *A: In `EmployerJobsFragment`, `SessionManager.getInstance().getUserId()` retrieves the active employer's ID. In `JobViewModel.loadEmployerJobs(employerId)` and `updateJobsUi()`, an explicit filter checks `job.getEmployerId().equalsIgnoreCase(currentEmployerId)`. Only their own jobs are rendered.*

> **Q: How is the Start OTP generated and secured?**  
> *A: `Job.generateRandomOtp()` generates a random 4-digit numeric code upon hiring. It is stored securely in the database and shown only on the employer's device.*

---

## 👤 Member 3: Authentication & Security Architecture

### 📌 Core Modules & Responsibilities
- **`PasswordHasher.java`**: Security utility implementing cryptographic password hashing.
- **`LoginActivity.java`**: Clean credential input with placeholder hints, role selection, and validation.
- **`RegisterActivity.java`**: Dual-role onboarding (Worker vs. Employer) with salted password storage.
- **`SessionManager.java`**: SharedPreferences session wrapper holding JWT tokens, user metadata, and roles.
- **`SplashActivity.java`**: Session router auto-navigating logged-in users to their respective home dashboard.

### 🔐 Security Architecture Details
- **Algorithm**: **Salted SHA-256** using `java.security.MessageDigest` and `java.security.SecureRandom`.
- **Format**: Stored as `salt$hash` in hexadecimal representation.
- **Salting Mechanism**: Each user receives a unique 16-byte random cryptographic salt. This prevents identical passwords from producing identical hashes and completely mitigates **Rainbow Table Attacks**.
- **Role Isolation**: Cross-validates credentials against requested roles. If a user registered as a Worker tries to log in through the Employer tab, authentication is explicitly denied with a role-mismatch message.

### ❓ Sample Viva Q&A
> **Q: Why is plain SHA-256 not enough for password storage? Why add a salt?**  
> *A: Plain SHA-256 hashes are vulnerable to precomputed dictionary attacks (rainbow tables). By adding a unique 16-byte salt per user via `SecureRandom`, two users with the exact same password (`pass1234`) will have completely different stored hashes, defeating precomputed tables.*

> **Q: How does the login verify a password if the original password is never stored?**  
> *A: The system reads the stored `salt$hash` string from the database, splits it to get the salt, hashes the input password with that exact salt using `MessageDigest`, and checks if the newly generated hash matches the stored hash.*

---

## 👤 Member 4: Database Architecture & Persistence Layer

### 📌 Core Modules & Responsibilities
- **`AppDatabaseHelper.java`**: SQLite helper managing `onCreate`, schema definition, version management, and CRUD methods.
- **`workconnect.db`**: SQLite database residing in Android's private sandboxed data directory (`/data/data/com.workconnect.app/databases/`).
- **`MockData.java`**: Repository bridge coordinating SQLite persistence and memory caching.

### 🗄️ Database Schema Specification

#### 1. Table: `users`
| Column | Type | Constraints / Description |
|---|---|---|
| `id` | TEXT | PRIMARY KEY (e.g., `usr_101`, `emp_01`) |
| `name` | TEXT | Full user name |
| `email` | TEXT | Unique email address |
| `phone` | TEXT | Contact number |
| `role` | TEXT | Role: `'WORKER'` or `'EMPLOYER'` |
| `token` | TEXT | Authentication token |
| `password` | TEXT | Cryptographic salted hash (`salt$hash`) |

#### 2. Table: `jobs`
| Column | Type | Constraints / Description |
|---|---|---|
| `id` | TEXT | PRIMARY KEY (e.g., `job_1`) |
| `title` | TEXT | Job headline |
| `skill` | TEXT | Required category (Electrician, Plumber, etc.) |
| `description` | TEXT | Detailed job requirement |
| `budget` | REAL | Agreed compensation in ₹ |
| `distance_km` | REAL | Proximity distance |
| `scheduled_time`| TEXT | Date and time string |
| `status` | TEXT | `'OPEN'`, `'ASSIGNED'`, `'IN_PROGRESS'`, `'COMPLETED'` |
| `employer_id` | TEXT | Foreign reference to `users.id` |
| `employer_name`| TEXT | Name of employer |
| `start_otp` | TEXT | 4-digit verification code |
| `is_before_photo`| INTEGER | 0 (No) / 1 (Yes) |
| `is_after_photo` | INTEGER | 0 (No) / 1 (Yes) |
| `material_cost` | REAL | Spare parts & material reimbursement |

#### 3. Table: `applicants`
| Column | Type | Constraints / Description |
|---|---|---|
| `id` | TEXT | PRIMARY KEY |
| `job_id` | TEXT | Foreign reference to `jobs.id` |
| `worker_id` | TEXT | Foreign reference to `users.id` |
| `worker_name` | TEXT | Applicant name |
| `skills` | TEXT | Comma-separated worker skills |
| `rating` | REAL | Historical average rating |
| `hourly_rate` | REAL | Expected rate in ₹/hr |
| `is_hired` | INTEGER | 0 (Pending) / 1 (Hired) |
| `ai_match_score`| INTEGER | Computed compatibility percentage (0–100) |

### ❓ Sample Viva Q&A
> **Q: Why did you choose SQLite over SharedPreferences or Room?**  
> *A: SharedPreferences is only meant for simple key-value pairs (like user session tokens). SQLite is an embedded relational database that allows structured SQL queries, filtering, and foreign key relationships between users, jobs, and applicants. SQLite was chosen to demonstrate low-level database operations (`SQLiteOpenHelper`, `Cursor`, `ContentValues`) without heavy external abstraction.*

> **Q: How does SQLite handle boolean values in your schema?**  
> *A: SQLite does not have a native BOOLEAN data type. We represent booleans as `INTEGER` columns with values `0` (false) and `1` (true). When writing, we store `job.isBeforePhotoUploaded() ? 1 : 0`, and when reading from the `Cursor`, we evaluate `cursor.getInt(...) == 1`.*

---

## 🎯 60-Second Group Presentation Script

> *"Good morning/afternoon, teachers. Our project is **WorkConnect**, a local gig matching Android application built using Java and Material 3 design.*
> 
> *Our goal was to build a secure, verifiable marketplace for household services like electricians, plumbers, and carpenters.*
> 
> - ***Member 1** developed the **Worker interface**, focusing on gig discovery, search filtering, and the worker lifecycle—including entering the Start OTP and uploading before/after proof of work.*
> - ***Member 2** created the **Employer portal**, implementing gig posting with date/time pickers, candidate evaluation, Start OTP issuance, and payment release.*
> - ***Member 3** implemented the **Authentication and Security layer**, introducing session management and cryptographic Salted SHA-256 password hashing to prevent credential theft.*
> - ***Member 4** designed the **Database Architecture**, creating the relational SQLite schema (`workconnect.db`) that persists all users, jobs, and applicants across app restarts.*
> 
> *Everything runs smoothly in local persistent storage, providing an end-to-end verified workflow from job posting to payment release."*
