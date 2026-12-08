package com.cta.pdrc.sendero.data.repository

import com.cta.pdrc.sendero.data.model.CreateAccountRequest
import com.cta.pdrc.sendero.data.model.CreateAccountResponse
import com.cta.pdrc.sendero.data.model.ErrorResponse
import com.cta.pdrc.sendero.data.model.Feeling
import com.cta.pdrc.sendero.data.model.LoginRequest
import com.cta.pdrc.sendero.data.model.LoginResponse
import com.cta.pdrc.sendero.data.model.RegisterResponse
import com.cta.pdrc.sendero.data.remote.ApiService
import com.cta.pdrc.sendero.data.remote.RetrofitClient
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response
import java.io.File
import java.net.SocketTimeoutException
import java.net.UnknownHostException

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(
        val message: String,
        val fieldErrors: Map<String, String> = emptyMap()
    ) : ApiResult<Nothing>()
}

class SenderoRepository(
    private val api: ApiService = RetrofitClient.api
) {
    private val gson = Gson()

    suspend fun createProfile(
        name: String,
        email: String,
        password: String
    ): ApiResult<CreateAccountResponse> = safeApiCall {
        api.createProfile(CreateAccountRequest(name.trim(), email.trim(), password))
    }

    suspend fun login(
        email: String,
        password: String
    ): ApiResult<LoginResponse> = safeApiCall {
        api.login(LoginRequest(email.trim(), password))
    }

    suspend fun createRegister(
        userId: String,
        feeling: Feeling,
        audioFile: File,
        imageFile: File?
    ): ApiResult<RegisterResponse> = safeApiCall {
        val textType = "text/plain".toMediaType()
        val userIdBody = userId.toRequestBody(textType)
        val feelingBody = feeling.apiValue.toRequestBody(textType)

        val audioPart = MultipartBody.Part.createFormData(
            name = "audio",
            filename = audioFile.name,
            body = audioFile.asRequestBody("audio/mp4".toMediaType())
        )

        val imagePart = imageFile?.let { file ->
            MultipartBody.Part.createFormData(
                name = "image",
                filename = file.name,
                body = file.asRequestBody("image/jpeg".toMediaType())
            )
        }

        api.createRegister(
            userId = userIdBody,
            feeling = feelingBody,
            audio = audioPart,
            image = imagePart
        )
    }

    suspend fun getRegistersByUser(userId: String): ApiResult<List<RegisterResponse>> =
        safeApiCall { api.getRegistersByUser(userId) }

    suspend fun getRegisterById(registerId: Long): ApiResult<RegisterResponse> =
        safeApiCall { api.getRegisterById(registerId) }

    private suspend fun <T> safeApiCall(call: suspend () -> Response<T>): ApiResult<T> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    ApiResult.Success(body)
                } else {
                    ApiResult.Error("Respuesta vacía del servidor")
                }
            } else {
                parseError(response)
            }
        } catch (_: SocketTimeoutException) {
            ApiResult.Error("El servidor tardó demasiado en responder. Intenta nuevamente.")
        } catch (_: UnknownHostException) {
            ApiResult.Error("Sin conexión a internet. Verifica tu red.")
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Ocurrió un error inesperado")
        }
    }

    private fun <T> parseError(response: Response<T>): ApiResult.Error {
        val rawBody = response.errorBody()?.string()
        if (!rawBody.isNullOrBlank()) {
            try {
                val errorResponse = gson.fromJson(rawBody, ErrorResponse::class.java)
                if (errorResponse != null) {
                    val fields = errorResponse.errors.orEmpty()
                    val combinedMessage = if (fields.isNotEmpty()) {
                        fields.values.joinToString("\n")
                    } else {
                        errorResponse.message.ifBlank { defaultErrorMessage(response.code()) }
                    }
                    return ApiResult.Error(
                        message = combinedMessage,
                        fieldErrors = fields
                    )
                }
            } catch (_: Exception) {
                // Fallback to HTTP status message
            }
        }
        return ApiResult.Error(defaultErrorMessage(response.code()))
    }

    private fun defaultErrorMessage(code: Int): String = when (code) {
        400 -> "Datos inválidos. Verifica la información."
        401 -> "Correo o contraseña incorrectos."
        404 -> "Recurso no encontrado."
        409 -> "Este correo ya está registrado."
        413 -> "El archivo supera el tamaño máximo permitido."
        else -> "Error del servidor ($code)."
    }
}
