package com.alkewallet

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.alkewallet.data.repository.WalletRepository
import com.alkewallet.model.User
import com.alkewallet.util.Result
import com.alkewallet.viewmodel.AuthViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.*
import org.mockito.kotlin.*

@ExperimentalCoroutinesApi
class AuthViewModelTest {
    @get:Rule val rule = InstantTaskExecutorRule()
    private val dispatcher = StandardTestDispatcher()

    @Before fun setup() { Dispatchers.setMain(dispatcher) }
    @After fun tear() { Dispatchers.resetMain() }

    @Test fun `login con credenciales validas retorna Success`() = runTest {
        val repo = mock<WalletRepository>()
        val user = User(id = 1, name = "Ana", email = "a@a.com", password = "123456")
        whenever(repo.login("a@a.com", "123456")).thenReturn(Result.Success(user))
        val vm = AuthViewModel(repo)
        vm.login("a@a.com", "123456")
        dispatcher.scheduler.advanceUntilIdle()
        val state = vm.loginState.value
        Assert.assertTrue(state is Result.Success)
        Assert.assertEquals("Ana", (state as Result.Success).data.name)
    }

    @Test fun `login con campos vacios retorna Error`() {
        val vm = AuthViewModel(mock())
        vm.login("", "")
        Assert.assertTrue(vm.loginState.value is Result.Error)
    }

    @Test fun `register con email invalido retorna Error`() {
        val vm = AuthViewModel(mock())
        vm.register("Ana", "correo-malo", "123456")
        Assert.assertTrue(vm.registerState.value is Result.Error)
    }
}