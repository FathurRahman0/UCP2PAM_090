package com.example.ternakku.data.repository

import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.RegisterResponse
import com.example.ternakku.data.preferences.TokenManager
import com.example.ternakku.data.remote.ApiClient
import com.example.ternakku.data.remote.ApiErrorParser
import kotlinx.coroutines.CancellationException

class AuthRepository(
    private val tokenManager: TokenManager
) {

    private val apiService = ApiClient.apiService

    suspend fun register(
        username: String,
        email: String,
        password: String
    ): Result<RegisterResponse> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    username = username,
                    email = email,
                    password = password
                )
            )

            if (response.isSuccessful) {
                val body = response.body()
                    ?: return Result.failure(Exception("Respons registrasi kosong"))
                Result.success(body)
            } else {
                Result.failure(
                    Exception(
                        ApiErrorParser.fromResponse(
                            errorBody = response.errorBody()?.string(),
                            httpCode = response.code(),
                            defaultMessage = "Registrasi gagal"
                        )
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.fromException(e)))
        }
    }

    suspend fun login(
        email: String,
        password: String
    ): Result<LoginResponse> {
        return try {
            val response = apiService.login(
                LoginRequest(
                    email = email,
                    password = password
                )
            )

            if (response.isSuccessful) {
                val body = response.body()
                    ?: return Result.failure(Exception("Respons login kosong"))

                // Simpan token dan user sekaligus ke DataStore
                tokenManager.saveSession(body.token, body.user)

                // Pasang JWT ke interceptor
                ApiClient.authInterceptor.token = body.token

                Result.success(body)
            } else {
                Result.failure(
                    Exception(
                        ApiErrorParser.fromResponse(
                            errorBody = response.errorBody()?.string(),
                            httpCode = response.code(),
                            defaultMessage = "Login gagal"
                        )
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.fromException(e)))
        }
    }

    suspend fun logout() {
        tokenManager.clearSession()
        ApiClient.authInterceptor.token = null
    }
}