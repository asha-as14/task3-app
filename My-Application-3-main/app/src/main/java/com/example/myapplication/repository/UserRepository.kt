package com.example.myapplication.repository

import com.example.myapplication.api.ApiClient
import com.example.myapplication.data.User

class UserRepository {
    suspend fun getUsers() = ApiClient.apiService.getUsers()
    suspend fun createUser(user: User) = ApiClient.apiService.createUser(user)
}