package com.example.ternakku.data.repository

import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiClient
import com.example.ternakku.data.remote.ApiErrorParser
import kotlinx.coroutines.CancellationException
import retrofit2.Response

class HewanRepository {

    private val apiService = ApiClient.apiService

    private fun <T> failureFrom(
        response: Response<T>,
        defaultMessage: String
    ): Result<Nothing> {
        return Result.failure(
            Exception(
                ApiErrorParser.fromResponse(
                    errorBody = response.errorBody()?.string(),
                    httpCode = response.code(),
                    defaultMessage = defaultMessage
                )
            )
        )
    }

    private fun networkFailure(e: Exception): Result<Nothing> {
        return Result.failure(Exception(ApiErrorParser.fromException(e)))
    }

    suspend fun getAllHewan(): Result<List<Hewan>> {
        return try {
            val response = apiService.getAllHewan()
            if (response.isSuccessful) {
                val body = response.body()
                    ?: return Result.failure(Exception("Respons data hewan kosong"))
                Result.success(body.data)
            } else {
                failureFrom(response, "Gagal mengambil data hewan")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            networkFailure(e)
        }
    }

    suspend fun getHewanById(id: Int): Result<Hewan> {
        return try {
            val response = apiService.getHewanById(id)
            if (response.isSuccessful) {
                val body = response.body()
                    ?: return Result.failure(Exception("Respons detail hewan kosong"))
                Result.success(body.data)
            } else {
                failureFrom(response, "Data hewan tidak ditemukan")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            networkFailure(e)
        }
    }

    suspend fun createHewan(request: HewanRequest): Result<Hewan> {
        return try {
            val response = apiService.createHewan(request)
            if (response.isSuccessful) {
                val body = response.body()
                    ?: return Result.failure(Exception("Respons tambah hewan kosong"))
                Result.success(body.data)
            } else {
                failureFrom(response, "Gagal menambahkan hewan")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            networkFailure(e)
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan> {
        return try {
            val response = apiService.updateHewan(id, request)
            if (response.isSuccessful) {
                val body = response.body()
                    ?: return Result.failure(Exception("Respons update hewan kosong"))
                Result.success(body.data)
            } else {
                failureFrom(response, "Gagal mengubah data hewan")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            networkFailure(e)
        }
    }

    suspend fun deleteHewan(id: Int): Result<Unit> {
        return try {
            val response = apiService.deleteHewan(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                failureFrom(response, "Gagal menghapus hewan")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            networkFailure(e)
        }
    }
}