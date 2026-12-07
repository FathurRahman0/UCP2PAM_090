package com.example.ternakku.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.UserResponse
import com.example.ternakku.data.preferences.TokenManager
import com.example.ternakku.data.remote.ApiClient
import com.example.ternakku.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isCheckingSession: Boolean = true,
    val isLoggedIn: Boolean = false,
    val user: UserResponse? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val registerSuccess: Boolean = false
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = TokenManager(application)
    private val repository = AuthRepository(tokenManager)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        observeSession()
    }

    /**
     * Mengamati sesi tersimpan. Dipanggil saat aplikasi dibuka (auto-login)
     * dan otomatis ikut berubah saat login atau logout.
     */
    private fun observeSession() {
        viewModelScope.launch {
            tokenManager.session.collect { session ->
                ApiClient.authInterceptor.token = session.token

                _uiState.update {
                    it.copy(
                        isLoggedIn = session.token != null,
                        user = session.user,
                        isCheckingSession = false
                    )
                }
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null,
                    registerSuccess = false
                )
            }

            repository.register(username, email, password).fold(
                onSuccess = { response ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = response.message,
                            registerSuccess = true
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Registrasi gagal"
                        )
                    }
                }
            )
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            repository.login(email, password).fold(
                onSuccess = { response ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoggedIn = true,
                            user = response.user
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Login gagal"
                        )
                    }
                }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()

            _uiState.update {
                AuthUiState(isCheckingSession = false)
            }
        }
    }

    /** Dipanggil UI setelah berpindah dari Register ke Login. */
    fun consumeRegisterSuccess() {
        _uiState.update {
            it.copy(registerSuccess = false)
        }
    }

    fun clearMessages() {
        _uiState.update {
            it.copy(
                errorMessage = null,
                successMessage = null
            )
        }
    }
}