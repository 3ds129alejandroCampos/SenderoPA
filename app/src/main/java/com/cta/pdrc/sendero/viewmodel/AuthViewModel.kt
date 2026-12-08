package com.cta.pdrc.sendero.viewmodel

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cta.pdrc.sendero.data.local.SessionManager
import com.cta.pdrc.sendero.data.model.UserSession
import com.cta.pdrc.sendero.data.repository.ApiResult
import com.cta.pdrc.sendero.data.repository.SenderoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val session: UserSession? = null,
    val isRegisterMode: Boolean = true,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application)
    private val repository = SenderoRepository()

    private val _uiState = MutableStateFlow(
        AuthUiState(session = sessionManager.getSession())
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun setRegisterMode(isRegister: Boolean) {
        _uiState.update {
            it.copy(
                isRegisterMode = isRegister,
                errorMessage = null
            )
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, errorMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun submit() {
        val state = _uiState.value
        val email = state.email.trim()
        val password = state.password
        val name = state.name.trim()

        if (state.isRegisterMode && name.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Ingresa tu nombre.") }
            return
        }
        if (email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _uiState.update { it.copy(errorMessage = "Ingresa un correo electrónico válido.") }
            return
        }
        if (password.length < 6) {
            _uiState.update { it.copy(errorMessage = "La contraseña debe tener al menos 6 caracteres.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            if (state.isRegisterMode) {
                when (val result = repository.createProfile(name, email, password)) {
                    is ApiResult.Success -> {
                        val user = UserSession(
                            id = result.data.id,
                            name = result.data.name,
                            email = result.data.email
                        )
                        sessionManager.saveSession(user)
                        _uiState.update {
                            it.copy(
                                session = user,
                                isLoading = false,
                                password = "",
                                errorMessage = null
                            )
                        }
                    }

                    is ApiResult.Error -> {
                        _uiState.update {
                            it.copy(isLoading = false, errorMessage = result.message)
                        }
                    }
                }
            } else {
                when (val result = repository.login(email, password)) {
                    is ApiResult.Success -> {
                        val user = UserSession(
                            id = result.data.id,
                            name = result.data.name,
                            email = result.data.email
                        )
                        sessionManager.saveSession(user)
                        _uiState.update {
                            it.copy(
                                session = user,
                                isLoading = false,
                                password = "",
                                errorMessage = null
                            )
                        }
                    }

                    is ApiResult.Error -> {
                        _uiState.update {
                            it.copy(isLoading = false, errorMessage = result.message)
                        }
                    }
                }
            }
        }
    }

    fun logout() {
        sessionManager.clearSession()
        _uiState.update {
            AuthUiState(session = null, isRegisterMode = false)
        }
    }
}
