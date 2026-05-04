package com.propertize.app.ui.screens.auth

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.propertize.app.domain.model.User
import com.propertize.app.domain.model.UserType
import com.propertize.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

data class AuthUiState(
    val phoneNumber: String = "",
    val otp: String = "",
    val verificationId: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isLoggedIn: Boolean = false,
    val isOtpSent: Boolean = false,
    val isNewUser: Boolean = false,
    val user: User? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private var storedPhoneNumber: String = ""
    private var userId: String = ""

    fun onPhoneNumberChange(phone: String) {
        _uiState.value = _uiState.value.copy(phoneNumber = phone, error = null)
    }

    fun onOtpChange(otp: String) {
        _uiState.value = _uiState.value.copy(otp = otp, error = null)
    }

    fun sendOtp(activity: Activity) {
        val phone = _uiState.value.phoneNumber
        if (phone.length < 10) {
            _uiState.value = _uiState.value.copy(error = "Please enter a valid phone number")
            return
        }

        storedPhoneNumber = "+91$phone"
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(storedPhoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    private val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            viewModelScope.launch {
                signInWithCredential(credential)
            }
        }

        override fun onVerificationFailed(e: FirebaseException) {
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                error = e.message ?: "Verification failed"
            )
        }

        override fun onCodeSent(
            verificationId: String,
            token: PhoneAuthProvider.ForceResendingToken
        ) {
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                isOtpSent = true,
                verificationId = verificationId
            )
        }
    }

    fun verifyOtp() {
        val otp = _uiState.value.otp
        val verificationId = _uiState.value.verificationId

        if (otp.length < 6 || verificationId == null) {
            _uiState.value = _uiState.value.copy(error = "Please enter valid OTP")
            return
        }

        val credential = PhoneAuthProvider.getCredential(verificationId, otp)
        signInWithCredential(credential)
    }

    private fun signInWithCredential(credential: PhoneAuthCredential) {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)

        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    userId = task.result?.user?.uid ?: ""
                    checkUserExists()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = task.exception?.message ?: "Sign in failed"
                    )
                }
            }
    }

    private fun checkUserExists() {
        viewModelScope.launch {
            val existingUser = userRepository.getUserByPhone(storedPhoneNumber)
            if (existingUser != null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isLoggedIn = true,
                    user = existingUser,
                    isNewUser = false
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isNewUser = true
                )
            }
        }
    }

    fun signUp(name: String, userType: UserType) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val newUser = User(
                id = userId,
                phoneNumber = storedPhoneNumber,
                name = name,
                userType = userType,
                isProfileComplete = true
            )

            val success = userRepository.createUser(newUser)
            if (success) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isLoggedIn = true,
                    user = newUser,
                    isNewUser = false
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to create account"
                )
            }
        }
    }

    fun logout() {
        auth.signOut()
        _uiState.value = AuthUiState()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}