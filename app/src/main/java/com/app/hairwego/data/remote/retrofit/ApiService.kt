package com.app.hairwego.data.remote.retrofit

import com.app.hairwego.data.model.AiRecommendRequest
import com.app.hairwego.data.model.AiRecommendResponse
import com.app.hairwego.data.model.DeleteHistoryResponse
import com.app.hairwego.data.model.HistoryResponse
import com.app.hairwego.data.model.LoginRequest
import com.app.hairwego.data.model.LoginResponse
import com.app.hairwego.data.model.PredictResponse
import com.app.hairwego.data.model.ProfileResponse
import com.app.hairwego.data.model.RegisterRequest
import com.app.hairwego.data.model.RegisterResponse
import com.app.hairwego.data.model.TryOnResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface ApiService {
    @POST("/auth/register")
    suspend fun registerUser(@Body request: RegisterRequest): Response<RegisterResponse>


    @POST("/auth/login")
    suspend fun login(@Body loginRequest: LoginRequest): LoginResponse

    @Multipart
    @POST("/api/predict")
    suspend fun predict(
        @Part file: MultipartBody.Part,
    ): PredictResponse

    @Multipart
    @POST("/api/try-on")
    suspend fun tryOn(
        @Part userImage: MultipartBody.Part,
        @Part("hairstyle_id") hairstyleId: RequestBody,
        @Part("scan_result_id") scanResultId: RequestBody
    ): Response<TryOnResponse>

    @POST("/auth/refresh-token")
    suspend fun refreshToken(
        @Header("Authorization") refreshToken: String
    ): Response<LoginResponse>

    @GET("/api/history")
    suspend fun getHistory() : HistoryResponse

    @GET("/api/profile")
    suspend fun getProfile(
    ): Response<ProfileResponse>

    @DELETE("/api/history/{id}")
    suspend fun deleteHistory(@Path("id") id: String): Response<DeleteHistoryResponse>

    @POST("/api/recommend-ai")
    suspend fun getAiRecommendation(
        @Body request: AiRecommendRequest
    ): Response<AiRecommendResponse>

}