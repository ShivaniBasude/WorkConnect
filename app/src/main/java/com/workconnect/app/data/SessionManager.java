package com.workconnect.app.data;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "workconnect_session";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_TOKEN = "jwt_token";
    private static final String KEY_ROLE = "user_role"; // "WORKER" or "EMPLOYER"
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_PHONE = "user_phone";
    private static final String KEY_COMPANY_NAME = "company_name";
    private static final String KEY_OFFICE_ADDRESS = "office_address";

    private static SessionManager instance;
    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;

    private SessionManager(Context context) {
        pref = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public static synchronized SessionManager getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManager(context);
        }
        return instance;
    }

    public void createLoginSession(String token, String role, String userId, String name, String email) {
        createLoginSession(token, role, userId, name, email, "EMPLOYER".equalsIgnoreCase(role) ? "+91 98111 22334" : "+91 98765 43210");
    }

    public void createLoginSession(String token, String role, String userId, String name, String email, String phone) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_TOKEN, token);
        editor.putString(KEY_ROLE, role);
        editor.putString(KEY_USER_ID, userId);
        editor.putString(KEY_USER_NAME, name);
        editor.putString(KEY_USER_EMAIL, email);
        editor.putString(KEY_USER_PHONE, phone);
        if ("EMPLOYER".equalsIgnoreCase(role) && !pref.contains(KEY_COMPANY_NAME)) {
            editor.putString(KEY_COMPANY_NAME, "Green Glen Properties & Mgmt");
            editor.putString(KEY_OFFICE_ADDRESS, "Bellandur Outer Ring Road, Bengaluru");
        }
        editor.apply();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public String getToken() {
        return pref.getString(KEY_TOKEN, null);
    }

    public String getRole() {
        return pref.getString(KEY_ROLE, "WORKER");
    }

    public String getUserId() {
        return pref.getString(KEY_USER_ID, "usr_101");
    }

    public String getUserName() {
        return pref.getString(KEY_USER_NAME, "Ramesh Kumar");
    }

    public String getUserEmail() {
        return pref.getString(KEY_USER_EMAIL, "ramesh@example.com");
    }

    public String getUserPhone() {
        return pref.getString(KEY_USER_PHONE, "+91 98765 43210");
    }

    public String getCompanyName() {
        return pref.getString(KEY_COMPANY_NAME, "Green Glen Properties & Mgmt");
    }

    public String getOfficeAddress() {
        return pref.getString(KEY_OFFICE_ADDRESS, "Bellandur Outer Ring Road, Bengaluru");
    }

    public void updateEmployerProfile(String name, String phone, String company, String address) {
        editor.putString(KEY_USER_NAME, name);
        editor.putString(KEY_USER_PHONE, phone);
        editor.putString(KEY_COMPANY_NAME, company);
        editor.putString(KEY_OFFICE_ADDRESS, address);
        editor.apply();
    }

    public void updateWorkerProfile(String name, String phone) {
        editor.putString(KEY_USER_NAME, name);
        editor.putString(KEY_USER_PHONE, phone);
        editor.apply();
    }

    public void logout() {
        editor.clear();
        editor.apply();
    }
}
