package com.workconnect.app.data.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.workconnect.app.model.Applicant;
import com.workconnect.app.model.Job;
import com.workconnect.app.model.JobStatus;
import com.workconnect.app.model.User;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AppDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "workconnect.db";
    private static final int DATABASE_VERSION = 1;

    // USERS Table
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USER_NAME = "name";
    public static final String COL_USER_EMAIL = "email";
    public static final String COL_USER_PHONE = "phone";
    public static final String COL_USER_ROLE = "role";
    public static final String COL_USER_TOKEN = "token";
    public static final String COL_USER_PASSWORD = "password";

    // JOBS Table
    public static final String TABLE_JOBS = "jobs";
    public static final String COL_JOB_ID = "id";
    public static final String COL_JOB_TITLE = "title";
    public static final String COL_JOB_SKILL = "skill";
    public static final String COL_JOB_DESC = "description";
    public static final String COL_JOB_BUDGET = "budget";
    public static final String COL_JOB_DISTANCE = "distance_km";
    public static final String COL_JOB_SCHEDULE = "scheduled_time";
    public static final String COL_JOB_STATUS = "status";
    public static final String COL_JOB_EMP_ID = "employer_id";
    public static final String COL_JOB_EMP_NAME = "employer_name";
    public static final String COL_JOB_EMP_RATING = "employer_rating";
    public static final String COL_JOB_ADDRESS = "address";
    public static final String COL_JOB_LAT = "latitude";
    public static final String COL_JOB_LNG = "longitude";
    public static final String COL_JOB_APPLIED = "is_applied_by_me";
    public static final String COL_JOB_AI_SCORE = "ai_match_score";
    public static final String COL_JOB_AI_REASON = "ai_match_reason";
    public static final String COL_JOB_START_OTP = "start_otp";
    public static final String COL_JOB_BEFORE_PHOTO = "is_before_photo";
    public static final String COL_JOB_AFTER_PHOTO = "is_after_photo";
    public static final String COL_JOB_MATERIAL_COST = "material_cost";

    // APPLICANTS Table
    public static final String TABLE_APPLICANTS = "applicants";
    public static final String COL_APP_ID = "id";
    public static final String COL_APP_JOB_ID = "job_id";
    public static final String COL_APP_WORKER_ID = "worker_id";
    public static final String COL_APP_WORKER_NAME = "worker_name";
    public static final String COL_APP_SKILLS = "skills";
    public static final String COL_APP_RATING = "rating";
    public static final String COL_APP_DISTANCE = "distance_km";
    public static final String COL_APP_HOURLY_RATE = "hourly_rate";
    public static final String COL_APP_TIME = "applied_time";
    public static final String COL_APP_IS_HIRED = "is_hired";
    public static final String COL_APP_AI_SCORE = "ai_match_score";
    public static final String COL_APP_AI_REASON = "ai_match_reason";

    private static AppDatabaseHelper instance;

    public static synchronized AppDatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new AppDatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    public AppDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Users Table
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " TEXT PRIMARY KEY, " +
                COL_USER_NAME + " TEXT, " +
                COL_USER_EMAIL + " TEXT, " +
                COL_USER_PHONE + " TEXT, " +
                COL_USER_ROLE + " TEXT, " +
                COL_USER_TOKEN + " TEXT, " +
                COL_USER_PASSWORD + " TEXT)");

        // Create Jobs Table
        db.execSQL("CREATE TABLE " + TABLE_JOBS + " (" +
                COL_JOB_ID + " TEXT PRIMARY KEY, " +
                COL_JOB_TITLE + " TEXT, " +
                COL_JOB_SKILL + " TEXT, " +
                COL_JOB_DESC + " TEXT, " +
                COL_JOB_BUDGET + " REAL, " +
                COL_JOB_DISTANCE + " REAL, " +
                COL_JOB_SCHEDULE + " TEXT, " +
                COL_JOB_STATUS + " TEXT, " +
                COL_JOB_EMP_ID + " TEXT, " +
                COL_JOB_EMP_NAME + " TEXT, " +
                COL_JOB_EMP_RATING + " REAL, " +
                COL_JOB_ADDRESS + " TEXT, " +
                COL_JOB_LAT + " REAL, " +
                COL_JOB_LNG + " REAL, " +
                COL_JOB_APPLIED + " INTEGER, " +
                COL_JOB_AI_SCORE + " INTEGER, " +
                COL_JOB_AI_REASON + " TEXT, " +
                COL_JOB_START_OTP + " TEXT, " +
                COL_JOB_BEFORE_PHOTO + " INTEGER, " +
                COL_JOB_AFTER_PHOTO + " INTEGER, " +
                COL_JOB_MATERIAL_COST + " REAL)");

        // Create Applicants Table
        db.execSQL("CREATE TABLE " + TABLE_APPLICANTS + " (" +
                COL_APP_ID + " TEXT PRIMARY KEY, " +
                COL_APP_JOB_ID + " TEXT, " +
                COL_APP_WORKER_ID + " TEXT, " +
                COL_APP_WORKER_NAME + " TEXT, " +
                COL_APP_SKILLS + " TEXT, " +
                COL_APP_RATING + " REAL, " +
                COL_APP_DISTANCE + " REAL, " +
                COL_APP_HOURLY_RATE + " REAL, " +
                COL_APP_TIME + " TEXT, " +
                COL_APP_IS_HIRED + " INTEGER, " +
                COL_APP_AI_SCORE + " INTEGER, " +
                COL_APP_AI_REASON + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_JOBS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_APPLICANTS);
        onCreate(db);
    }

    // ==========================================
    // USER OPERATIONS
    // ==========================================
    public long insertUser(User user) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_ID, user.getId());
        cv.put(COL_USER_NAME, user.getName());
        cv.put(COL_USER_EMAIL, user.getEmail());
        cv.put(COL_USER_PHONE, user.getPhone());
        cv.put(COL_USER_ROLE, user.getRole());
        cv.put(COL_USER_TOKEN, user.getToken());
        cv.put(COL_USER_PASSWORD, user.getPassword());
        return db.insertWithOnConflict(TABLE_USERS, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null, null, null, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                list.add(new User(
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_EMAIL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PHONE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_ROLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_TOKEN)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PASSWORD))
                ));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    // ==========================================
    // JOB OPERATIONS
    // ==========================================
    public long insertJob(Job job) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_JOB_ID, job.getId());
        cv.put(COL_JOB_TITLE, job.getTitle());
        cv.put(COL_JOB_SKILL, job.getSkill());
        cv.put(COL_JOB_DESC, job.getDescription());
        cv.put(COL_JOB_BUDGET, job.getBudget());
        cv.put(COL_JOB_DISTANCE, job.getDistanceKm());
        cv.put(COL_JOB_SCHEDULE, job.getScheduledDateTime());
        cv.put(COL_JOB_STATUS, job.getStatus() != null ? job.getStatus().name() : "OPEN");
        cv.put(COL_JOB_EMP_ID, job.getEmployerId());
        cv.put(COL_JOB_EMP_NAME, job.getEmployerName());
        cv.put(COL_JOB_EMP_RATING, job.getEmployerRating());
        cv.put(COL_JOB_ADDRESS, job.getAddress());
        cv.put(COL_JOB_LAT, job.getLatitude());
        cv.put(COL_JOB_LNG, job.getLongitude());
        cv.put(COL_JOB_APPLIED, job.isAppliedByMe() ? 1 : 0);
        cv.put(COL_JOB_AI_SCORE, job.getAiMatchScore());
        cv.put(COL_JOB_AI_REASON, job.getAiMatchReason());
        cv.put(COL_JOB_START_OTP, job.getStartOtp());
        cv.put(COL_JOB_BEFORE_PHOTO, job.isBeforePhotoUploaded() ? 1 : 0);
        cv.put(COL_JOB_AFTER_PHOTO, job.isAfterPhotoUploaded() ? 1 : 0);
        cv.put(COL_JOB_MATERIAL_COST, job.getMaterialCost());
        return db.insertWithOnConflict(TABLE_JOBS, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public void updateJob(Job job) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_JOB_STATUS, job.getStatus() != null ? job.getStatus().name() : "OPEN");
        cv.put(COL_JOB_APPLIED, job.isAppliedByMe() ? 1 : 0);
        cv.put(COL_JOB_START_OTP, job.getStartOtp());
        cv.put(COL_JOB_BEFORE_PHOTO, job.isBeforePhotoUploaded() ? 1 : 0);
        cv.put(COL_JOB_AFTER_PHOTO, job.isAfterPhotoUploaded() ? 1 : 0);
        cv.put(COL_JOB_MATERIAL_COST, job.getMaterialCost());
        db.update(TABLE_JOBS, cv, COL_JOB_ID + " = ?", new String[]{job.getId()});
    }

    public List<Job> getAllJobs() {
        List<Job> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_JOBS, null, null, null, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String statusStr = cursor.getString(cursor.getColumnIndexOrThrow(COL_JOB_STATUS));
                JobStatus status = JobStatus.OPEN;
                try {
                    status = JobStatus.valueOf(statusStr);
                } catch (Exception ignored) {}

                Job job = new Job(
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_JOB_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_JOB_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_JOB_SKILL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_JOB_DESC)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_JOB_BUDGET)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_JOB_DISTANCE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_JOB_SCHEDULE)),
                        status,
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_JOB_EMP_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_JOB_EMP_NAME)),
                        cursor.getFloat(cursor.getColumnIndexOrThrow(COL_JOB_EMP_RATING)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_JOB_ADDRESS)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_JOB_LAT)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_JOB_LNG)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_JOB_APPLIED)) == 1
                );
                job.setAiMatchScore(cursor.getInt(cursor.getColumnIndexOrThrow(COL_JOB_AI_SCORE)));
                job.setAiMatchReason(cursor.getString(cursor.getColumnIndexOrThrow(COL_JOB_AI_REASON)));
                job.setStartOtp(cursor.getString(cursor.getColumnIndexOrThrow(COL_JOB_START_OTP)));
                job.setBeforePhotoUploaded(cursor.getInt(cursor.getColumnIndexOrThrow(COL_JOB_BEFORE_PHOTO)) == 1);
                job.setAfterPhotoUploaded(cursor.getInt(cursor.getColumnIndexOrThrow(COL_JOB_AFTER_PHOTO)) == 1);
                job.setMaterialCost(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_JOB_MATERIAL_COST)));
                list.add(job);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    // ==========================================
    // APPLICANT OPERATIONS
    // ==========================================
    public long insertApplicant(Applicant applicant) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_APP_ID, applicant.getId());
        cv.put(COL_APP_JOB_ID, applicant.getJobId());
        cv.put(COL_APP_WORKER_ID, applicant.getWorkerId());
        cv.put(COL_APP_WORKER_NAME, applicant.getWorkerName());
        cv.put(COL_APP_SKILLS, applicant.getSkills() != null ? String.join(",", applicant.getSkills()) : "");
        cv.put(COL_APP_RATING, applicant.getRating());
        cv.put(COL_APP_DISTANCE, applicant.getDistanceKm());
        cv.put(COL_APP_HOURLY_RATE, applicant.getHourlyRate());
        cv.put(COL_APP_TIME, applicant.getAppliedDate());
        cv.put(COL_APP_IS_HIRED, applicant.isHired() ? 1 : 0);
        cv.put(COL_APP_AI_SCORE, applicant.getAiMatchScore());
        cv.put(COL_APP_AI_REASON, applicant.getAiMatchReason());
        return db.insertWithOnConflict(TABLE_APPLICANTS, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public List<Applicant> getAllApplicants() {
        List<Applicant> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_APPLICANTS, null, null, null, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String skillsStr = cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_SKILLS));
                List<String> skills = (skillsStr != null && !skillsStr.isEmpty()) ?
                        Arrays.asList(skillsStr.split(",")) : new ArrayList<>();

                Applicant applicant = new Applicant(
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_JOB_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_WORKER_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_WORKER_NAME)),
                        skills,
                        cursor.getFloat(cursor.getColumnIndexOrThrow(COL_APP_RATING)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_APP_DISTANCE)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_APP_HOURLY_RATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_TIME)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_APP_IS_HIRED)) == 1,
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_APP_AI_SCORE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_APP_AI_REASON))
                );
                list.add(applicant);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }
}
