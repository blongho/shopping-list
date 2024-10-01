package com.blongho.shoppinglist.database;

import android.os.AsyncTask;
import android.util.Log;

import com.blongho.shoppinglist.model.User;
import com.google.gson.Gson;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class RegisterUserTask extends AsyncTask<User, Void, String> {
    private static final String TAG = "RegisterUserTask";
    private static final String REGISTER_URL = "https://shoppinglist.blongho.com/api/register";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private OkHttpClient client;

    public RegisterUserTask() {
        // Create OkHttpClient with timeout settings
        client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    @Override
    protected String doInBackground(User... users) {
        User user = users[0];
        Gson gson = new Gson();
        String jsonBody = gson.toJson(user);

        RequestBody body = RequestBody.create(jsonBody, JSON);
        Request request = new Request.Builder()
                .url(REGISTER_URL)
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }
            return response.body().string();
        } catch (IOException e) {
            Log.e(TAG, "Error during user registration", e);
            return null;
        }
    }

    @Override
    protected void onPostExecute(String result) {
        super.onPostExecute(result);
        if (result != null) {
            Log.d(TAG, "Registration successful, received token: " + result);
            // You can now save the token securely
        } else {
            Log.d(TAG, "Registration failed");
        }
    }
}
