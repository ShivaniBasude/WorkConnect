package com.workconnect.app.network;

import android.content.Context;

import androidx.annotation.NonNull;

import com.workconnect.app.data.SessionManager;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Attaches the JWT Bearer token from SessionManager to outgoing HTTP requests.
 * Ready to wire with Spring Boot JWT security filter.
 */
public class AuthInterceptor implements Interceptor {

    private final Context context;

    public AuthInterceptor(Context context) {
        this.context = context.getApplicationContext();
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request originalRequest = chain.request();
        Request.Builder builder = originalRequest.newBuilder();

        String token = SessionManager.getInstance(context).getToken();
        if (token != null && !token.isEmpty()) {
            builder.header("Authorization", "Bearer " + token);
        }

        builder.header("Content-Type", "application/json");
        builder.header("Accept", "application/json");

        return chain.proceed(builder.build());
    }
}
