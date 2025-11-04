package com.example.myapplication.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.myapplication.data.User
import com.example.myapplication.repository.UserRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestCoroutineDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runBlockingTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import retrofit2.Response

@ExperimentalCoroutinesApi
class UserViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = TestCoroutineDispatcher()

    private lateinit var viewModel: UserViewModel
    private lateinit var userRepository: UserRepository

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        userRepository = mockk()
        viewModel = UserViewModel(userRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        testDispatcher.cleanupTestCoroutines()
    }

    @Test
    fun `getUsers success`() = testDispatcher.runBlockingTest {
        // Given
        val users = listOf(User(1, "Test User", "test@example.com"))
        coEvery { userRepository.getUsers() } returns Response.success(users)

        // When
        viewModel.getUsers()

        // Then
        assertEquals(users, viewModel.users.value)
        assertEquals(null, viewModel.errorMessage.value)
    }

    @Test
    fun `getUsers error`() = testDispatcher.runBlockingTest {
        // Given
        coEvery { userRepository.getUsers() } returns Response.error(404, mockk(relaxed = true))

        // When
        viewModel.getUsers()

        // Then
        assertEquals(true, viewModel.users.value.isEmpty())
        assertNotNull(viewModel.errorMessage.value)
    }

    @Test
    fun `createUser success`() = testDispatcher.runBlockingTest {
        // Given
        val newUser = User(0, "New User", "new@example.com")
        val createdUser = User(1, "New User", "new@example.com")
        coEvery { userRepository.createUser(newUser) } returns Response.success(createdUser)
        coEvery { userRepository.getUsers() } returns Response.success(listOf(createdUser)) // For the refresh

        // When
        viewModel.createUser(newUser)

        // Then
        val status = viewModel.userCreationStatus.first()
        assertEquals("User created successfully!", status)
        assertEquals(listOf(createdUser), viewModel.users.value) // Check if list is refreshed
    }

    @Test
    fun `createUser error`() = testDispatcher.runBlockingTest {
        // Given
        val newUser = User(0, "New User", "new@example.com")
        coEvery { userRepository.createUser(newUser) } returns Response.error(500, mockk(relaxed = true))

        // When
        viewModel.createUser(newUser)

        // Then
        val status = viewModel.userCreationStatus.first()
        assertEquals("Error creating user: 500", status)
    }
}
