package com.example.myapplication.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.User
import com.example.myapplication.repository.UserRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class UserViewModel(private val repository: UserRepository) : ViewModel() {

    val users = mutableStateOf<List<User>>(emptyList())
    val isLoading = mutableStateOf(false)
    val errorMessage = mutableStateOf<String?>(null)

    // Use a SharedFlow for one-time events like Snackbar messages
    private val _userCreationStatus = MutableSharedFlow<String>()
    val userCreationStatus = _userCreationStatus.asSharedFlow()

    fun getUsers() {
        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null
            try {
                val response = repository.getUsers()
                if (response.isSuccessful) {
                    users.value = response.body() ?: emptyList()
                } else {
                    errorMessage.value = "Error fetching users: ${response.code()}"
                }
            } catch (e: Exception) {
                errorMessage.value = "Network error: ${e.message}"
            }
            isLoading.value = false
        }
    }

    fun createUser(user: User) {
        viewModelScope.launch {
            errorMessage.value = null
            try {
                val response = repository.createUser(user)
                if (response.isSuccessful) {
                    _userCreationStatus.emit("User created successfully!")
                    getUsers() // Refresh the user list
                } else {
                    _userCreationStatus.emit("Error creating user: ${response.code()}")
                }
            } catch (e: Exception) {
                _userCreationStatus.emit("Network error: ${e.message}")
            }
        }
    }
}
