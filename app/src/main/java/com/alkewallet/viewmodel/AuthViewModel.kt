package com.alkewallet.viewmodel

import androidx.lifecycle.*
import com.alkewallet.data.repository.WalletRepository
import com.alkewallet.model.User
import com.alkewallet.util.Result
import kotlinx.coroutines.launch

class AuthViewModel(private val repo: WalletRepository) : ViewModel() {

    private val _loginState = MutableLiveData<Result<User>>()
    val loginState: LiveData<Result<User>> = _loginState

    private val _registerState = MutableLiveData<Result<Long>>()
    val registerState: LiveData<Result<Long>> = _registerState

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = Result.Error("Completa todos los campos")
            return
        }
        _loginState.value = Result.Loading
        viewModelScope.launch { _loginState.value = repo.login(email, password) }
    }

    fun register(name: String, email: String, password: String) {
        when {
            name.isBlank() -> { _registerState.value = Result.Error("Nombre requerido"); return }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                _registerState.value = Result.Error("Correo inválido"); return
            }
            password.length < 6 -> {
                _registerState.value = Result.Error("Contraseña mínimo 6 caracteres"); return
            }
        }
        _registerState.value = Result.Loading
        viewModelScope.launch {
            _registerState.value = repo.register(User(name = name, email = email, password = password))
        }
    }
}

class AuthViewModelFactory(private val repo: WalletRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        AuthViewModel(repo) as T
}
