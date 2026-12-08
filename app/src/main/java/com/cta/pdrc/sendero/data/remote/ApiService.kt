package com.cta.pdrc.sendero.data.remote

import com.cta.pdrc.sendero.data.model.CreateAccountRequest
import com.cta.pdrc.sendero.data.model.CreateAccountResponse
import com.cta.pdrc.sendero.data.model.LoginRequest
import com.cta.pdrc.sendero.data.model.LoginResponse
import com.cta.pdrc.sendero.data.model.RegisterResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface ApiService {

    @POST("CreateProfile")
    suspend fun createProfile(
        @Body request: CreateAccountRequest
    ): Response<CreateAccountResponse>

    @POST("Login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @Multipart
    @POST("register")
    suspend fun createRegister(
        @Part("userId") userId: RequestBody,
        @Part("feeling") feeling: RequestBody,
        @Part audio: MultipartBody.Part,
        @Part image: MultipartBody.Part? = null
    ): Response<RegisterResponse>

    @GET("register/user/{userId}")
    suspend fun getRegistersByUser(
        @Path("userId") userId: String
    ): Response<List<RegisterResponse>>

    @GET("register/{registerId}")
    suspend fun getRegisterById(
        @Path("registerId") registerId: Long
    ): Response<RegisterResponse>
}
