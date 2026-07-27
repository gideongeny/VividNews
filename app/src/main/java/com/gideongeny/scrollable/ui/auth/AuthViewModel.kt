package com.gideongeny.scrollable.ui.auth

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gideongeny.scrollable.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _user = MutableStateFlow<FirebaseUser?>(null)
    val user: StateFlow<FirebaseUser?> = _user.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.currentUser.collect { _user.value = it }
        }
    }

    /** Returns the Intent to launch with rememberLauncherForActivityResult */
    fun getGoogleSignInIntent(): Intent = authRepository.getGoogleSignInIntent()

    /** Called with the result Intent from the Google Sign-In launcher */
    fun handleGoogleSignInResult(data: Intent?) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val result = authRepository.handleGoogleSignInResult(data)
            if (result.isFailure) {
                _error.value = "Google Sign-In failed, continuing as guest..."
                // Fall back to anonymous sign in
                authRepository.signInAnonymously()
            }
            _isLoading.value = false
        }
    }

    fun signInAnonymously() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val result = authRepository.signInAnonymously()
            if (result.isFailure) {
                _error.value = result.exceptionOrNull()?.message ?: "Sign-In failed"
            }
            _isLoading.value = false
        }
    }

    fun signOut() {
        viewModelScope.launch { authRepository.signOut() }
    }
}
