package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.data.model.AuthResponse;
import com.example.myapplication.data.model.FcmTokenRequest;
import com.example.myapplication.data.model.LoginRequest;
import com.example.myapplication.data.model.RegisterRequest;
import com.example.myapplication.data.network.ApiService;
import com.example.myapplication.data.network.RetrofitClient;
import com.google.firebase.messaging.FirebaseMessaging;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private TextView tvError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        tvError = findViewById(R.id.tvError);
        Button btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                tvError.setText("Заполните все поля");
                return;
            }

            ApiService api = RetrofitClient.getApiService();
            api.login(new LoginRequest(email, password)).enqueue(new Callback<AuthResponse>() {
                @Override
                public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        AuthResponse auth = response.body();

                        SharedPreferences prefs = getSharedPreferences("user", MODE_PRIVATE);
                        prefs.edit()
                                .putString("jwt_token", auth.getToken())
                                .putString("first_name", auth.getFirstName() != null ? auth.getFirstName() : "Пользователь")
                                .apply();
                        android.util.Log.d("JWT", "Токен: " + auth.getToken());

                        // Отправляем FCM-токен на сервер
                        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                String fcmToken = task.getResult();
                                getSharedPreferences("fcm", MODE_PRIVATE)
                                        .edit().putString("fcm_token", fcmToken).apply();

                                String jwt = getSharedPreferences("user", MODE_PRIVATE).getString("jwt_token", null);
                                if (jwt != null) {
                                    ApiService apiFcm = RetrofitClient.getApiService();
                                    apiFcm.saveFcmToken("Bearer " + jwt, new FcmTokenRequest(fcmToken)).enqueue(new Callback<Void>() {
                                        @Override
                                        public void onResponse(Call<Void> call, Response<Void> response) {
                                            android.util.Log.d("FCM", "Токен отправлен: " + response.code());
                                        }

                                        @Override
                                        public void onFailure(Call<Void> call, Throwable t) {
                                            android.util.Log.e("FCM", "Ошибка: " + t.getMessage());
                                        }
                                    });
                                }
                            }
                        });

                        Toast.makeText(LoginActivity.this, "Добро пожаловать!", Toast.LENGTH_SHORT).show();

                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    } else {
                        tvError.setText("Неверный email или пароль");
                    }
                }

                @Override
                public void onFailure(Call<AuthResponse> call, Throwable t) {
                    tvError.setText("Ошибка сети: " + t.getMessage());
                }
            });
        });

        Button btnRegister = findViewById(R.id.btnRegister);
        btnRegister.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                tvError.setText("Заполните email и пароль");
                return;
            }

            String firstName = email.split("@")[0];

            ApiService api = RetrofitClient.getApiService();
            api.register(new RegisterRequest(email, password, firstName, "")).enqueue(new Callback<AuthResponse>() {
                @Override
                public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        AuthResponse auth = response.body();

                        SharedPreferences prefs = getSharedPreferences("user", MODE_PRIVATE);
                        prefs.edit()
                                .putString("jwt_token", auth.getToken())
                                .putString("first_name", auth.getFirstName() != null ? auth.getFirstName() : firstName)
                                .apply();

                        // Отправляем FCM-токен на сервер
                        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                String fcmToken = task.getResult();
                                getSharedPreferences("fcm", MODE_PRIVATE)
                                        .edit().putString("fcm_token", fcmToken).apply();

                                String jwt = getSharedPreferences("user", MODE_PRIVATE).getString("jwt_token", null);
                                if (jwt != null) {
                                    ApiService apiFcm = RetrofitClient.getApiService();
                                    apiFcm.saveFcmToken("Bearer " + jwt, new FcmTokenRequest(fcmToken)).enqueue(new Callback<Void>() {
                                        @Override
                                        public void onResponse(Call<Void> call, Response<Void> response) {
                                            android.util.Log.d("FCM", "Токен отправлен: " + response.code());
                                        }

                                        @Override
                                        public void onFailure(Call<Void> call, Throwable t) {
                                            android.util.Log.e("FCM", "Ошибка: " + t.getMessage());
                                        }
                                    });
                                }
                            }
                        });

                        Toast.makeText(LoginActivity.this, "Регистрация успешна!", Toast.LENGTH_SHORT).show();

                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    } else {
                        tvError.setText("Ошибка регистрации: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<AuthResponse> call, Throwable t) {
                    tvError.setText("Ошибка сети: " + t.getMessage());
                }
            });
        });
    }
}