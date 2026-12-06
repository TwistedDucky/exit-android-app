package com.exitcreations.exit.passenger.profile

import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.network.api.ProfileDto
import com.exitcreations.exit.core.testing.FakeAuthRepository
import com.exitcreations.exit.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PassengerProfileViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var authRepository: FakeAuthRepository
    private lateinit var viewModel: PassengerProfileViewModel

    @Before
    fun setup() {
        authRepository = FakeAuthRepository()
    }

    @Test
    fun `loads profile on init`() = runTest {
        authRepository.getProfileResult = Outcome.Success(
            ProfileDto("Anjali", "Menon", "9400223456", 24, "F")
        )

        viewModel = PassengerProfileViewModel(authRepository)

        val state = viewModel.uiState.value
        assertEquals("Anjali", state.profile?.first_name)
        assertFalse(state.isLoading)
    }

    @Test
    fun `logout updates state and clears tokens`() = runTest {
        viewModel = PassengerProfileViewModel(authRepository)

        viewModel.showLogoutDialog()
        assertTrue(viewModel.uiState.value.showLogoutDialog)

        viewModel.logout()
        assertTrue(viewModel.uiState.value.isLoggedOut)
        assertTrue(authRepository.logoutCalled)
    }
}
