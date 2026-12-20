package com.example.myapplication.data.network;

import com.example.myapplication.data.model.AuthResponse;
import com.example.myapplication.data.model.CalculationRequest;
import com.example.myapplication.data.model.CalculationResponse;
import com.example.myapplication.data.model.EarlyRepaymentRequest;
import com.example.myapplication.data.model.EarlyRepaymentResponse;
import com.example.myapplication.data.model.FcmTokenRequest;
import com.example.myapplication.data.model.HistoryResponse;
import com.example.myapplication.data.model.LoginRequest;
import com.example.myapplication.data.model.RegisterRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface ApiService {

    @POST("/api/mini-app/calculations")
    Call<CalculationResponse> createCalculation(
            @Header("Authorization") String token,
            @Body CalculationRequest request
    );

    @POST("/api/mini-app/calculations/early-repayment")
    Call<EarlyRepaymentResponse> calculateEarlyRepayment(
            @Header("Authorization") String token,
            @Body EarlyRepaymentRequest request
    );

    @GET("/api/mini-app/history")
    Call<List<HistoryResponse>> loadHistory(
            @Header("Authorization") String token
    );

    @POST("/api/auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);

    @POST("/api/auth/register")
    Call<AuthResponse> register(@Body RegisterRequest request);
    @POST("/api/mini-app/user/fcm-token")
    Call<Void> saveFcmToken(
            @Header("Authorization") String token,
            @Body FcmTokenRequest request
    );
}